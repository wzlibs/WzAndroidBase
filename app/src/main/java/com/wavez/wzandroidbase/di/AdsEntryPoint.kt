package com.wavez.wzandroidbase.di

import com.wavez.base.ads.AdGateway
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@EntryPoint
@InstallIn(SingletonComponent::class)
interface AdsEntryPoint {
    fun adGateway(): AdGateway
}
