/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.client.extensions;

import net.minecraft.Optionull;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelDebugName;
import net.minecraft.client.resources.model.ResolvableModel;
import net.minecraft.client.resources.model.ResolvedModel;
import net.minecraft.client.resources.model.UnbakedModel;
import org.jspecify.annotations.Nullable;

public interface ModelBakerExtension {
    /// Create a [ResolvedModel] from an inline [UnbakedModel] wrapped by another [UnbakedModel].
    ///
    /// If the outer model wraps multiple inline models or does not forward the inline model's
    /// [parent][UnbakedModel#parent()] for other reasons, then the inline model's parent
    /// must be marked as a dependency in [ResolvableModel#resolveDependencies(ResolvableModel.Resolver)].
    /// Additionally, if the inline model may itself be a custom model with non-standard dependencies, then
    /// [ResolvableModel#resolveDependencies(ResolvableModel.Resolver)] must be called on it as well.
    ///
    /// @param inlineModel The inline model to be resolved
    /// @param debugName   The [ModelDebugName] to use for identifying the model in error logging
    /// @return a [ResolvedModel] to use for baking the inline model
    default ResolvedModel resolveInlineModel(UnbakedModel inlineModel, ModelDebugName debugName) {
        ResolvedModel resolvedParent = Optionull.map(inlineModel.parent(), self()::getModel);
        return new ResolvedModel() {
            @Override
            public UnbakedModel wrapped() {
                return inlineModel;
            }

            @Nullable
            @Override
            public ResolvedModel parent() {
                return resolvedParent;
            }

            @Override
            public String debugName() {
                return debugName.debugName();
            }
        };
    }

    private ModelBaker self() {
        return (ModelBaker) this;
    }
}
