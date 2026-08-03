package com.wavez.wzandroidbase.feature.showcase.ui

import android.os.Bundle
import android.view.LayoutInflater
import androidx.activity.viewModels
import dagger.hilt.android.EntryPointAccessors
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.wavez.wzandroidbase.databinding.ActivityShowcaseViewBinding
import com.wavez.wzandroidbase.feature.showcase.DefaultShowcaseRepository
import com.wavez.wzandroidbase.feature.showcase.NavigateShowcaseEvent
import com.wavez.wzandroidbase.feature.showcase.ShowcaseTarget
import com.wavez.wzandroidbase.feature.showcase.ShowcaseViewModel
import com.wavez.wzandroidbase.feature.showcase.ShowcaseViewModelFactory
import com.wavez.wzandroidbase.feature.showcase.IntentShowcaseNavigator
import com.wavez.wzandroidbase.di.AdsEntryPoint
import com.wavez.base.ads.AdGatedNavigator
import com.wavez.base.ui.BaseActivity
import kotlinx.coroutines.launch

class ViewShowcaseActivity : BaseActivity<ActivityShowcaseViewBinding>() {
    private val viewModel: ShowcaseViewModel by viewModels {
        ShowcaseViewModelFactory(DefaultShowcaseRepository())
    }

    override fun inflateBinding(inflater: LayoutInflater) = ActivityShowcaseViewBinding.inflate(inflater)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.state.collect { state ->
                    binding.title.text = state.title
                    binding.description.text = state.description
                }
            }
        }
        collectEvents(viewModel.events) { event ->
            if (event is NavigateShowcaseEvent && event.target == ShowcaseTarget.Compose) {
                val adGateway = EntryPointAccessors.fromApplication(applicationContext, AdsEntryPoint::class.java)
                    .adGateway()
                AdGatedNavigator(
                    delegate = IntentShowcaseNavigator(this),
                    activity = this,
                    adGateway = adGateway,
                    placementId = "showcase_navigation_interstitial",
                ).navigate(event.target)
            }
        }
    }

    override fun initListener() {
        binding.openCompose.setOnClickListener { viewModel.openCompose() }
    }
}
