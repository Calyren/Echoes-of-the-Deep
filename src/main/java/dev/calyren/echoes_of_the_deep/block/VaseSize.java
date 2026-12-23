package dev.calyren.echoes_of_the_deep.block;

import com.mojang.serialization.Codec;

import net.minecraft.util.StringRepresentable;

public enum VaseSize implements StringRepresentable {
    SMALL("small", 1),
    BIG("big", 2),
    TALL("tall", 3);

    public static final Codec<VaseSize> CODEC = StringRepresentable.fromEnum(VaseSize::values);

    private final String name;
    public final int height;

    VaseSize(String name, int height) {
        this.name = name;
        this.height = height;
    }

    @Override
    public String getSerializedName() {
        return name;
    }

    public int yOffset(VasePart part) {
        return switch (part) {
            case LOWER -> 0;
            case MIDDLE -> 1;
            case UPPER -> height - 1;
        };
    }

    public VasePart partAt(int offset) {
        if (offset == 0) return VasePart.LOWER;
        if (offset == height - 1) return VasePart.UPPER;
        return VasePart.MIDDLE;
    }
}
