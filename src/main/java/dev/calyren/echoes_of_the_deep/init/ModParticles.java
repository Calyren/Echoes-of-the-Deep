package dev.calyren.echoes_of_the_deep.init;

import dev.calyren.echoes_of_the_deep.EchoesoftheDeep;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModParticles {
    public static final DeferredRegister<ParticleType<?>> PARTICLE_TYPES =
            DeferredRegister.create(BuiltInRegistries.PARTICLE_TYPE, EchoesoftheDeep.MODID);

    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> ECHO =
            PARTICLE_TYPES.register("echo", () -> new SimpleParticleType(false));
}
