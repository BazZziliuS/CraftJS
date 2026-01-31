package org.cloudea.craftjs.api;

public record SlotDefinition(int x, int y, int maxStackSize, SlotType type) {
    public enum SlotType {
        INPUT,
        OUTPUT,
        FUEL,
        CATALYST
    }

    public SlotDefinition(int x, int y) {
        this(x, y, 64, SlotType.INPUT);
    }

    public SlotDefinition(int x, int y, SlotType type) {
        this(x, y, 64, type);
    }
}
