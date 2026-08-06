package com.wz.base.core.billing

/**
 * Entitlement state derived from the billing library.
 */
sealed interface EntitlementState {
    /** Not yet known (billing not connected / still querying). */
    data object Unknown : EntitlementState

    /** Known to have no paid entitlement. */
    data object Free : EntitlementState

    /** User holds a paid entitlement (premium). */
    data object Premium : EntitlementState
}
