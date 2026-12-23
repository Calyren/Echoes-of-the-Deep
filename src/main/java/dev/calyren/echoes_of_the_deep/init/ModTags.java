package dev.calyren.echoes_of_the_deep.init;

import dev.calyren.echoes_of_the_deep.EchoesoftheDeep;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.levelgen.structure.Structure;

public class ModTags {
    public static final TagKey<Structure> HAS_TRAPPED_VASES = TagKey.create(Registries.STRUCTURE,
            ResourceLocation.fromNamespaceAndPath(EchoesoftheDeep.MODID, "has_trapped_vases"));
}
