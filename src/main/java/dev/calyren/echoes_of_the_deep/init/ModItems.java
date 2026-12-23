package dev.calyren.echoes_of_the_deep.init;

import dev.calyren.echoes_of_the_deep.EchoesoftheDeep;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(EchoesoftheDeep.MODID);

    public static final DeferredItem<Item> ANCIENT_VASE_SHARDS =
            ITEMS.register("ancient_vase_shards", () -> new Item(new Item.Properties()));

    public static final DeferredItem<BlockItem> TRAPPED_SMALL_VASE =
            ITEMS.register("trapped_small_vase", () -> new BlockItem(ModBlocks.TRAPPED_SMALL_VASE.get(), new Item.Properties()));
    public static final DeferredItem<BlockItem> TRAPPED_BIG_VASE =
            ITEMS.register("trapped_big_vase", () -> new BlockItem(ModBlocks.TRAPPED_BIG_VASE.get(), new Item.Properties()));
    public static final DeferredItem<BlockItem> TRAPPED_TALL_VASE =
            ITEMS.register("trapped_tall_vase", () -> new BlockItem(ModBlocks.TRAPPED_TALL_VASE.get(), new Item.Properties()));

    public static final DeferredItem<BlockItem> SMALL_VASE =
            ITEMS.register("small_vase", () -> new BlockItem(ModBlocks.SMALL_VASE.get(), new Item.Properties()));
    public static final DeferredItem<BlockItem> BIG_VASE =
            ITEMS.register("big_vase", () -> new BlockItem(ModBlocks.BIG_VASE.get(), new Item.Properties()));
    public static final DeferredItem<BlockItem> TALL_VASE =
            ITEMS.register("tall_vase", () -> new BlockItem(ModBlocks.TALL_VASE.get(), new Item.Properties()));

    public static final DeferredItem<BlockItem> DEEPSLATE_CHEST =
            ITEMS.register("deepslate_chest", () -> new BlockItem(ModBlocks.DEEPSLATE_CHEST.get(), new Item.Properties()));

    public static final DeferredItem<Item> CHEST_LOCK =
            ITEMS.register("chest_lock", () -> new Item(new Item.Properties().stacksTo(16)));
}
