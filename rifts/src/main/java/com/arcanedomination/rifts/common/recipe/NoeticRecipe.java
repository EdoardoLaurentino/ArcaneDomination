package com.arcanedomination.rifts.common.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.resources.Identifier;
import java.util.List;

/** Immutable datapack definition. Arbitrary namespaced discipline identifiers are accepted. */
public record NoeticRecipe(Identifier discipline, Template template, int fluidCost, int duration, List<Output> outputs, int priority) {
    public record Template(Identifier item) {
        public static final Codec<Template> CODEC=RecordCodecBuilder.create(i->i.group(Identifier.CODEC.fieldOf("item").forGetter(Template::item)).apply(i,Template::new));
    }
    public record Output(Identifier id,int count) {
        public static final Codec<Output> CODEC=RecordCodecBuilder.create(i->i.group(Identifier.CODEC.fieldOf("id").forGetter(Output::id),Codec.intRange(1,64).fieldOf("count").forGetter(Output::count)).apply(i,Output::new));
    }
    public static final Codec<NoeticRecipe> CODEC=RecordCodecBuilder.create(i->i.group(
        Identifier.CODEC.fieldOf("discipline").forGetter(NoeticRecipe::discipline),
        Template.CODEC.fieldOf("template").forGetter(NoeticRecipe::template),
        Codec.intRange(1,100000000).fieldOf("fluid_cost").forGetter(NoeticRecipe::fluidCost),
        Codec.intRange(1,72000).fieldOf("duration").forGetter(NoeticRecipe::duration),
        Output.CODEC.listOf(1,16).fieldOf("outputs").forGetter(NoeticRecipe::outputs),
        Codec.intRange(-10000,10000).optionalFieldOf("priority",0).forGetter(NoeticRecipe::priority)
    ).apply(i,NoeticRecipe::new));
    public NoeticRecipe { outputs=List.copyOf(outputs); }
}
