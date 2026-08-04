package com.wz.base.feature.home.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import com.wz.base.feature.home.R
import com.wz.base.feature.home.databinding.FragmentPlaceholderBinding
import com.wz.base.ui.BaseFragment

class ProfileFragment : BaseFragment<FragmentPlaceholderBinding>() {
    override val titleRes: Int = R.string.home_tab_profile
    override fun onCreateBinding(
        inflater: LayoutInflater,
        container: ViewGroup?
    ): FragmentPlaceholderBinding {
        TODO("Not yet implemented")
    }
}
