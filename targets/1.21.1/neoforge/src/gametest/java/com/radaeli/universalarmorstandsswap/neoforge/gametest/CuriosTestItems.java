package com.radaeli.universalarmorstandsswap.neoforge.gametest;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import top.theillusivec4.curios.api.CuriosCapability;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurio;

/**
 * Two curios that refuse to move, to test that the swap obeys the curio's own {@code canUnequip} and {@code canEquip}.
 * Only touched when Curios is loaded.
 */
final class CuriosTestItems {
    private static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(Registries.ITEM, "universal_armor_stands_swap_gametest");
    static final DeferredHolder<Item, Item> LOCKED_CHARM = ITEMS.register("locked_charm", () -> new Item(new Item.Properties()));
    static final DeferredHolder<Item, Item> PICKY_CHARM = ITEMS.register("picky_charm", () -> new Item(new Item.Properties()));

    private CuriosTestItems() {
    }

    static void register(IEventBus modBus) {
        ITEMS.register(modBus);
        modBus.addListener(CuriosTestItems::registerCapabilities);
    }

    private static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerItem(CuriosCapability.ITEM, (stack, context) -> new Refusing(stack, false, true), LOCKED_CHARM.get());
        event.registerItem(CuriosCapability.ITEM, (stack, context) -> new Refusing(stack, true, false), PICKY_CHARM.get());
    }

    /** The locked charm cannot be taken off; the picky charm cannot be put on. */
    private record Refusing(ItemStack stack, boolean canUnequip, boolean canEquip) implements ICurio {
        @Override
        public ItemStack getStack() {
            return stack;
        }

        @Override
        public boolean canUnequip(SlotContext slotContext) {
            return canUnequip;
        }

        @Override
        public boolean canEquip(SlotContext slotContext) {
            return canEquip;
        }
    }
}
