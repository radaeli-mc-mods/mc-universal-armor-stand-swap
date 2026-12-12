package com.radaeli.universalarmorstandsswap.forge.gametest;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

/**
 * Two curios that refuse to move, to test that the swap obeys the curio's own {@code canUnequip} and {@code canEquip}.
 * Only touched when Curios is loaded.
 */
final class CuriosTestItems {
    private static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, "universal_armor_stands_swap_gametest");
    static final RegistryObject<Item> LOCKED_CHARM = ITEMS.register("locked_charm", () -> new Refusing(false, true));
    static final RegistryObject<Item> PICKY_CHARM = ITEMS.register("picky_charm", () -> new Refusing(true, false));

    private CuriosTestItems() {
    }

    static void register(IEventBus modBus) {
        ITEMS.register(modBus);
    }

    /** The locked charm cannot be taken off; the picky charm cannot be put on. */
    private static final class Refusing extends Item implements ICurioItem {
        private final boolean canUnequip;
        private final boolean canEquip;

        private Refusing(boolean canUnequip, boolean canEquip) {
            super(new Item.Properties());
            this.canUnequip = canUnequip;
            this.canEquip = canEquip;
        }

        @Override
        public boolean canUnequip(SlotContext slotContext, ItemStack stack) {
            return canUnequip;
        }

        @Override
        public boolean canEquip(SlotContext slotContext, ItemStack stack) {
            return canEquip;
        }
    }
}
