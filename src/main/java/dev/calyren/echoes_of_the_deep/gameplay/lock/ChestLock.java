package dev.calyren.echoes_of_the_deep.gameplay.lock;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public record ChestLock(boolean locked, String password) {
    public static final Codec<ChestLock> CODEC =
            RecordCodecBuilder.create(instance ->
                    instance.group(
                            Codec.BOOL.fieldOf("locked").forGetter(ChestLock::locked),
                            Codec.STRING.fieldOf("password").forGetter(ChestLock::password)).apply(instance, ChestLock::new)
            );

    public static final ChestLock NONE = new ChestLock(false, "");

    public boolean hasPassword() {
        return !password.isEmpty();
    }
}