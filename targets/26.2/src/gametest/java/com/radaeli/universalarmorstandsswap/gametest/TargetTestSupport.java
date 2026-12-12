package com.radaeli.universalarmorstandsswap.gametest;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.decoration.ArmorStand;

/** What the scenarios need from the Minecraft version beyond what the mod itself uses. */
final class TargetTestSupport {
    private TargetTestSupport() {
    }

    /** 26.2 moved the entity type constants out of {@code EntityType}. */
    static EntityType<ArmorStand> armorStand() {
        return EntityTypes.ARMOR_STAND;
    }
}
