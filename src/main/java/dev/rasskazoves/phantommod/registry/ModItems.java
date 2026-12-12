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
    public static final RegistryObject<Item> SCYTHE =
            ITEMS.register("scythe", () -> new Item(new Item.Properties().stacksTo(1).durability(2031)));

    // Unique boss armor. These items are equippable and intentionally have no recipes.
    public static final RegistryObject<Item> PHANTOM_HELMET = registerArmor("phantom_helmet", net.minecraft.world.entity.EquipmentSlot.HEAD);
    public static final RegistryObject<Item> PHANTOM_CHESTPLATE = registerArmor("phantom_chestplate", net.minecraft.world.entity.EquipmentSlot.CHEST);
    public static final RegistryObject<Item> PHANTOM_LEGGINGS = registerArmor("phantom_leggings", net.minecraft.world.entity.EquipmentSlot.LEGS);
    public static final RegistryObject<Item> PHANTOM_BOOTS = registerArmor("phantom_boots", net.minecraft.world.entity.EquipmentSlot.FEET);

    public static final RegistryObject<Item> SAND_HELMET = registerArmor("sand_helmet", net.minecraft.world.entity.EquipmentSlot.HEAD);
    public static final RegistryObject<Item> SAND_CHESTPLATE = registerArmor("sand_chestplate", net.minecraft.world.entity.EquipmentSlot.CHEST);
    public static final RegistryObject<Item> SAND_LEGGINGS = registerArmor("sand_leggings", net.minecraft.world.entity.EquipmentSlot.LEGS);
    public static final RegistryObject<Item> SAND_BOOTS = registerArmor("sand_boots", net.minecraft.world.entity.EquipmentSlot.FEET);

    // Phantom sword is distinct from the Ghost King boss-only sword.
    public static final RegistryObject<Item> PHANTOM_SWORD =
            ITEMS.register("phantom_sword", () -> new Item(new Item.Properties().stacksTo(1).durability(2031)));
    public static final RegistryObject<Item> PHANTOM_BOW = register("phantom_bow");
    public static final RegistryObject<Item> GHOST_KING_SWORD = register("ghost_king_sword");

    private static RegistryObject<Item> register(String name) {
        return ITEMS.register(name, () -> new Item(new Item.Properties().stacksTo(1)));
    }

    private static RegistryObject<Item> registerArmor(String name, net.minecraft.world.entity.EquipmentSlot slot) {
        return ITEMS.register(name, () -> new Item(new Item.Properties().stacksTo(1).equippable(slot)));
    }

    private static RegistryObject<Item> registerComponent(String name) {
        return ITEMS.register(name, () -> new Item(new Item.Properties().stacksTo(64)));
    }

    private ModItems() {}
}
