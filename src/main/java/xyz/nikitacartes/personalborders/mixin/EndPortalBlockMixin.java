package xyz.nikitacartes.personalborders.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.level.block.EndPortalBlock;
import net.minecraft.world.entity.Entity;
import net.minecraft.server.level.ServerLevel;
//? if >=1.21.9 {
import net.minecraft.world.level.storage.LevelData;
//?} else {
/*import net.minecraft.core.BlockPos;
*///?}
import net.minecraft.world.level.border.WorldBorder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import xyz.nikitacartes.personalborders.utils.BorderCache;

import static xyz.nikitacartes.personalborders.PersonalBorders.getBorderCache;
import static xyz.nikitacartes.personalborders.PersonalBorders.getModifiedSpawnPoint;

@Mixin(EndPortalBlock.class)
public class EndPortalBlockMixin {

    // 1.21.9: the spawn BlockPos became RespawnData. 1.21.2: DimensionTransition became TeleportTransition.
    //? if >=1.21.9 {
    @ModifyExpressionValue(method = "getPortalDestination(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/portal/TeleportTransition;",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/server/level/ServerLevel;getRespawnData()Lnet/minecraft/world/level/storage/LevelData$RespawnData;"))
    private LevelData.RespawnData sendModifiedBorder(LevelData.RespawnData original, @Local(argsOnly = true) ServerLevel currentLevel, @Local(argsOnly = true) Entity entity) {
        BorderCache borderCache = getBorderCache(entity);
        if (borderCache != null) {
            // Respawn lands in the overworld: clamp against its border, not the portal level's.
            ServerLevel overworld = currentLevel.getServer().overworld();
            WorldBorder border = borderCache.getWorldBorder(overworld);
            return getModifiedSpawnPoint(overworld, border, original);
        }
        return original;
    }
    //?} elif >=1.21.3 {
    /*@ModifyExpressionValue(method = "getPortalDestination(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/portal/TeleportTransition;",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/server/level/ServerLevel;getSharedSpawnPos()Lnet/minecraft/core/BlockPos;"))
    private BlockPos sendModifiedBorder(BlockPos original, @Local(argsOnly = true) ServerLevel world, @Local(argsOnly = true) Entity entity) {
        BorderCache borderCache = getBorderCache(entity);
        if (borderCache != null) {
            ServerLevel overworld = world.getServer().overworld();
            WorldBorder border = borderCache.getWorldBorder(overworld);
            return getModifiedSpawnPoint(overworld, border, original);
        }
        return original;
    }
    *///?} else {
    /*@ModifyExpressionValue(method = "getPortalDestination(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/portal/DimensionTransition;",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/server/level/ServerLevel;getSharedSpawnPos()Lnet/minecraft/core/BlockPos;"))
    private BlockPos sendModifiedBorder(BlockPos original, @Local(argsOnly = true) ServerLevel world, @Local(argsOnly = true) Entity entity) {
        BorderCache borderCache = getBorderCache(entity);
        if (borderCache != null) {
            ServerLevel overworld = world.getServer().overworld();
            WorldBorder border = borderCache.getWorldBorder(overworld);
            return getModifiedSpawnPoint(overworld, border, original);
        }
        return original;
    }
    *///?}
}
