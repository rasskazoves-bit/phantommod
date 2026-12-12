package dev.rasskazoves.phantommod;

import dev.rasskazoves.phantommod.combat.ScytheCombatHandler;
import dev.rasskazoves.phantommod.combat.ArmorSetHandler;
import dev.rasskazoves.phantommod.entity.GhostSpawnHandler;
import dev.rasskazoves.phantommod.registry.ModEntities;
import dev.rasskazoves.phantommod.registry.ModItems;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(PhantomMod.MOD_ID)
public final class PhantomMod {
    public static final String MOD_ID = "phantommod";

    public PhantomMod(FMLJavaModLoadingContext context) {
        ModItems.ITEMS.register(context.getModBusGroup());
        ModEntities.ENTITY_TYPES.register(context.getModBusGroup());
        MinecraftForge.EVENT_BUS.register(new ScytheCombatHandler());
        MinecraftForge.EVENT_BUS.register(new ArmorSetHandler());
        MinecraftForge.EVENT_BUS.register(new GhostSpawnHandler());
    }
}
