package com.wz.base.di

import com.wz.base.common.Navigator
import com.wz.base.navigation.AppNavigator
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Binds the real [AppNavigator] as the app's [Navigator] for all feature modules.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class AppModule {
    @Binds
    @Singleton
    abstract fun bindNavigator(appNavigator: AppNavigator): Navigator
}
