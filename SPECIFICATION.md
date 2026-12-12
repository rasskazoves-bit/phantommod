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
- Crafting recipe: exactly one stick and six sculk blocks (the `minecraft:sculk` block item), arranged in a shaped 3x3 recipe.
- Combining it with a weapon on a crafting table creates a Phantom weapon and adds the Russian suffix "фантома" to its displayed name (for example, "меч фантома").
- Phantom weapons apply the Phantom Hand effect on hit.
- A weapon cannot simultaneously have both Phantom and Sand Man variants.

### Phantom Bow
- Recipe: sculk block, two bones, three strings.
- Has effectively infinite arrows.
- Projectiles pass through blocks and entities while dealing damage to entities.
- Projectiles travel in a perfectly straight line without drop or random deviation.

### Phantom armor
- Cannot be crafted; it is a unique boss-drop armor set.
- Appearance: very old, weathered netherite armor.
- Set bonuses activate only while all four armor slots are occupied by Phantom armor; missing even one piece disables all set effects.
- Grants Night Vision.
- Allows the wearer to become invisible and intangible for 10 seconds.
- During the Phantom form, movement speed is multiplied by 5 and movement is completely silent.
- Allows creative-style flight.
- Reduces incoming damage by 50%.
- Makes the wearer invisible to mobs (mobs do not detect/target the wearer).
- The Ghost King always drops the complete four-piece Phantom armor set on death.
- Additionally, the Ghost King always drops the Ghost King sword as a guaranteed drop. The sword retains all previously specified functions: right-click commands nearby undead to follow and fight for the player, and holding right-click summons five friendly Ghost mobs.

## Sand Man equipment

### Sand Man Hand
- Crafting recipe: exactly one stick and six sand blocks (`minecraft:sand`), arranged in a shaped 3x3 recipe.
- Combining Sand Man Hand with a weapon creates its Sand Man variant.
- Sand Man weapons knock targets back like the Sand Man's hand attack.
- A weapon cannot simultaneously be both a Phantom and Sand Man variant.

### Sand armor
- Cannot be crafted; it is a unique boss-drop armor set.
- Set bonuses activate only while all four armor slots are occupied by Sand armor; missing even one piece disables all set effects.
- Allows the wearer to disperse into sand and re-form, and move freely inside sand.
- This sand-travel effect is cancelled if the sand the wearer is travelling through is dug up/removed.
- Allows the wearer to throw sand blocks as projectiles; hits deal damage.
- Completely negates knockback and reduces incoming damage by 50%.
- Can create a row/formation of five sand blocks directly in front of the wearer. These blocks have no gravity, launch mobs and players above them into the air, and deal damage to them.
- Allows the wearer to move/teleport to the last block in the created five-block formation.
- Allows the wearer to increase their size by eating sand.
- The Sand Man always drops the complete four-piece Sand armor set on death.

## Ghosts and Ghost King

### Ghost mob
- New mob; appearance based on the supplied blue spectral figure, especially the central tall crowned figure.
- Passes through walls.
- Receives 50% of incoming damage.
- Uses ordinary melee hand attacks.
- Can equip Phantom armor pieces, the scythe, and the Phantom sword.
- Ordinary Ghosts must never spawn wearing a complete Phantom armor set.
- Has 10 health points.
- Burns in sunlight.
- Replaces the Warden when a sculk shrieker summons it.
- On death, drops only the equipment it actually had equipped (worn armor and held/equipped gear); it does not receive a guaranteed full armor set or unrelated bonus equipment.

### Sand Man boss
- Maximum health: 100 HP (50 hearts).
- Always appears equipped with the complete four-piece Sand armor set and a Sand Man Hand.
- Uses all abilities and effects of the complete Sand armor set and Sand Man Hand.
- Has no additional abilities beyond those provided by that equipment.
- Always drops the complete four-piece Sand armor set on death.

### Ancient City loot
- Ancient City chests may contain one of the scythe components: blade, shaft, or pommel.
- Ancient City chests may also contain the Ghost King scepter.

### Sand Man scepter
- Separate item from both Ghost King items.
- Its sole gameplay function is to summon the Sand Man boss.
- It does not summon Ghosts or the Ghost King and does not control undead.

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

### Ghost King boss
- Maximum health: 100 HP (50 hearts).
- Receives only 50% of incoming damage (50% damage reduction).
- Attacks with a forward dash: first pauses briefly before the attack, then rapidly moves straight forward.
- Applies the Phantom Hand effect to every entity along the dash path.
- The Ghost King always drops the complete four-piece Phantom armor set on death.

### Visual direction
- Ghost King resembles the central creature in the first supplied reference: tall, spiked crown, glowing eyes, long robe, chains and dark armor details.
- Use a cold blue spectral tint instead of the reference's red/purple highlights.
- The second supplied reference guides the Ghost mob and spectral minions: blue/grey spectral figures in long dark robes.

## Implementation notes / open design decisions
- Exact duration, amplifier, and visual presentation of the generic Phantom Hand status effect are not yet specified.
- Exact stats, cooldowns, range, and duration for parry, scythe lunge, Ghost King commands, and Ghost summoning are not yet specified.
- Exact cooldown/activation method for the Phantom armor's 10-second form and exact size limits/consumption amount for Sand armor growth remain to be specified.
- Exact projectile damage and cooldowns for thrown sand, and the damage/launch strength of the five-block sand formation, remain to be specified.
- The precise trigger/ownership semantics for replacing the Warden with a Ghost at a sculk shrieker need implementation-level validation against Minecraft/Forge 1.21.11.
- Drop behavior should avoid duplicating equipment or held items.
- The "50 durability" restoration should be capped at the scythe's maximum durability.
