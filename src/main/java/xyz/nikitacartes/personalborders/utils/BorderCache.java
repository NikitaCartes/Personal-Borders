package xyz.nikitacartes.personalborders.utils;

import net.luckperms.api.node.Node;
import net.minecraft.network.protocol.game.ClientboundInitializeBorderPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.border.WorldBorder;

import java.util.Map;
import java.util.Set;

import static xyz.nikitacartes.personalborders.PersonalBorders.server;
import static xyz.nikitacartes.personalborders.utils.PersonalBordersLogger.LogDebug;
import static xyz.nikitacartes.personalborders.utils.PersonalBordersLogger.LogWarn;

public class BorderCache {

    private final WorldBorder overworldBorder;
    private final WorldBorder netherBorder;
    private final WorldBorder endBorder;
    private final boolean vanilla;

    public BorderCache(Node defaultBorderNote, Node overworldBorderNode, Node netherBorderNode, Node endBorderNode) {
        WorldBorder defaultBorder = isOff(defaultBorderNote) ? null : getBorderFromNode(defaultBorderNote, server.overworld().getWorldBorder());

        this.overworldBorder = getBorderFromNode(overworldBorderNode, fallbackBorder(defaultBorder, Level.OVERWORLD));
        this.netherBorder = getBorderFromNode(netherBorderNode, fallbackBorder(defaultBorder, Level.NETHER));
        this.endBorder = getBorderFromNode(endBorderNode, fallbackBorder(defaultBorder, Level.END));
        this.vanilla = isOff(defaultBorderNote) && isOff(overworldBorderNode) && isOff(netherBorderNode) && isOff(endBorderNode);
    }

    private static boolean isOff(Node node) {
        return node == null || !node.getValue();
    }

    /** The default node's border, else the dimension's own vanilla border. */
    private static WorldBorder fallbackBorder(WorldBorder defaultBorder, ResourceKey<Level> dimension) {
        if (defaultBorder != null) {
            return defaultBorder;
        }
        ServerLevel level = server.getLevel(dimension);
        return (level != null ? level : server.overworld()).getWorldBorder();
    }

    /** The client shows the exact LuckPerms center. Before 1.21.9 the client divides the center by coordinateScale, so the packet carries the center multiplied by it. */
    public static WorldBorder clientBorder(WorldBorder border, Level level) {
        //? if <1.21.9 {
        /*double scale = level.dimensionType().coordinateScale();
        if (scale != 1.0) {
            WorldBorder scaled = new WorldBorder();
            scaled.applySettings(border.createSettings());
            scaled.setCenter(border.getCenterX() * scale, border.getCenterZ() * scale);
            scaled.setAbsoluteMaxSize(border.getAbsoluteMaxSize());
            return scaled;
        }
        *///?}
        return border;
    }

    public boolean isVanilla() {
        return vanilla;
    }

    public WorldBorder getOverworldBorder() {
        return this.overworldBorder;
    }

    public WorldBorder getNetherBorder() {
        return this.netherBorder;
    }

    public WorldBorder getEndBorder() {
        return this.endBorder;
    }

    public void sendOverworldBorder(ServerGamePacketListenerImpl netHandler) {
        netHandler.send(new ClientboundInitializeBorderPacket(this.overworldBorder));
    }

    public void sendNetherBorder(ServerGamePacketListenerImpl netHandler) {
        netHandler.send(new ClientboundInitializeBorderPacket(clientBorder(this.netherBorder, netHandler.player.level())));
    }

    public void sendEndBorder(ServerGamePacketListenerImpl netHandler) {
        netHandler.send(new ClientboundInitializeBorderPacket(this.endBorder));
    }

    public void sendBorder(ServerPlayer player) {
        if (player.level().dimension().equals(Level.OVERWORLD)) {
            sendOverworldBorder(player.connection);
            LogDebug("Sent overworld border to " + player.getScoreboardName());
            LogDebug("{x: " + this.overworldBorder.getCenterX() + ", z: " + this.overworldBorder.getCenterZ() + ", distance: " + this.overworldBorder.getSize() + "}");
        } else if (player.level().dimension().equals(Level.NETHER)) {
            sendNetherBorder(player.connection);
            LogDebug("Sent nether border to " + player.getScoreboardName());
            LogDebug("{x: " + this.netherBorder.getCenterX() + ", z: " + this.netherBorder.getCenterZ() + ", distance: " + this.netherBorder.getSize() + "}");
        } else if (player.level().dimension().equals(Level.END)) {
            sendEndBorder(player.connection);
            LogDebug("Sent end border to " + player.getScoreboardName());
            LogDebug("{x: " + this.endBorder.getCenterX() + ", z: " + this.endBorder.getCenterZ() + ", distance: " + this.endBorder.getSize() + "}");
        }
    }

    private WorldBorder getBorderFromNode(Node node, WorldBorder defaultBorder) {
        if (node == null) {
            return defaultBorder;
        }

        if (!node.getValue()) {
            return defaultBorder;
        }

        Map<String, Set<String>> context = node.getContexts().toMap();
        // Same limits as the /worldborder command.
        double centerX = parseDoubleContext(context, "center.x", defaultBorder.getCenterX(), -WorldBorder.MAX_CENTER_COORDINATE, WorldBorder.MAX_CENTER_COORDINATE);
        double centerZ = parseDoubleContext(context, "center.z", defaultBorder.getCenterZ(), -WorldBorder.MAX_CENTER_COORDINATE, WorldBorder.MAX_CENTER_COORDINATE);
        double distance = parseDoubleContext(context, "distance", defaultBorder.getSize(), 1.0, WorldBorder.MAX_SIZE);
        int warningBlocks = parseIntContext(context, "warning.distance", defaultBorder.getWarningBlocks());
        int warningTime = parseIntContext(context, "warning.time", defaultBorder.getWarningTime());
        double damagePerBlock = parseDoubleContext(context, "damage.amount", defaultBorder.getDamagePerBlock(), 0.0, Double.MAX_VALUE);
        //? if >=1.21.9 {
        double safeZoneDefault = defaultBorder.getSafeZone();
        //?} else {
        /*double safeZoneDefault = defaultBorder.getDamageSafeZone();
        *///?}
        double safeZone = parseDoubleContext(context, "damage.buffer", safeZoneDefault, 0.0, Double.MAX_VALUE);

        WorldBorder border = new WorldBorder();
        border.setCenter(centerX, centerZ);
        border.setDamagePerBlock(damagePerBlock);
        //? if >=1.21.9 {
        border.setSafeZone(safeZone);
        //?} else {
        /*border.setDamageSafeZone(safeZone);
        *///?}
        border.setWarningBlocks(warningBlocks);
        border.setWarningTime(warningTime);
        border.setSize(distance);
        border.setAbsoluteMaxSize(server.getAbsoluteMaxWorldSize());

        return border;
    }

    private static double parseDoubleContext(Map<String, Set<String>> context, String key, double fallback, double min, double max) {
        try {
            String raw = context.getOrDefault(key, Set.of(Double.toString(fallback))).iterator().next();
            double value = Double.parseDouble(raw);
            if (!(value >= min && value <= max)) { // also rejects NaN and infinities
                LogWarn("Ignoring out-of-range personal border context '" + key + "=" + raw + "', fallback " + fallback);
                return fallback;
            }
            return value;
        } catch (RuntimeException e) {
            LogWarn("Ignoring unparsable personal border context '" + key + "', fallback " + fallback, e);
            return fallback;
        }
    }

    private static int parseIntContext(Map<String, Set<String>> context, String key, int fallback) {
        try {
            String raw = context.getOrDefault(key, Set.of(Integer.toString(fallback))).iterator().next();
            int value = Integer.parseInt(raw);
            if (value < 0) {
                LogWarn("Ignoring negative personal border context '" + key + "=" + raw + "', fallback " + fallback);
                return fallback;
            }
            return value;
        } catch (RuntimeException e) {
            LogWarn("Ignoring unparsable personal border context '" + key + "', fallback " + fallback, e);
            return fallback;
        }
    }

    public WorldBorder getWorldBorder(Level world) {
        if (world.dimension().equals(Level.OVERWORLD)) {
            return this.overworldBorder;
        } else if (world.dimension().equals(Level.NETHER)) {
            return this.netherBorder;
        } else if (world.dimension().equals(Level.END)) {
            return this.endBorder;
        }
        return world.getWorldBorder();
    }
}
