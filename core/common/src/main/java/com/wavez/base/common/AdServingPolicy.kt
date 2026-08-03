package com.wavez.base.common

/** Decides whether a placement may request or present an ad. */
interface AdServingPolicy {
    fun canLoad(placementId: String): Boolean
    fun canShow(placementId: String): Boolean
}

class AllowAllAdServingPolicy : AdServingPolicy {
    override fun canLoad(placementId: String): Boolean = true
    override fun canShow(placementId: String): Boolean = true
}
