package com.radaeli.universalarmorstandsswap.forge;

import com.radaeli.universalarmorstandsswap.Integrations;
import com.radaeli.universalarmorstandsswap.integration.IntegrationRegistry;
import com.radaeli.universalarmorstandsswap.integration.curios.CuriosArmorStandIntegration;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

/** Forge mod entry point. */
@Mod(UniversalArmorStandsSwapForge.MOD_ID)
public final class UniversalArmorStandsSwapForge {
    public static final String MOD_ID = "universal_armor_stands_swap";
    private static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public UniversalArmorStandsSwapForge() {
        Integrations.install(ForgePlatform.INSTANCE, List.of(
                // Only called when Curios and Curious Armor Stands are both loaded: the class is never touched otherwise.
                new IntegrationRegistry.Optional(
                        List.of(CuriosArmorStandIntegration.CURIOS_ID, CuriosArmorStandIntegration.CURIOUS_ARMOR_STANDS_ID),
                        CuriosArmorStandIntegration::new)));
        ForgeNetwork.register();
        FMLJavaModLoadingContext.get().getModEventBus()
                .addListener((FMLCommonSetupEvent event) -> event.enqueueWork(ShiftSwapEvents::register));
        LOGGER.info("{} initialized on Forge", MOD_ID);
    }
}
