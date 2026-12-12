package dev.rasskazoves.phantommod.combat;

/**
 * Scythe combat hooks are intentionally not attached to the Forge event bus yet.
 *
 * The previous implementation targeted older event and entity APIs and prevented
 * the entire mod from compiling on Forge 1.21.11. Keep the feature isolated until
 * it can be ported against the exact 1.21.11 event contracts and tested in-game.
 */
public final class ScytheCombatHandler {
    private ScytheCombatHandler() {}
}
