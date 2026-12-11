package dev.rasskazoves.phantommod.registry;

import dev.rasskazoves.phantommod.PhantomMod;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, PhantomMod.MOD_ID);

    public static final RegistryObject<Item> PHANTOM_HAND = register("phantom_hand");
    public static final RegistryObject<Item> SAND_MAN_HAND = register("sand_man_hand");
    public static final RegistryObject<Item> GHOST_KING_SCEPTER = register("ghost_king_scepter");
    public static final RegistryObject<Item> SAND_SCEPTER = register("sand_scepter");

    // Scythe crafting components and weapon.
    public static final RegistryObject<Item> SCYTHE_POMMEL = register("scythe_pommel");
    public static final RegistryObject<Item> SCYTHE_SHAFT = register("scythe_shaft");
    public static final RegistryObject<Item> SCYTHE_BLADE = register("scythe_blade");
    public static final RegistryObject<Item> SCYTHE = register("scythe");

    // Phantom ranged weapon and uncraftable Ghost King boss drop.
    public static final RegistryObject<Item> PHANTOM_BOW = register("phantom_bow");
    public static final RegistryObject<Item> GHOST_KING_SWORD = register("ghost_king_sword");

    private static RegistryObject<Item> register(String name) {
        return ITEMS.register(name, () -> new Item(new Item.Properties().stacksTo(1)));
    }

    private ModItems() {}
}
