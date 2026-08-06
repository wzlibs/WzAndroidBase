package com.wz.base.core.common

import javax.inject.Qualifier

/**
 * Qualifier for the app-scoped [kotlinx.coroutines.CoroutineScope] bound to application lifetime.
 */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class ApplicationScope
