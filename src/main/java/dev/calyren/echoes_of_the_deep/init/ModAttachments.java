package dev.calyren.echoes_of_the_deep.init;

import java.util.function.Supplier;

import com.mojang.serialization.Codec;

import dev.calyren.echoes_of_the_deep.EchoesoftheDeep;
import dev.calyren.echoes_of_the_deep.gameplay.lock.ChestLock;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public class ModAttachments {
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, EchoesoftheDeep.MODID);

    public static final Supplier<AttachmentType<Boolean>> VASES_PLACED = ATTACHMENT_TYPES.register("vases_placed",
            () -> AttachmentType.builder(() -> false).serialize(Codec.BOOL).build());

    public static final Supplier<AttachmentType<ChestLock>> CHEST_LOCK = ATTACHMENT_TYPES.register("chest_lock",
            () -> AttachmentType.builder(() -> ChestLock.NONE).serialize(ChestLock.CODEC).build());
}
