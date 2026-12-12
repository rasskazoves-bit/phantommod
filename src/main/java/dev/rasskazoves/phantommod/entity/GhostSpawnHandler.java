package dev.rasskazoves.phantommod.entity;

import dev.rasskazoves.phantommod.PhantomMod;
import dev.rasskazoves.phantommod.registry.ModEntities;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraftforge.event.entity.living.MobSpawnEvent;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Replaces Wardens summoned by sculk shriekers with ordinary Ghosts.
 * Other Warden spawn reasons (commands, structures, etc.) are left untouched.
 */
@Mod.EventBusSubscriber(modid = PhantomMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class GhostSpawnHandler {
    private GhostSpawnHandler() {
    }

    @SubscribeEvent
    public static void replaceShriekerWarden(MobSpawnEvent.FinalizeSpawn event) {
        if (!(event.getEntity() instanceof Warden warden)
                || event.getSpawnReason() != EntitySpawnReason.TRIGGERED
                || !(event.getLevel() instanceof ServerLevel serverLevel)) {
            return;
        }

        GhostEntity ghost = new GhostEntity(ModEntities.GHOST.get(), serverLevel);
        ghost.setPos(event.getX(), event.getY(), event.getZ());
        ghost.setYRot(warden.getYRot());
        ghost.setXRot(warden.getXRot());

        // Cancel only the Warden spawn; the replacement is added at the same position.
        event.setSpawnCancelled(true);
        serverLevel.addFreshEntity(ghost);
    }
}
