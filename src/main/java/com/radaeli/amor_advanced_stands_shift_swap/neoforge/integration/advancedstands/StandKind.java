package com.radaeli.amor_advanced_stands_shift_swap.neoforge.integration.advancedstands;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import org.jetbrains.annotations.Nullable;

/**
 * The Advanced Stands blocks we react to, recognised only by their registry id (no class of that mod is referenced).
 */
public enum StandKind {
    /** Two blocks tall; swaps the four armor slots. */
    ARMOR("armor_stand_"),
    /** Swaps the player's hands. */
    TOOL("tool_stand_"),
    /** Swaps the player's hands. */
    WEAPON("weapon_stand_");

    public static final String STANDS_NAMESPACE = "advancedstands";

    private final String pathPrefix;

    StandKind(String pathPrefix) {
        this.pathPrefix = pathPrefix;
    }

    @Nullable
    public static StandKind of(BlockState state) {
        ResourceLocation id = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        if (!STANDS_NAMESPACE.equals(id.getNamespace())) {
            return null;
        }
        for (StandKind kind : values()) {
            if (id.getPath().startsWith(kind.pathPrefix)) {
                return kind;
            }
        }
        return null;
    }

    /** The armor stand keeps its contents in the lower half; a click on the upper half is redirected there. */
    public static BlockPos basePos(BlockState state, BlockPos pos) {
        for (Property<?> property : state.getProperties()) {
            if ("half".equals(property.getName())) {
                return "upper".equals(String.valueOf(state.getValue(property))) ? pos.below() : pos;
            }
        }
        return pos;
    }

    /** The side the stand faces (its {@code facing} property), where a player stands to click it. */
    public static Direction front(BlockState state) {
        for (Property<?> property : state.getProperties()) {
            if ("facing".equals(property.getName()) && state.getValue(property) instanceof Direction direction
                    && direction.getAxis().isHorizontal()) {
                return direction;
            }
        }
        return Direction.NORTH;
    }
}
