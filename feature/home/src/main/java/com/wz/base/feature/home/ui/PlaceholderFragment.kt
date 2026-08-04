package com.wz.base.feature.home.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import com.wz.base.feature.home.databinding.FragmentPlaceholderBinding
import com.wz.base.ui.BaseFragment

/**
 * Placeholder tab content. [titleRes] is set per tab in subclasses.
 */
abstract class PlaceholderFragment : BaseFragment<FragmentPlaceholderBinding>() {
    protected abstract val titleRes: Int

    override fun onCreateBinding(
        inflater: LayoutInflater,
        container: ViewGroup?,
    ): FragmentPlaceholderBinding = FragmentPlaceholderBinding.inflate(inflater, container, false)

    override fun onFragmentViewCreated(savedInstanceState: Bundle?) {
        binding.tvPlaceholder.setText(titleRes)
    }
}
