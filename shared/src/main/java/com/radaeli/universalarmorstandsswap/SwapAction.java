package com.radaeli.universalarmorstandsswap;

/**
 * The two things a click on a stand can swap. Each has its own key the player can rebind, so the armor and the curios
 * can be swapped together (both keys on the same key, the default) or apart.
 */
public enum SwapAction {
    /** Armor and hands of a vanilla stand, and everything of an Advanced Stands stand. */
    EQUIPMENT(1),
    /** The curios on a vanilla armor stand (Curious Armor Stands). */
    CURIOS(2);

    private final int bit;

    SwapAction(int bit) {
        this.bit = bit;
    }

    public int bit() {
        return bit;
    }
}
