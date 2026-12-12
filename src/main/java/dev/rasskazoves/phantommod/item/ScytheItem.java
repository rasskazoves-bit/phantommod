package dev.rasskazoves.phantommod.item;

import net.minecraft.world.item.Item;

/** Base two-handed scythe item. Combat abilities are added after API-compatible event hooks are verified. */
public final class ScytheItem extends Item {
    public ScytheItem() {
        super(new Item.Properties().stacksTo(1).durability(2031));
    }
}
