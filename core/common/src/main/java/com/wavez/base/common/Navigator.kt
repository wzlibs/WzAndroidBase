package com.wavez.base.common

interface NavTarget

interface Navigator {
    fun navigate(target: NavTarget)
    fun back()
}
