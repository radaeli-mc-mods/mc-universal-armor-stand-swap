package com.radaeli.universalarmorstandsswap.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.Window;
import com.radaeli.universalarmorstandsswap.SwapAction;
import com.radaeli.universalarmorstandsswap.SwapKeys;
import com.radaeli.universalarmorstandsswap.integration.IntegrationRegistry;
import com.radaeli.universalarmorstandsswap.integration.StandIntegration;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

/**
 * The swap keys, one per {@link SwapAction}, both shift by default. Client only: nothing outside the client entry
 * points may touch this class.
 *
 * <p>The keys are read from the keyboard directly, not through {@link KeyMapping#isDown()}: two bindings on the same
 * key (and these share shift with sneaking) only both report as pressed on some loaders, and the swap must not depend
 * on that. The bindings exist so the player can see them and rebind them.
 */
public final class SwapKeyMappings {
    public static final String MOD_ID = "universal_armor_stands_swap";
    /** Shown as {@code key.category.<namespace>.<path>}. */
    private static final KeyMapping.Category CATEGORY =
            KeyMapping.Category.register(Identifier.fromNamespaceAndPath(MOD_ID, "swap"));

    private static KeyMapping equipment;
    private static KeyMapping curios;
    private static boolean curiosRegistered;

    private SwapKeyMappings() {
    }

    /**
     * A swap key. Vanilla keeps one binding per key and tells only that one when the key is pressed, so a swap key on
     * the same key as another binding (both are shift by default, like sneaking) could take the press away from it.
     * With {@code forwardsPresses} (loaders whose key map is the vanilla one) it passes the press on to the other
     * bindings on its key. NeoForge's key map already tells every binding, so it does not need this.
     */
    private static final class SwapKeyMapping extends KeyMapping {
        private final boolean forwardsPresses;

        private SwapKeyMapping(String name, boolean forwardsPresses) {
            super(name, InputConstants.Type.KEYSYM, InputConstants.KEY_LSHIFT, CATEGORY);
            this.forwardsPresses = forwardsPresses;
        }

        @Override
        public void setDown(boolean down) {
            super.setDown(down);
            if (forwardsPresses && !isUnbound()) {
                for (KeyMapping other : Minecraft.getInstance().options.keyMappings) {
                    if (!(other instanceof SwapKeyMapping) && other.saveString().equals(saveString())) {
                        other.setDown(down);
                    }
                }
            }
        }
    }

    /**
     * The keys to register: the equipment one always, and each other one only when the integration that uses it is
     * installed (the curios key needs Curios and Curious Armor Stands). Also makes the game read them for clicks.
     *
     * @param vanillaKeyMap whether the loader's key map is the vanilla one (one binding per key), as on Fabric
     */
    public static List<KeyMapping> mappings(boolean vanillaKeyMap) {
        equipment = new SwapKeyMapping("key." + MOD_ID + ".equipment", vanillaKeyMap);
        List<KeyMapping> mappings = new ArrayList<>(List.of(equipment));
        for (StandIntegration integration : IntegrationRegistry.installed()) {
            if (integration.action() == SwapAction.CURIOS) {
                curios = new SwapKeyMapping("key." + MOD_ID + ".curios", vanillaKeyMap);
                mappings.add(curios);
                curiosRegistered = true;
            }
        }
        SwapKeys.installClient(SwapKeyMappings::isHeld);
        return mappings;
    }

    public static boolean isHeld(SwapAction action) {
        return switch (action) {
            case EQUIPMENT -> equipment != null && down(equipment);
            case CURIOS -> curiosRegistered && down(curios);
        };
    }

    private static boolean down(KeyMapping mapping) {
        if (mapping.isUnbound()) {
            return false;
        }
        InputConstants.Key key = InputConstants.getKey(mapping.saveString());
        Window window = Minecraft.getInstance().getWindow();
        return switch (key.getType()) {
            case KEYSYM -> InputConstants.isKeyDown(window, key.getValue());
            case MOUSE -> GLFW.glfwGetMouseButton(window.handle(), key.getValue()) == GLFW.GLFW_PRESS;
            default -> mapping.isDown();
        };
    }
}
