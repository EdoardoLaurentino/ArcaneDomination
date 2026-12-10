package com.arcanedomination.rifts.common.mixing;

import com.arcanedomination.rifts.common.recipe.NoeticMixingRecipe;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.transaction.Transaction;

/** Shared transactional mixer. Inputs and outputs are distinct inventories.
 * A null energy handler is legal only for the unpowered standalone mixer.
 * Noetic fluid is never a mandatory operating cost; fluids listed in recipes are ingredients.
 */
public final class MixingEngine {
    private MixingEngine() {}

    public static boolean canProcess(NoeticMixingRecipe recipe,
            ResourceHandler<ItemResource> itemIn, ResourceHandler<FluidResource> fluidIn,
            ResourceHandler<ItemResource> itemOut, ResourceHandler<FluidResource> fluidOut) {
        return process(recipe, itemIn, fluidIn, itemOut, fluidOut, null, 0, false);
    }

    public static boolean finish(NoeticMixingRecipe recipe,
            ResourceHandler<ItemResource> itemIn, ResourceHandler<FluidResource> fluidIn,
            ResourceHandler<ItemResource> itemOut, ResourceHandler<FluidResource> fluidOut,
            EnergyHandler energy, int fe) {
        return process(recipe, itemIn, fluidIn, itemOut, fluidOut, energy, fe, true);
    }

    private static boolean process(NoeticMixingRecipe recipe,
            ResourceHandler<ItemResource> itemIn, ResourceHandler<FluidResource> fluidIn,
            ResourceHandler<ItemResource> itemOut, ResourceHandler<FluidResource> fluidOut,
            EnergyHandler energy, int fe, boolean commit) {
        try (Transaction tx = Transaction.openRoot()) {
            for (var input : recipe.itemsIn()) {
                int remaining = input.amount();
                for (int i=0; i<itemIn.size() && remaining>0; i++) {
                    var r = itemIn.getResource(i);
                    if (!r.isEmpty() && BuiltInRegistries.ITEM.getKey(r.toStack(1).getItem()).equals(input.id()))
                        remaining -= itemIn.extract(i,r,remaining,tx);
                }
                if (remaining!=0) return false;
            }
            for (var input : recipe.fluidsIn()) {
                int remaining = input.amount();
                for (int i=0; i<fluidIn.size() && remaining>0; i++) {
                    var r = fluidIn.getResource(i);
                    if (!r.isEmpty() && BuiltInRegistries.FLUID.getKey(r.toStack(1).getFluid()).equals(input.id()))
                        remaining -= fluidIn.extract(i,r,remaining,tx);
                }
                if (remaining!=0) return false;
            }
            for (var output : recipe.itemsOut()) {
                var r = ItemResource.of(new ItemStack(BuiltInRegistries.ITEM.getValue(output.id())));
                if (r.isEmpty()) return false;
                int remaining=output.amount();
                for (int i=0; i<itemOut.size() && remaining>0; i++) remaining-=itemOut.insert(i,r,remaining,tx);
                if (remaining!=0) return false;
            }
            for (var output : recipe.fluidsOut()) {
                var r = FluidResource.of(new FluidStack(BuiltInRegistries.FLUID.getValue(output.id()),1));
                if (r.isEmpty()) return false;
                int remaining=output.amount();
                for (int i=0; i<fluidOut.size() && remaining>0; i++) remaining-=fluidOut.insert(i,r,remaining,tx);
                if (remaining!=0) return false;
            }
            if (fe<0 || (fe>0 && (energy==null || energy.extract(fe,tx)!=fe))) return false;
            if (commit) tx.commit();
            return true;
        }
    }
}
