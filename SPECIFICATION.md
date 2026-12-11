# Phantom & Sand King — gameplay specification

This document records the requested gameplay and visual requirements. It is a design specification, not a claim that the features are implemented.

## Phantom equipment

### Scythe components
- Scythe pommel recipe: sculk block, bone, stick.
- Scythe shaft recipe: two sticks and one bone.
- Scythe blade recipe: two netherite ingots, sculk block, bone, stick.
- Scythe recipe: pommel, shaft, blade.

### Scythe
- Two-handed weapon.
- Can perform two critical strikes in succession.
- Bypasses shields.
- Holding right-click parries incoming attacks; the parry can be broken like an ordinary shield.
- Attacking while airborne triggers a forward lunge similar to a spear with the relevant enchantment.
- When combined with Phantom Hand, each hit restores 25% of damage dealt as health, 1 hunger point, and 50 durability to the scythe.
- The scythe's Phantom Hand behavior is this dedicated lifesteal effect, not the generic Phantom Hand debuff.

### Phantom Hand
- Combining it with a weapon on a crafting table creates a Phantom weapon and adds the Russian suffix "фантома" to its displayed name (for example, "меч фантома").
- Phantom weapons apply the Phantom Hand effect on hit.
- A weapon cannot simultaneously have both Phantom and Sand Man variants.

### Phantom Bow
- Recipe: sculk block, two bones, three strings.
- Has effectively infinite arrows.
- Projectiles pass through blocks and entities while dealing damage to entities.
- Projectiles travel in a perfectly straight line without drop or random deviation.

### Phantom armor
- Appearance: very old, weathered netherite armor.
- Grants Night Vision.

## Sand Man equipment
- Combining Sand Man Hand with a weapon creates its Sand Man variant.
- Sand Man weapons knock targets back like the Sand Man's hand attack.
- A weapon cannot simultaneously be both a Phantom and Sand Man variant.

## Ghosts and Ghost King

### Ghost mob
- New mob; appearance based on the supplied blue spectral figure, especially the central tall crowned figure.
- Passes through walls.
- Receives 50% of incoming damage.
- Uses ordinary melee hand attacks.
- Can equip Phantom armor pieces, the scythe, and the Phantom sword.
- Has 10 health points.
- Burns in sunlight.
- Replaces the Warden when a sculk shrieker summons it.
- On death drops one sculk block, all equipped armor, and all held items.

### Ancient City loot
- Ancient City chests may contain one of the scythe components: blade, shaft, or pommel.
- Ancient City chests may also contain the Ghost King scepter.

### Ghost King scepter
- Separate item from the Ghost King sword; these must never be treated as the same weapon.
- Has a crafting recipe and can also be found in Ancient City chests.
- Its sole gameplay function is to summon the Ghost King.
- It does not control undead and does not summon ordinary Ghost minions.

### Ghost King sword
- Separate item from the Ghost King scepter.
- Cannot be crafted or found as ordinary Ancient City chest loot.
- Guaranteed drop from the Ghost King when it is killed.
- Deals damage equivalent to a netherite sword.
- Right-click commands nearby undead to behave like tamed dogs: they retaliate against attackers, attack other hostile mobs, and attack targets their owner/player hits.
- Holding right-click summons five friendly Ghost mobs.
- Undead controlled by the sword follow the player like dogs.

### Visual direction
- Ghost King resembles the central creature in the first supplied reference: tall, spiked crown, glowing eyes, long robe, chains and dark armor details.
- Use a cold blue spectral tint instead of the reference's red/purple highlights.
- The second supplied reference guides the Ghost mob and spectral minions: blue/grey spectral figures in long dark robes.

## Implementation notes / open design decisions
- Exact duration, amplifier, and visual presentation of the generic Phantom Hand status effect are not yet specified.
- Exact stats, cooldowns, range, and duration for parry, scythe lunge, Ghost King commands, and Ghost summoning are not yet specified.
- The precise trigger/ownership semantics for replacing the Warden with a Ghost at a sculk shrieker need implementation-level validation against Minecraft/Forge 1.21.11.
- Drop behavior should avoid duplicating equipment or held items.
- The "50 durability" restoration should be capped at the scythe's maximum durability.
