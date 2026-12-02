package xyz.nikitacartes.personalborders.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.server.players.PlayerList;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundSetBorderCenterPacket;
import net.minecraft.network.protocol.game.ClientboundSetBorderLerpSizePacket;
import net.minecraft.network.protocol.game.ClientboundSetBorderSizePacket;
import net.minecraft.network.protocol.game.ClientboundSetBorderWarningDelayPacket;
import net.minecraft.network.protocol.game.ClientboundSetBorderWarningDistancePacket;
import net.minecraft.world.level.Level;
//? if >=1.21.9 {
import net.minecraft.world.level.storage.LevelData;
//?} else {
/*import net.minecraft.core.BlockPos;
*///?}
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.border.BorderChangeListener;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import xyz.nikitacartes.personalborders.utils.BorderCache;

import static xyz.nikitacartes.personalborders.PersonalBorders.*;
import static xyz.nikitacartes.personalborders.utils.PersonalBordersLogger.LogDebug;

@Mixin(PlayerList.class)
public class PlayerManagerMixin {

    @ModifyExpressionValue(method = "sendLevelInfo(Lnet/minecraft/server/level/ServerPlayer;Lnet/minecraft/server/level/ServerLevel;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;getWorldBorder()Lnet/minecraft/world/level/border/WorldBorder;"))
    private WorldBorder sendModifiedBorder(WorldBorder original, ServerPlayer player, ServerLevel world) {
        if (player == null) {
            return original;
        }
        BorderCache border = borders.get(player.getUUID());
        if (border == null) {
            return original;
        }
        if (world.dimension().equals(Level.OVERWORLD)) {
            LogDebug("Sent overworld border to " + player.getScoreboardName());
            LogDebug("{x: " + border.getOverworldBorder().getCenterX() + ", z: " + border.getOverworldBorder().getCenterZ() + ", distance: " + border.getOverworldBorder().getSize() + "}");
            return border.getOverworldBorder();
        } else if (world.dimension().equals(Level.NETHER)) {
            LogDebug("Sent nether border to " + player.getScoreboardName());
            LogDebug("{x: " + border.getNetherBorder().getCenterX() + ", z: " + border.getNetherBorder().getCenterZ() + ", distance: " + border.getNetherBorder().getSize() + "}");
            return BorderCache.clientBorder(border.getNetherBorder(), world);
        } else if (world.dimension().equals(Level.END)) {
            LogDebug("Sent end border to " + player.getScoreboardName());
            LogDebug("{x: " + border.getEndBorder().getCenterX() + ", z: " + border.getEndBorder().getCenterZ() + ", distance: " + border.getEndBorder().getSize() + "}");
            return border.getEndBorder();
        }
        return original;
    }

    @WrapOperation(method = "addWorldborderListener(Lnet/minecraft/server/level/ServerLevel;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/border/WorldBorder;addListener(Lnet/minecraft/world/level/border/BorderChangeListener;)V"))
    private void setMainWorld(WorldBorder instance, BorderChangeListener borderChangeListener, Operation<Void> original, @Local(argsOnly = true) ServerLevel level) {
        // Vanilla updates go only to players without a personal border; damage/safezone stay empty like vanilla.
        //? if >=1.21.9 {
        instance.addListener(new BorderChangeListener() {
            @Override public void onSetSize(WorldBorder border, double newSize) {
                forward(level, new ClientboundSetBorderSizePacket(border));
            }
            // Dual lerp overloads (26.x added gameTime); no @Override so all versions compile.
            public void onLerpSize(WorldBorder border, double fromSize, double targetSize, long ticks, long gameTime) {
                forward(level, new ClientboundSetBorderLerpSizePacket(border));
            }
            public void onLerpSize(WorldBorder border, double fromSize, double targetSize, long ticks) {
                onLerpSize(border, fromSize, targetSize, ticks, 0L);
            }
            @Override public void onSetCenter(WorldBorder border, double x, double z) {
                forward(level, new ClientboundSetBorderCenterPacket(border));
            }
            @Override public void onSetWarningTime(WorldBorder border, int time) {
                forward(level, new ClientboundSetBorderWarningDelayPacket(border));
            }
            @Override public void onSetWarningBlocks(WorldBorder border, int blocks) {
                forward(level, new ClientboundSetBorderWarningDistancePacket(border));
            }
            @Override public void onSetDamagePerBlock(WorldBorder border, double damagePerBlock) {
            }
            @Override public void onSetSafeZone(WorldBorder border, double safeZone) {
            }
        });
        //?} else {
        /*instance.addListener(new BorderChangeListener() {
            @Override public void onBorderSizeSet(WorldBorder border, double newSize) {
                forward(level, new ClientboundSetBorderSizePacket(border));
            }
            @Override public void onBorderSizeLerping(WorldBorder border, double fromSize, double targetSize, long ticks) {
                forward(level, new ClientboundSetBorderLerpSizePacket(border));
            }
            @Override public void onBorderCenterSet(WorldBorder border, double x, double z) {
                forward(level, new ClientboundSetBorderCenterPacket(border));
            }
            @Override public void onBorderSetWarningTime(WorldBorder border, int time) {
                forward(level, new ClientboundSetBorderWarningDelayPacket(border));
            }
            @Override public void onBorderSetWarningBlocks(WorldBorder border, int blocks) {
                forward(level, new ClientboundSetBorderWarningDistancePacket(border));
            }
            @Override public void onBorderSetDamagePerBlock(WorldBorder border, double damagePerBlock) {
            }
            @Override public void onBorderSetDamageSafeZOne(WorldBorder border, double safeZone) {
            }
        });
        *///?}
    }

    @Unique
    private static void forward(ServerLevel level, Packet<?> packet) {
        if (server == null) return;
        for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            // Before 1.21.9 only the overworld border has this listener, and vanilla sends its updates to every dimension.
            //? if >=1.21.9 {
            if (!p.level().dimension().equals(level.dimension())) continue;
            //?}
            BorderCache c = borders.get(p.getUUID());
            if (c != null && !c.isVanilla()) continue;
            p.connection.send(packet);
        }
    }

    // 1.21.9: the spawn BlockPos became RespawnData.
    //? if >=1.21.9 {
    @ModifyExpressionValue(method = "sendLevelInfo(Lnet/minecraft/server/level/ServerPlayer;Lnet/minecraft/server/level/ServerLevel;)V",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/server/level/ServerLevel;getRespawnData()Lnet/minecraft/world/level/storage/LevelData$RespawnData;"))
    private static LevelData.RespawnData sendModifiedWorldInfo(LevelData.RespawnData original, @Local(argsOnly = true) ServerPlayer player, @Local(argsOnly = true) ServerLevel world) {
        BorderCache borderCache = getOfflineBorderCache(player.getUUID());
        if (borderCache != null) {
            WorldBorder border = borderCache.getWorldBorder(world);
            return getModifiedSpawnPoint(world, border, original);
        }
        return original;
    }

    @ModifyExpressionValue(method = "respawn(Lnet/minecraft/server/level/ServerPlayer;ZLnet/minecraft/world/entity/Entity$RemovalReason;)Lnet/minecraft/server/level/ServerPlayer;",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/server/level/ServerLevel;getRespawnData()Lnet/minecraft/world/level/storage/LevelData$RespawnData;"))
    private static LevelData.RespawnData sendModifiedRespawnPosition(LevelData.RespawnData original, @Local(argsOnly = true) ServerPlayer player, @Local(ordinal = 0) ServerLevel serverWorld) {
        BorderCache borderCache = getOfflineBorderCache(player.getUUID());
        if (borderCache != null) {
            WorldBorder border = borderCache.getWorldBorder(serverWorld);
            return getModifiedSpawnPoint(serverWorld, border, original);
        }
        return original;
    }
    //?} else {
    /*@ModifyExpressionValue(method = "sendLevelInfo(Lnet/minecraft/server/level/ServerPlayer;Lnet/minecraft/server/level/ServerLevel;)V",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/server/level/ServerLevel;getSharedSpawnPos()Lnet/minecraft/core/BlockPos;"))
    private static BlockPos sendModifiedWorldInfo(BlockPos original, @Local(argsOnly = true) ServerPlayer player, @Local(argsOnly = true) ServerLevel world) {
        BorderCache borderCache = getOfflineBorderCache(player.getUUID());
        if (borderCache != null) {
            WorldBorder border = borderCache.getWorldBorder(world);
            return getModifiedSpawnPoint(world, border, original);
        }
        return original;
    }

    @ModifyExpressionValue(method = "respawn(Lnet/minecraft/server/level/ServerPlayer;ZLnet/minecraft/world/entity/Entity$RemovalReason;)Lnet/minecraft/server/level/ServerPlayer;",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/server/level/ServerLevel;getSharedSpawnPos()Lnet/minecraft/core/BlockPos;"))
    private static BlockPos sendModifiedRespawnPosition(BlockPos original, @Local(argsOnly = true) ServerPlayer player, @Local(ordinal = 0) ServerLevel serverWorld) {
        BorderCache borderCache = getOfflineBorderCache(player.getUUID());
        if (borderCache != null) {
            WorldBorder border = borderCache.getWorldBorder(serverWorld);
            return getModifiedSpawnPoint(serverWorld, border, original);
        }
        return original;
    }
    *///?}

    // The spawn is read here only in 1.21.6 - 1.21.8: before that in the ServerPlayer
    // constructor, after that in PrepareSpawnTask.
    //? if >=1.21.6 <1.21.9 {
    /*@ModifyExpressionValue(method = "placeNewPlayer(Lnet/minecraft/network/Connection;Lnet/minecraft/server/level/ServerPlayer;Lnet/minecraft/server/network/CommonListenerCookie;)V",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/server/level/ServerLevel;getSharedSpawnPos()Lnet/minecraft/core/BlockPos;"))
    private static BlockPos sendModifiedSpawnPosition(BlockPos original, @Local(argsOnly = true) ServerPlayer player) {
        BorderCache borderCache = getOfflineBorderCache(player.getUUID());
        if (borderCache != null) {
            WorldBorder border = borderCache.getWorldBorder(player.level());
            return getModifiedSpawnPoint(player.level(), border, original);
        }
        return original;
    }
    *///?}
}
