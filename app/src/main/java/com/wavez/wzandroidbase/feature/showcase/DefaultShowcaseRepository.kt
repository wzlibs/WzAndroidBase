package com.wavez.wzandroidbase.feature.showcase

import javax.inject.Inject

class DefaultShowcaseRepository @Inject constructor() : ShowcaseRepository {
    override fun load() = ShowcaseUiState(
        title = "WzAndroidBase",
        description = "A shared state rendered by independent View and Compose activities.",
    )
}
