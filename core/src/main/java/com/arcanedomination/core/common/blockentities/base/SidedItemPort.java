package com.arcanedomination.core.common.blockentities.base;

import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

/** Automation view: the product is extract-only, the optional input is insert-only.
 * The underlying inventory remains unrestricted for menus and internal transactions.
 */
public final class SidedItemPort implements ResourceHandler<ItemResource> {
    private final IOResourceHandler inventory;
    private final int input;
    private final int output;
    public SidedItemPort(IOResourceHandler inventory, int input, int output) {
        this.inventory = inventory;
        this.input = input;
        this.output = output;
    }
    @Override public int size() { return input < 0 ? 1 : 2; }
    private int slot(int index) {
        if (index < 0 || index >= size()) throw new IndexOutOfBoundsException(index);
        return index == 0 ? output : input;
    }
    @Override public ItemResource getResource(int index) {
        int slot = slot(index);
        // Input-only contents must not be advertised as extractable inventory.
        return index == 0 ? inventory.getResource(slot) : ItemResource.EMPTY;
    }
    @Override public long getAmountAsLong(int index) {
        int slot = slot(index);
        return index == 0 ? inventory.getAmountAsLong(slot) : 0;
    }
    @Override public long getCapacityAsLong(int index, ItemResource resource) {
        int slot = slot(index);
        return index == 0 ? 0 : inventory.getCapacityAsLong(slot, resource);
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
