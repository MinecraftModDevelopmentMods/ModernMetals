package zone.moddev.mc.modernmetals.client;

import zone.moddev.mc.modernmetals.content.FluidContent;
import zone.moddev.mc.modernmetals.content.ModContent;
import zone.moddev.mc.modernmetals.entity.ModEntities;
import net.minecraft.block.Block;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.TrapDoorBlock;
import net.minecraft.block.PaneBlock;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.RenderTypeLookup;
import net.minecraft.item.Item;
import net.minecraft.item.BowItem;
import net.minecraft.item.ShieldItem;
import net.minecraft.item.FishingRodItem;
import net.minecraft.item.ItemModelsProperties;
import net.minecraft.item.Items;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

import net.minecraftforge.client.event.ColorHandlerEvent;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.fml.ExtensionPoint;
import net.minecraftforge.fml.ModLoadingContext;
import zone.moddev.mc.orespawn.api.client.WorldSettingsExtensionRegistry;

public final class ClientSetup {
    private ClientSetup() {}

    public static void register() {
        ModLoadingContext.get().registerExtensionPoint(ExtensionPoint.CONFIGGUIFACTORY,
                () -> (minecraft, parent) -> new ModernMetalsConfigScreen(parent));
        WorldSettingsExtensionRegistry.registerConfigScreen("modernmetals", ModernMetalsConfigScreen::new);
        net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext.get().getModEventBus()
                .addListener(ClientSetup::registerBucketColours);
        net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext.get().getModEventBus()
                .addListener(ClientSetup::setupRendering);
    }

    private static void setupRendering(FMLClientSetupEvent event) {
        RenderingRegistry.registerEntityRenderingHandler(ModEntities.CUSTOM_ARROW.get(), MaterialProjectileRenderer::new);
        RenderingRegistry.registerEntityRenderingHandler(ModEntities.CUSTOM_BOLT.get(), MaterialProjectileRenderer::new);
        event.enqueueWork(() -> {
            registerRenderLayers();
            registerItemProperties();
        });
    }

    private static void registerItemProperties() {
        for (zone.moddev.mc.modernmetals.content.RegistryHandle<Item> handle : ModContent.itemsById().values()) {
            Item item = handle.get();
            Item reference;
            String[] properties;
            if (item instanceof BowItem) {
                // Modern Metals crossbows retain their bow-style draw and release behaviour.
                reference = Items.BOW;
                properties = new String[]{"pull", "pulling"};
            } else if (item instanceof ShieldItem) {
                reference = Items.SHIELD;
                properties = new String[]{"blocking"};
            } else if (item instanceof FishingRodItem) {
                reference = Items.FISHING_ROD;
                properties = new String[]{"cast"};
            } else continue;
            for (String property : properties) {
                ResourceLocation key = new ResourceLocation(property);
                ItemModelsProperties.register(item, key, ItemModelsProperties.getProperty(reference, key));
            }
        }
    }

    private static void registerRenderLayers() {
        ModContent.blocksById().forEach((name, handle) -> {
            Block block = handle.get();
            if (ModContent.usesOreOverlay(block) || block instanceof DoorBlock
                    || block instanceof TrapDoorBlock || block instanceof PaneBlock) {
                RenderTypeLookup.setRenderLayer(block, RenderType.cutoutMipped());
            }
        });
        for (FluidContent fluid : ModContent.fluids().values()) {
            RenderTypeLookup.setRenderLayer(fluid.source().get(), RenderType.translucent());
            RenderTypeLookup.setRenderLayer(fluid.flowing().get(), RenderType.translucent());
            RenderTypeLookup.setRenderLayer(fluid.block().get(), RenderType.translucent());
        }
    }

    private static void registerBucketColours(ColorHandlerEvent.Item event) {
        for (final FluidContent content : ModContent.fluids().values()) {
            event.getItemColors().register((stack, tintIndex) -> tintIndex == 1
                    ? ModContent.fluidColour(content.source().get()) : 0xFFFFFF,
                    content.bucket().get());
        }
    }
}
