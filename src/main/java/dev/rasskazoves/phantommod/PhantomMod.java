package dev.rasskazoves.phantommod;

import dev.rasskazoves.phantommod.registry.ModItems;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(PhantomMod.MOD_ID)
public final class PhantomMod {
    public static final String MOD_ID = "phantommod";

    public PhantomMod(FMLJavaModLoadingContext context) {
        ModItems.ITEMS.register(context.getModBusGroup());
    }
}
