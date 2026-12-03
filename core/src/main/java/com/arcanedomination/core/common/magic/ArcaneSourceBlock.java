package com.arcanedomination.core.common.magic;

import net.minecraft.world.level.block.Block;

public final class ArcaneSourceBlock extends Block {
    private final Discipline discipline;

    public ArcaneSourceBlock(Properties properties, Discipline discipline) {
        super(properties);
        this.discipline = discipline;
    }

    public Discipline discipline() { return discipline; }
}
