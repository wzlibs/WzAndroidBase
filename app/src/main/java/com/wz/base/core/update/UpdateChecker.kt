package com.wz.base.core.update

/**
 * App update status returned by [UpdateChecker.check].
 */
sealed interface UpdateStatus {
    /** A new version exists and the app must update before continuing. */
    data class Required(
        val latestVersion: String,
        val url: String,
    ) : UpdateStatus

    /** A new version exists; user may update later. */
    data class Available(
        val latestVersion: String,
        val url: String,
    ) : UpdateStatus

    /** App is up to date. */
    data object UpToDate : UpdateStatus
}

/**
 * Update checker seam. The app provides a real implementation (Play Store / Remote Config
 * pinned version); when absent, [NoOpUpdateChecker] always reports [UpdateStatus.UpToDate].
 */
interface UpdateChecker {
    suspend fun check(): UpdateStatus
}

/**
 * No-op default: always up to date. Used when no real checker is bound.
 */
class NoOpUpdateChecker : UpdateChecker {
    override suspend fun check(): UpdateStatus = UpdateStatus.UpToDate
}
