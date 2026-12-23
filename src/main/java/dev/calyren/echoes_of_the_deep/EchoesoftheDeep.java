package dev.calyren.echoes_of_the_deep;

import dev.calyren.echoes_of_the_deep.block.VaseBlock;
import dev.calyren.echoes_of_the_deep.block.entity.VaseBlockEntity;
import dev.calyren.echoes_of_the_deep.block.entity.VaseItemHandler;
import dev.calyren.echoes_of_the_deep.event.VaseEvents;
import dev.calyren.echoes_of_the_deep.gameplay.lock.ChestLockCapabilities;
import dev.calyren.echoes_of_the_deep.gameplay.lock.ChestLockEvents;
import dev.calyren.echoes_of_the_deep.gameplay.lock.LockpickManager;
import dev.calyren.echoes_of_the_deep.init.*;
import net.minecraft.world.Container;
import net.minecraft.world.level.block.ChestBlock;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.items.wrapper.InvWrapper;
import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import dev.calyren.echoes_of_the_deep.client.ClientSetup;
import dev.calyren.echoes_of_the_deep.worldgen.VaseSpawner;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Items;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;

import net.minecraft.world.item.CreativeModeTab.TabVisibility;
import net.minecraft.world.item.ItemStack;

@Mod(EchoesoftheDeep.MODID)
public class EchoesoftheDeep {
    public static final String MODID = "echoes_of_the_deep";
    public static final Logger LOGGER = LogUtils.getLogger();

    public EchoesoftheDeep(IEventBus modEventBus, ModContainer modContainer) {
        ModAttachments.ATTACHMENT_TYPES.register(modEventBus);
        ModSounds.SOUND_EVENTS.register(modEventBus);
        ModParticles.PARTICLE_TYPES.register(modEventBus);
        ModBlocks.BLOCKS.register(modEventBus);
        ModItems.ITEMS.register(modEventBus);
        ModBlockEntities.BLOCK_ENTITIES.register(modEventBus);

        modEventBus.addListener(this::registerCapabilities);
        modEventBus.addListener(EventPriority.HIGHEST, ChestLockCapabilities::register);
        modEventBus.addListener(this::addCreative);

        NeoForge.EVENT_BUS.addListener(VaseEvents::onRightClickBlock);
        NeoForge.EVENT_BUS.addListener(VaseSpawner::onChunkLoad);
        NeoForge.EVENT_BUS.addListener(ChestLockEvents::onRightClickBlock);
        NeoForge.EVENT_BUS.addListener(ChestLockEvents::onBlockBreak);
        NeoForge.EVENT_BUS.addListener(LockpickManager::onServerTick);
        NeoForge.EVENT_BUS.addListener(LockpickManager::onLogout);
        NeoForge.EVENT_BUS.addListener(LockpickManager::onServerStopping);

        if (FMLEnvironment.dist == Dist.CLIENT) {
            modEventBus.addListener(ClientSetup::registerParticleProviders);
            modEventBus.addListener(ClientSetup::registerRenderers);
            modEventBus.addListener(ClientSetup::registerClientExtensions);
        }
    }

    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS) {
            ItemStack after = Items.DECORATED_POT.getDefaultInstance();

            ItemStack big = ModItems.BIG_VASE.get().getDefaultInstance();
            ItemStack tall = ModItems.TALL_VASE.get().getDefaultInstance();
            ItemStack small = ModItems.SMALL_VASE.get().getDefaultInstance();

            ItemStack trappedBig = ModItems.TRAPPED_BIG_VASE.get().getDefaultInstance();
            ItemStack trappedTall = ModItems.TRAPPED_TALL_VASE.get().getDefaultInstance();
            ItemStack trappedSmall = ModItems.TRAPPED_SMALL_VASE.get().getDefaultInstance();

            event.insertAfter(after, big, TabVisibility.PARENT_AND_SEARCH_TABS);
            event.insertAfter(big, tall, TabVisibility.PARENT_AND_SEARCH_TABS);
            event.insertAfter(tall, small, TabVisibility.PARENT_AND_SEARCH_TABS);
            event.insertAfter(small, trappedBig, TabVisibility.PARENT_AND_SEARCH_TABS);
            event.insertAfter(trappedBig, trappedTall, TabVisibility.PARENT_AND_SEARCH_TABS);
            event.insertAfter(trappedTall, trappedSmall, TabVisibility.PARENT_AND_SEARCH_TABS);

            ItemStack chestAnchor = Items.CHEST.getDefaultInstance();
            ItemStack deepslateChest = ModItems.DEEPSLATE_CHEST.get().getDefaultInstance();

            if (event.getParentEntries().contains(chestAnchor) && event.getSearchEntries().contains(chestAnchor)) {
                event.insertAfter(chestAnchor, deepslateChest, TabVisibility.PARENT_AND_SEARCH_TABS);
            } else {
                event.accept(deepslateChest);
            }

            if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
                event.accept(ModItems.CHEST_LOCK.get());
            }
        }
        if (event.getTabKey() == CreativeModeTabs.INGREDIENTS) {
            event.accept(ModItems.ANCIENT_VASE_SHARDS.get());
        }
    }

    private void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlock(Capabilities.ItemHandler.BLOCK, (level, pos, state, be, side) -> {
            if (state.getBlock() instanceof VaseBlock vase) {
                VaseBlockEntity vaseEntity = vase.getVaseEntity(level, pos, state);
                return vaseEntity == null ? null : new VaseItemHandler(vaseEntity);
            }
            return null;
        }, ModBlocks.SMALL_VASE.get(), ModBlocks.BIG_VASE.get(), ModBlocks.TALL_VASE.get());
        event.registerBlock(Capabilities.ItemHandler.BLOCK, (level, pos, state, be, side) -> {
            if (state.getBlock() instanceof ChestBlock chest) {
                Container container = ChestBlock.getContainer(chest, state, level, pos, true);
                return container == null ? null : new InvWrapper(container);
            }
            return null;
        }, ModBlocks.DEEPSLATE_CHEST.get());
    }
}
