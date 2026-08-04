package com.wavez.wzandroidbase.feature.showcase.ui

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import androidx.activity.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.wavez.base.common.Navigator
import com.wavez.base.ui.BaseActivity
import com.wavez.base.ui.LocaleDelegate
import com.wavez.wzandroidbase.databinding.ActivityShowcaseViewBinding
import com.wavez.wzandroidbase.di.LocaleProviderEntryPoint
import com.wavez.wzandroidbase.feature.showcase.NavigateShowcaseEvent
import com.wavez.wzandroidbase.feature.showcase.ShowcaseViewModel
import dagger.hilt.android.AndroidEntryPoint
import dagger.hilt.android.EntryPointAccessors
import javax.inject.Inject
import kotlinx.coroutines.launch

@AndroidEntryPoint
class ViewShowcaseActivity : BaseActivity<ActivityShowcaseViewBinding>() {
    @Inject lateinit var navigator: Navigator

    private val viewModel: ShowcaseViewModel by viewModels()

    override fun attachBaseContext(newBase: Context) {
        val localeProvider = EntryPointAccessors.fromApplication(
            newBase.applicationContext,
            LocaleProviderEntryPoint::class.java,
        ).localeProvider()
        super.attachBaseContext(LocaleDelegate(localeProvider).attachBaseContext(newBase))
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
            if (event is NavigateShowcaseEvent) navigator.navigate(event.target)
        }
    }

    override fun initListener() {
        binding.openCompose.setOnClickListener { viewModel.openCompose() }
    }
}
