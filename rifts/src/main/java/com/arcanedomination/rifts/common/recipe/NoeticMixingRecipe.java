package com.arcanedomination.rifts.common.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.resources.Identifier;
import java.util.List;

/** Shared recipe definition for the standalone and facility mixers. */
public record NoeticMixingRecipe(List<Stack> itemsIn, List<Stack> fluidsIn,
                                 List<Stack> itemsOut, List<Stack> fluidsOut, int duration) {
    public record Stack(Identifier id, int amount) {
        public static final Codec<Stack> CODEC = RecordCodecBuilder.create(i -> i.group(
            Identifier.CODEC.fieldOf("id").forGetter(Stack::id),
            Codec.intRange(1, 100000000).fieldOf("amount").forGetter(Stack::amount)
        ).apply(i, Stack::new));
    }
    public static final Codec<NoeticMixingRecipe> CODEC = RecordCodecBuilder.create(i -> i.group(
        Stack.CODEC.listOf(0, 16).optionalFieldOf("items_in", List.of()).forGetter(NoeticMixingRecipe::itemsIn),
        Stack.CODEC.listOf(0, 6).optionalFieldOf("fluids_in", List.of()).forGetter(NoeticMixingRecipe::fluidsIn),
        Stack.CODEC.listOf(0, 16).optionalFieldOf("items_out", List.of()).forGetter(NoeticMixingRecipe::itemsOut),
        Stack.CODEC.listOf(0, 6).optionalFieldOf("fluids_out", List.of()).forGetter(NoeticMixingRecipe::fluidsOut),
        Codec.intRange(1, 72000).fieldOf("duration").forGetter(NoeticMixingRecipe::duration)
    ).apply(i, NoeticMixingRecipe::new));
    public NoeticMixingRecipe {
        itemsIn = List.copyOf(itemsIn); fluidsIn = List.copyOf(fluidsIn);
        itemsOut = List.copyOf(itemsOut); fluidsOut = List.copyOf(fluidsOut);
        if (itemsIn.isEmpty() && fluidsIn.isEmpty()) throw new IllegalArgumentException("Mixer requires inputs");
        if (itemsOut.isEmpty() && fluidsOut.isEmpty()) throw new IllegalArgumentException("Mixer requires outputs");
    }
}
