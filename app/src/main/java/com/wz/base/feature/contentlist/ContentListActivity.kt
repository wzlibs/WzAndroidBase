package com.wz.base.feature.contentlist

import android.view.LayoutInflater
import androidx.activity.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.wz.base.core.ads.AdPlacements
import com.wz.base.core.analytics.screen.AnalyticsScreen
import com.wz.base.core.ui.BaseActivity
import com.wz.base.databinding.ActivityContentListBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class ContentListActivity : BaseActivity<ActivityContentListBinding>() {
    private val viewModel: ContentListViewModel by viewModels()
    private val adapter = ContentListAdapter()

    override fun onCreateBinding(inflater: LayoutInflater): ActivityContentListBinding = ActivityContentListBinding.inflate(inflater)

    override fun initListener() {
        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        binding.recyclerView.adapter = adapter
        adapter.onLockedItemClick = { itemId ->
            adGateway.showRewarded(
                this,
                AdPlacements.REWARDED,
                onReward = { viewModel.unlock(itemId) },
                onClose = {},
            )
        }
    }

    override fun initObserver() {
        lifecycleScope.launch {
            viewModel.rows.collect(adapter::submitList)
        }
    }

    companion object : AnalyticsScreen {
        override val analyticsScreenName = "content_list"
    }
}
