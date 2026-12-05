package com.arcanedomination.core.common.blockentities.base;

import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

/** Automation view: the product is extract-only, the optional input is insert-only.
 * The underlying inventory remains unrestricted for menus and internal transactions.
 */
public final class SidedItemPort implements ResourceHandler<ItemResource> {
    private final IOResourceHandler inventory;
    private final int[] inputs;
    private final int output;
    public SidedItemPort(IOResourceHandler inventory, int output, int... inputs) {
        this.inventory = inventory;
        this.inputs = inputs.clone();
        this.output = output;
    }
    @Override public int size() { return 1 + inputs.length; }
    private int slot(int index) {
        if (index < 0 || index >= size()) throw new IndexOutOfBoundsException(index);
        return index == 0 ? output : inputs[index - 1];
    }
    @Override public ItemResource getResource(int index) {
        int slot = slot(index);
        return inventory.getResource(slot);
    }
    @Override public long getAmountAsLong(int index) {
        int slot = slot(index);
        return inventory.getAmountAsLong(slot);
    }
    @Override public long getCapacityAsLong(int index, ItemResource resource) {
        int slot = slot(index);
        return inventory.getCapacityAsLong(slot, resource);
    }
    @Override public boolean isValid(int index, ItemResource resource) {
        int slot = slot(index);
        return index != 0 && inventory.isValid(slot, resource);
    }
    @Override public int insert(int index, ItemResource resource, int amount, TransactionContext tx) {
        int slot = slot(index);
        return index == 0 ? 0 : inventory.insert(slot,resource,amount,tx);
    }
    @Override public int extract(int index, ItemResource resource, int amount, TransactionContext tx) {
        int slot = slot(index);
        return index == 0 ? inventory.extract(slot,resource,amount,tx) : 0;
    }
}
