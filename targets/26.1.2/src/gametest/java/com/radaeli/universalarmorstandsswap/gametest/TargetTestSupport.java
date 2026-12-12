package com.radaeli.universalarmorstandsswap.gametest;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.decoration.ArmorStand;

/** What the scenarios need from the Minecraft version beyond what the mod itself uses. */
final class TargetTestSupport {
    private TargetTestSupport() {
    }

    static EntityType<ArmorStand> armorStand() {
        return EntityType.ARMOR_STAND;
    }
}
