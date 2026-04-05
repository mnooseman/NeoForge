/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.common.crafting;

import java.util.stream.Stream;
import net.minecraft.core.Holder;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import org.jetbrains.annotations.ApiStatus;

/// Interface that modders can implement to create new behaviors for [Ingredient]s.
///
/// This is not directly implemented on vanilla [Ingredient]s, but conversions are possible:
///
///   - [#toVanilla()] converts a custom ingredient to a vanilla [Ingredient].
///   - [Ingredient#getCustomIngredient()] retrieves the custom ingredient inside a vanilla [Ingredient].
///
/// Implementations of this interface **must implement [Object#equals] and [Object#hashCode]**
/// to ensure that the ingredient also supports them.
public interface ICustomIngredient {
    /// Checks if a stack matches this ingredient.
    /// The stack **must not** be modified in any way.
    ///
    /// @param stack the stack to test
    /// @return `true` if the stack matches this ingredient, `false` otherwise
    boolean test(ItemStack stack);

    /// {@return the list of items that this ingredient accepts}
    ///
    /// The following guidelines should be followed for good compatibility:
    ///
    ///   - At least one item must be returned for the ingredient not to be considered empty. Empty ingredients invalidate the entire recipe.
    ///   - The ingredient should return all [Item]s it might possible accept.
    ///     This allows mods that inspect the ingredient to figure out which stacks it might accept.
    ///   - Returned items might not always be accepted by the ingredient, as an ingredient might still perform additional NBT-dependent tests.
    ///   - An exception is ingredients that [are simple][#isSimple()],
    ///     for which [`testing a stack`][#test] is equivalent to testing if the item is in the returned list.
    ///
    /// Note: no caching needs to be done by the implementation, this is already handled by the ingredient itself.
    Stream<Holder<Item>> items();

    /// Returns whether this ingredient always requires [direct stack testing][#test].
    ///
    /// @return `true` if this ingredient ignores NBT data when matching stacks, `false` otherwise
    /// @see Ingredient#isSimple()
    boolean isSimple();

    /// {@return the type of this ingredient}
    ///
    /// The type must be registered to [NeoForgeRegistries#INGREDIENT\_TYPES].
    IngredientType<?> getType();

    /// Returns the display for this ingredient.
    ///
    /// The display is synced to the client, and is also used to retrieve the [ItemStack]s that are shown to the client.
    ///
    /// @implNote The default implementation just constructs a list of stacks from [#items()].
    ///           This is generally suitable for [`simple`][#isSimple()] ingredients.
    ///           Non-simple ingredients can either override this method to provide a more customized display,
    ///           or let data pack writers use [CustomDisplayIngredient] to override the display of an ingredient.
    default SlotDisplay display() {
        return new SlotDisplay.Composite(items()
                .map(Ingredient::displayForSingleItem)
                .toList());
    }

    /// {@return a new {@link Ingredient} behaving as defined by this custom ingredient}
    @ApiStatus.NonExtendable
    default Ingredient toVanilla() {
        return new Ingredient(this);
    }
}
