/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.items;

import java.util.Objects;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemUtil;

/// @deprecated Use [ResourceHandler] with an [ItemResource] instead. Code that is written against [IItemHandler] but receives
///             a `ResourceHandler<ItemResource>` can temporarily use [IItemHandler#of] to ease migration.
@Deprecated(since = "1.21.9", forRemoval = true)
public interface IItemHandler {
    /// Creates a wrapper around an item [ResourceHandler], to present it as a legacy [IItemHandler].
    ///
    /// This class is intended to make migration easier for code that expects an [IItemHandler].
    ///
    /// @apiNote The [#insertItem] and [#extractItem] implementations will open new root transactions,
    ///          so this wrapper cannot be used from a transactional context (such as [ResourceHandler#insert]).
    static IItemHandler of(ResourceHandler<ItemResource> handler) {
        Objects.requireNonNull(handler, "handler");

        return new ItemResourceHandlerAdapter(handler);
    }

    /// Returns the number of slots available
    ///
    /// @return The number of slots available
    /// @deprecated Use [ResourceHandler#size()] instead.
    @Deprecated(since = "1.21.9", forRemoval = true)
    int getSlots();

    /// Returns the ItemStack in a given slot.
    /// The result's stack size may be greater than the itemstack's max size.
    /// If the result is empty, then the slot is empty.
    ///
    /// **IMPORTANT:** This ItemStack _MUST NOT_ be modified. This method is not for
    /// altering an inventory's contents. Any implementers who are able to detect
    /// modification through this method should throw an exception.
    ///
    /// **_SERIOUSLY: DO NOT MODIFY THE RETURNED ITEMSTACK_**
    ///
    /// @param slot Slot to query
    /// @return ItemStack in given slot. Empty Itemstack if the slot is empty.
    /// @deprecated Use [ResourceHandler#getResource] and [ResourceHandler#getAmountAsInt] instead.
    ///             Alternatively use the [ItemUtil#getStack] helper.
    @Deprecated(since = "1.21.9", forRemoval = true)
    ItemStack getStackInSlot(int slot);

    /// Inserts an ItemStack into the given slot and return the remainder.
    /// The ItemStack _should not_ be modified in this function!
    ///
    /// Note: This behaviour is subtly different from [IFluidHandler#fill(FluidStack, IFluidHandler.FluidAction)]
    ///
    /// @param slot     Slot to insert into.
    /// @param stack    ItemStack to insert. This must not be modified by the item handler.
    /// @param simulate If true, the insertion is only simulated
    /// @return The remaining ItemStack that was not inserted (if the entire stack is accepted, then return an empty ItemStack).
    ///         May be the same as the input ItemStack if unchanged, otherwise a new ItemStack.
    ///         The returned ItemStack can be safely modified after.
    /// @deprecated Use [ResourceHandler#insert] instead.
    ///             Note that [ResourceHandler#insert] returns **how much was inserted**,
    ///             unlike this method which returns the leftover (i.e. how much was **not** inserted).
    ///             Alternatively use the [ItemUtil#insertItemReturnRemaining] helper.
    @Deprecated(since = "1.21.9", forRemoval = true)
    ItemStack insertItem(int slot, ItemStack stack, boolean simulate);

    /// Extracts an ItemStack from the given slot.
    ///
    /// The returned value must be empty if nothing is extracted,
    /// otherwise its stack size must be less than or equal to `amount` and [ItemStack#getMaxStackSize()].
    ///
    /// @param slot     Slot to extract from.
    /// @param amount   Amount to extract (may be greater than the current stack's max limit)
    /// @param simulate If true, the extraction is only simulated
    /// @return ItemStack extracted from the slot, must be empty if nothing can be extracted.
    ///         The returned ItemStack can be safely modified after, so item handlers should return a new or copied stack.
    /// @deprecated Use [ResourceHandler#extract] instead.
    @Deprecated(since = "1.21.9", forRemoval = true)
    ItemStack extractItem(int slot, int amount, boolean simulate);

    /// Retrieves the maximum stack size allowed to exist in the given slot.
    ///
    /// @param slot Slot to query.
    /// @return The maximum stack size allowed in the slot.
    /// @deprecated Use [ResourceHandler#getCapacityAsInt] instead,
    ///             passing [ItemResource#EMPTY] as the resource to retrieve a general slot limit.
    @Deprecated(since = "1.21.9", forRemoval = true)
    int getSlotLimit(int slot);

    /// This function re-implements the vanilla function [Container#canPlaceItem(int, ItemStack)].
    /// It should be used instead of simulated insertions in cases where the contents and state of the inventory are
    /// irrelevant, mainly for the purpose of automation and logic (for instance, testing if a minecart can wait
    /// to deposit its items into a full inventory, or if the items in the minecart can never be placed into the
    /// inventory and should move on).
    ///
    ///   - isItemValid is false when insertion of the item is never valid.
    ///   - When isItemValid is true, no assumptions can be made and insertion must be simulated case-by-case.
    ///   - The actual items in the inventory, its fullness, or any other state are **not** considered by isItemValid.
    ///
    /// @param slot  Slot to query for validity
    /// @param stack Stack to test with for validity
    ///
    /// @return true if the slot can insert the ItemStack, not considering the current state of the inventory.
    ///         false if the slot can never insert the ItemStack in any situation.
    /// @deprecated Use [ResourceHandler#isValid] instead, however note that it doesn't make the same strong guarantees
    ///             regarding how long a resource is valid. In other words: the result of `isValid` might change.
    @Deprecated(since = "1.21.9", forRemoval = true)
    boolean isItemValid(int slot, ItemStack stack);
}
