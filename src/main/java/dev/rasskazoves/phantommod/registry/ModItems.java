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

    // Scythe crafting components are ordinary stackable materials.
    public static final RegistryObject<Item> SCYTHE_POMMEL = registerComponent("scythe_pommel");
    public static final RegistryObject<Item> SCYTHE_SHAFT = registerComponent("scythe_shaft");
    public static final RegistryObject<Item> SCYTHE_BLADE = registerComponent("scythe_blade");

    // The assembled scythe is a durable, single-stack weapon.
    // 2031 durability matches the vanilla netherite tool durability baseline.
    public static final RegistryObject<Item> SCYTHE =
            ITEMS.register("scythe", () -> new Item(new Item.Properties().stacksTo(1).durability(2031)));

    // Phantom ranged weapon and uncraftable Ghost King boss drop.
    public static final RegistryObject<Item> PHANTOM_BOW = register("phantom_bow");
    public static final RegistryObject<Item> GHOST_KING_SWORD = register("ghost_king_sword");

    private static RegistryObject<Item> register(String name) {
        return ITEMS.register(name, () -> new Item(new Item.Properties().stacksTo(1)));
    }

    private static RegistryObject<Item> registerComponent(String name) {
        return ITEMS.register(name, () -> new Item(new Item.Properties().stacksTo(64)));
    }

    private ModItems() {}
}
