package dev.rasskazoves.phantommod.registry;

import dev.rasskazoves.phantommod.PhantomMod;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, PhantomMod.MOD_ID);

    public static final RegistryObject<Item> PHANTOM_HAND =
            ITEMS.register("phantom_hand", () -> new Item(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> SAND_MAN_HAND =
            ITEMS.register("sand_man_hand", () -> new Item(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> GHOST_KING_SCEPTER =
            ITEMS.register("ghost_king_scepter", () -> new Item(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> SAND_SCEPTER =
            ITEMS.register("sand_scepter", () -> new Item(new Item.Properties().stacksTo(1)));

    private ModItems() {}
}
