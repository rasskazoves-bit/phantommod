package dev.rasskazoves.phantommod.entity;

import dev.rasskazoves.phantommod.registry.ModEntities;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;

/**
 * Replaces Wardens created by sculk shrieker activation with ordinary Ghosts.
 * Other Warden spawn sources (commands, structures, etc.) are left untouched.
 */
public final class GhostSpawnHandler {
    @SubscribeEvent
    public void onEntityJoinLevel(EntityJoinLevelEvent event) {
        Entity entity = event.getEntity();
        Level level = event.getLevel();
        if (level.isClientSide()
                || !(entity instanceof Warden warden)
                || !(entity instanceof Mob mob)
                || mob.getSpawnType() != MobSpawnType.TRIGGERED) {
            return;
        }

        GhostEntity ghost = new GhostEntity(ModEntities.GHOST.get(), level);
        ghost.moveTo(
                warden.getX(), warden.getY(), warden.getZ(),
                warden.getYRot(), warden.getXRot()
        );
        ghost.setDeltaMovement(warden.getDeltaMovement());

        event.setCanceled(true);
        level.addFreshEntity(ghost);
    }
}
