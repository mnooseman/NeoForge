/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.client.model.standalone;

import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelDebugName;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.client.resources.model.ResolvableModel;
import net.neoforged.neoforge.client.event.ModelEvent;

/// An unbaked [standalone model][StandaloneModelKey].
///
/// Similar to [ItemModel.Unbaked] and other [ResolvableModel]s, this model can
/// [depend][ResolvableModel.Resolver#resolveDependencies(Resolver)] on one or more model files, and then
/// combine them into a single baked model.
///
/// The baked object can be retrieved later using [ModelManager#getStandaloneModel(StandaloneModelKey)].
///
/// [SimpleUnbakedStandaloneModel] provides a basic implementation that loads a single model.
///
/// @param <T> The type of the baked model.
/// @see ModelEvent.RegisterStandalone#register(StandaloneModelKey, UnbakedStandaloneModel)
public interface UnbakedStandaloneModel<T> extends ResolvableModel {
    /// Bake this model.
    ///
    /// @param baker The current model baker.
    /// @param name  The debug name of this model currently being baked.
    /// @return The fully-baked model.
    T bake(ModelBaker baker, ModelDebugName name);
}
