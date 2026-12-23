package com.example.ashghoul;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = AshGhoul.ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class Client {
    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers e) {
        AshGhoul.MOBS.forEach((kind, type) -> e.registerEntityRenderer(type.get(), Renderer::new));
    }

    static class Renderer extends HumanoidMobRenderer<NamedMob, HumanoidModel<NamedMob>> {
        Renderer(EntityRendererProvider.Context c) {
            super(c, new HumanoidModel<>(c.bakeLayer(ModelLayers.ZOMBIE)), 0.5f);
            addLayer(new HumanoidArmorLayer<>(this,
                    new HumanoidModel<>(c.bakeLayer(ModelLayers.ZOMBIE_INNER_ARMOR)),
                    new HumanoidModel<>(c.bakeLayer(ModelLayers.ZOMBIE_OUTER_ARMOR)), c.getModelManager()));
        }
        @Override
        public ResourceLocation getTextureLocation(NamedMob m) {
            return new ResourceLocation(AshGhoul.ID, "textures/entity/" + m.kind.id + ".png");
        }
    }
}
