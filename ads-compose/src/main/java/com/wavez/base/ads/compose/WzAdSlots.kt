package com.wavez.base.ads.compose

import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.adflow.compose.AdFlowBanner
import com.adflow.compose.AdFlowNative
import com.adflow.core.AdFlowError
import com.adflow.core.nativead.NativeAdRenderer
import com.wavez.base.designsystem.LoadingIndicator

@Composable
fun WzAdBanner(
    placementId: String,
    modifier: Modifier = Modifier,
    loading: @Composable BoxScope.() -> Unit = { LoadingIndicator() },
    failed: @Composable BoxScope.(AdFlowError) -> Unit = {},
) {
    AdFlowBanner(placementId = placementId, modifier = modifier, loading = loading, failed = failed)
}

@Composable
fun WzAdNative(
    placementId: String,
    modifier: Modifier = Modifier,
    renderer: NativeAdRenderer? = null,
    loading: @Composable BoxScope.() -> Unit = { LoadingIndicator() },
    failed: @Composable BoxScope.(AdFlowError) -> Unit = {},
) {
    AdFlowNative(
        placementId = placementId,
        modifier = modifier,
        renderer = renderer,
        loading = loading,
        failed = failed,
    )
}
