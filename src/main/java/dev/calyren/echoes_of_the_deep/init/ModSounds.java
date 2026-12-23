package dev.calyren.echoes_of_the_deep.init;

import dev.calyren.echoes_of_the_deep.EchoesoftheDeep;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.SoundType;
import net.neoforged.neoforge.common.util.DeferredSoundType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUND_EVENTS =
            DeferredRegister.create(Registries.SOUND_EVENT, EchoesoftheDeep.MODID);

    public static final DeferredHolder<SoundEvent, SoundEvent> VASE_BREAK = register("vase_block_break");
    public static final DeferredHolder<SoundEvent, SoundEvent> VASE_STEP = register("vase_block_step");

    public static final DeferredHolder<SoundEvent, SoundEvent> DEEPSLATE_CHEST_OPEN = register("deepslate_chest_open");
    public static final DeferredHolder<SoundEvent, SoundEvent> DEEPSLATE_CHEST_CLOSE = register("deepslate_chest_close");

    public static final SoundType VASE_SOUNDS = new DeferredSoundType(1.0F, 1.0F,
            VASE_BREAK, VASE_STEP,
            () -> SoundEvents.METAL_PLACE, () -> SoundEvents.METAL_HIT, () -> SoundEvents.METAL_FALL);

    private static DeferredHolder<SoundEvent, SoundEvent> register(String name) {
        return SOUND_EVENTS.register(name, () -> SoundEvent.createVariableRangeEvent(
                ResourceLocation.fromNamespaceAndPath(EchoesoftheDeep.MODID, name)));
    }
}
