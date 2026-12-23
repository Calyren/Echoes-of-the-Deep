package dev.calyren.echoes_of_the_deep.client;

import dev.calyren.echoes_of_the_deep.client.particle.EchoParticle;
import dev.calyren.echoes_of_the_deep.init.ModBlockEntities;
import dev.calyren.echoes_of_the_deep.init.ModItems;
import dev.calyren.echoes_of_the_deep.init.ModParticles;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

public class ClientSetup {
    public static void registerParticleProviders(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(ModParticles.ECHO.get(), EchoParticle.Provider::new);
    }

    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ModBlockEntities.DEEPSLATE_CHEST.get(), DeepslateChestRenderer::new);
    }

    public static void registerClientExtensions(RegisterClientExtensionsEvent event) {
        event.registerItem(new IClientItemExtensions() {
            private DeepslateChestItemRenderer renderer;

            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (renderer == null) renderer = new DeepslateChestItemRenderer();
                return renderer;
            }
        }, ModItems.DEEPSLATE_CHEST.get());
    }
}
