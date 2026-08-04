package com.wavez.base.update

/** Version data surfaced by an [UpdateChecker]. */
data class UpdateInfo(
    val latestVersionCode: Int,
    val minVersionCode: Int,
    val releaseNotes: String? = null,
) {
    /** `true` when the installed version is below the minimum the server still supports. */
    fun isMandatory(currentVersionCode: Int): Boolean = currentVersionCode < minVersionCode
}

/**
 * Server-driven update check seam. Default-first: apps without a backend use [NoOpUpdateChecker]
 * (never reports an update); an app with a real check (its own API, Play In-app Updates...) provides
 * its own implementation through the optional Hilt binding in `di/UpdateModule`.
 */
interface UpdateChecker {

    /** Returns `null` when the current version is fine (or no backend is wired). */
    suspend fun checkCurrentVersion(): UpdateInfo?
}

/** Default: no update ever. */
class NoOpUpdateChecker : UpdateChecker {
    override suspend fun checkCurrentVersion(): UpdateInfo? = null
}
