/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.fluids.capability;

import java.util.Objects;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.IFluidTank;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.ResourceHandlerUtil;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.fluid.FluidUtil;

/// Implement this interface as a capability which should handle fluids, generally storing them in
/// one or more internal [IFluidTank] objects.
///
/// A reference implementation is provided [TileFluidHandler].
///
/// @deprecated Use [ResourceHandler] with a [FluidResource] instead. Code that is written against [IFluidHandler] but receives
///             a `ResourceHandler<FluidResource>` can temporarily use [IFluidHandler#of] to ease migration.
@Deprecated(since = "1.21.9", forRemoval = true)
public interface IFluidHandler {
    /// Creates a wrapper around a [ResourceHandler], to present it as a legacy [IFluidHandler].
    ///
    /// This class is intended to make migration easier for code that expects an [IFluidHandler].
    ///
    /// @apiNote The [#fill] and [#drain] implementations will open new root transactions,
    ///          so this wrapper cannot be used from a transactional context (such as [ResourceHandler#insert]).
    static IFluidHandler of(ResourceHandler<FluidResource> handler) {
        Objects.requireNonNull(handler);

        return new FluidResourceHandlerAdapter(handler);
    }

    enum FluidAction {
        EXECUTE, SIMULATE;

        public boolean execute() {
            return this == EXECUTE;
        }

        public boolean simulate() {
            return this == SIMULATE;
        }
    }

    /// Returns the number of fluid storage units ("tanks") available
    ///
    /// @return The number of tanks available
    /// @deprecated Use [ResourceHandler#size()] instead.
    @Deprecated(since = "1.21.9", forRemoval = true)
    int getTanks();

    /// Returns the FluidStack in a given tank.
    ///
    /// **IMPORTANT:** This FluidStack _MUST NOT_ be modified. This method is not for
    /// altering internal contents. Any implementers who are able to detect modification via this method
    /// should throw an exception. It is ENTIRELY reasonable and likely that the stack returned here will be a copy.
    ///
    /// **_SERIOUSLY: DO NOT MODIFY THE RETURNED FLUIDSTACK_**
    ///
    /// @param tank Tank to query.
    /// @return FluidStack in a given tank. FluidStack.EMPTY if the tank is empty.
    /// @deprecated Use [ResourceHandler#getAmountAsInt] and [ResourceHandler#getResource] instead.
    ///             Alternatively use the [FluidUtil#getStack] helper.
    @Deprecated(since = "1.21.9", forRemoval = true)
    FluidStack getFluidInTank(int tank);

    /// Retrieves the maximum fluid amount for a given tank.
    ///
    /// @param tank Tank to query.
    /// @return The maximum fluid amount held by the tank.
    /// @deprecated Use [ResourceHandler#getCapacityAsInt] instead,
    ///             passing [FluidResource#EMPTY] as the resource to retrieve a general tank limit.
    @Deprecated(since = "1.21.9", forRemoval = true)
    int getTankCapacity(int tank);

    /// This function is a way to determine which fluids can exist inside a given handler. General purpose tanks will
    /// basically always return TRUE for this.
    ///
    /// @param tank  Tank to query for validity
    /// @param stack Stack to test with for validity
    /// @return TRUE if the tank can hold the FluidStack, not considering current state.
    ///         (Basically, is a given fluid EVER allowed in this tank?) Return FALSE if the answer to that question is 'no.'
    /// @deprecated Use [ResourceHandler#isValid] instead, however note that it doesn't make the same strong guarantees
    ///             regarding how long a resource is valid. In other words: the result of `isValid` might change.
    @Deprecated(since = "1.21.9", forRemoval = true)
    boolean isFluidValid(int tank, FluidStack stack);

    /// Fills fluid into internal tanks, distribution is left entirely to the IFluidHandler.
    ///
    /// @param resource FluidStack representing the Fluid and maximum amount of fluid to be filled.
    /// @param action   If SIMULATE, fill will only be simulated.
    /// @return Amount of resource that was (or would have been, if simulated) filled.
    /// @deprecated Use [ResourceHandler#insert] instead.
    @Deprecated(since = "1.21.9", forRemoval = true)
    int fill(FluidStack resource, FluidAction action);

    /// Drains fluid out of internal tanks, distribution is left entirely to the IFluidHandler.
    ///
    /// @param resource FluidStack representing the Fluid and maximum amount of fluid to be drained.
    /// @param action   If SIMULATE, drain will only be simulated.
    /// @return FluidStack representing the Fluid and amount that was (or would have been, if
    ///         simulated) drained.
    /// @deprecated Use [ResourceHandler#extract] instead.
    @Deprecated(since = "1.21.9", forRemoval = true)
    FluidStack drain(FluidStack resource, FluidAction action);

    /// Drains fluid out of internal tanks, distribution is left entirely to the IFluidHandler.
    ///
    /// This method is not Fluid-sensitive.
    ///
    /// @param maxDrain Maximum amount of fluid to drain.
    /// @param action   If SIMULATE, drain will only be simulated.
    /// @return FluidStack representing the Fluid and amount that was (or would have been, if
    ///         simulated) drained.
    /// @deprecated Use [ResourceHandlerUtil#extractFirst] instead.
    @Deprecated(since = "1.21.9", forRemoval = true)
    FluidStack drain(int maxDrain, FluidAction action);
}
