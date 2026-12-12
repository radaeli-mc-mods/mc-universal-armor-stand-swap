package com.radaeli.universalarmorstandsswap;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.block.state.BlockState;

/**
 * What the shared code needs from the Minecraft version it is compiled against. Every target has its own copy of this
 * class, with the same signatures, so the shared code never names an API that moved between versions.
 */
public final class TargetSupport {
    private TargetSupport() {
    }

    /** Armor with Curse of Binding: outside creative it never leaves the wearer, and is never put on one. */
    public static boolean isBound(Player player, ItemStack stack) {
        return !player.isCreative() && EnchantmentHelper.has(stack, EnchantmentEffectComponents.PREVENT_ARMOR_CHANGE);
    }

    /** The slot an item goes in when worn. */
    public static EquipmentSlot slotFor(LivingEntity wearer, ItemStack stack) {
        return wearer.getEquipmentSlotForItem(stack);
    }

    /** The equip sound, played for everyone near the player. */
    public static void playEquipSound(ServerPlayer player) {
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ARMOR_EQUIP_GENERIC.value(),
                SoundSource.PLAYERS, 1.0F, 1.0F);
    }

    /** Drops the stack at the player's feet. 26.3 has no {@code Player#drop}, only the entity's own spawn method. */
    public static void drop(ServerPlayer player, ItemStack stack) {
        player.spawnAtLocation(player.level(), stack);
    }

    /** The namespace of a block's registry id. */
    public static String blockNamespace(BlockState state) {
        Identifier id = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        return id.getNamespace();
    }

    /** The path of a block's registry id. */
    public static String blockPath(BlockState state) {
        Identifier id = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        return id.getPath();
    }
}
