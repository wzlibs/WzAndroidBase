package com.wz.base.feature.contentlist

sealed interface ContentListRow {
    data class Item(
        val content: ContentListItem,
    ) : ContentListRow

    data object NativeAd : ContentListRow
}
