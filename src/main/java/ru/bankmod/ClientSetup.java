package ru.bankmod;

import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = BankMod.ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientSetup {
    private static final ModelLayerLocation BANKER =
            new ModelLayerLocation(new ResourceLocation(BankMod.ID, "banker"), "main");
    private static final ModelLayerLocation COLLECTOR =
            new ModelLayerLocation(new ResourceLocation(BankMod.ID, "collector"), "main");

    @SubscribeEvent
    public static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(BANKER, NpcModel::banker);
        event.registerLayerDefinition(COLLECTOR, NpcModel::collector);
    }

    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(Content.BANKER.get(), c -> new Renderer<BankerEntity>(c, BANKER, "banker"));
        event.registerEntityRenderer(Content.COLLECTOR.get(),
                c -> new Renderer<CollectorEntity>(c, COLLECTOR, "collector"));
    }

    private static final class Renderer<T extends Mob> extends HumanoidMobRenderer<T, NpcModel<T>> {
        private final ResourceLocation texture;

        Renderer(EntityRendererProvider.Context context, ModelLayerLocation layer, String name) {
            super(context, new NpcModel<>(context.bakeLayer(layer)), 0.5F);
            texture = new ResourceLocation(BankMod.ID, "textures/entity/" + name + ".png");
        }

        @Override
        public ResourceLocation getTextureLocation(T entity) {
            return texture;
        }
    }

    private ClientSetup() {}
}
