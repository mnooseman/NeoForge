/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

/// Extension interfaces for [`client`][net.neoforged.api.distmarker.Dist#CLIENT]-only classes.
///
/// Extension interfaces allow the convenient addition of methods to the target class, as the target class is patched
/// to implement the interface. Because of this, these interfaces must only be implemented by the target classes, and must
/// not be implemented manually by mods.
///
/// These interfaces hold at least one method: the `self()` method which casts the object into the type of the
/// targeted class, to allow methods in the extension interface to reference methods from the target class. Additional
/// methods are usually `default` with an implementation in the interface itself, but methods may be implemented
/// in the target class instead if it requires access to (patched-in or original) fields in the instance.
@NullMarked
package net.neoforged.neoforge.client.extensions;

import org.jspecify.annotations.NullMarked;
