package com.wavez.base.testing

import com.wavez.base.common.NavTarget
import com.wavez.base.common.Navigator

class FakeNavigator : Navigator {

    private val _navigatedTargets = mutableListOf<NavTarget>()
    val navigatedTargets: List<NavTarget> get() = _navigatedTargets

    var backCallCount: Int = 0
        private set

    override fun navigate(target: NavTarget) {
        _navigatedTargets += target
    }

    override fun back() {
        backCallCount += 1
    }
}
