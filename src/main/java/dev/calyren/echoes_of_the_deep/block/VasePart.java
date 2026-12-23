package dev.calyren.echoes_of_the_deep.block;

import net.minecraft.util.StringRepresentable;

public enum VasePart implements StringRepresentable {
    LOWER("lower"),
    MIDDLE("middle"),
    UPPER("upper");

    private final String name;

    VasePart(String name) {
        this.name = name;
    }

    @Override
    public String getSerializedName() {
        return name;
    }
}
