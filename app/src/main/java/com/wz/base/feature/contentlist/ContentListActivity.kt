package com.wz.base.feature.contentlist

import android.view.LayoutInflater
import androidx.activity.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.wz.base.core.ads.AdPlacements
import com.wz.base.core.ads.AdState
import com.wz.base.core.analytics.screen.AnalyticsScreen
import com.wz.base.core.ui.BaseActivity
import com.wz.base.core.ui.LoadingDialog
import com.wz.base.databinding.ActivityContentListBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@AndroidEntryPoint
class ContentListActivity : BaseActivity<ActivityContentListBinding>() {
    private val viewModel: ContentListViewModel by viewModels()
    private val adapter = ContentListAdapter()
    private var loadingDialog: LoadingDialog? = null

    override fun onCreateBinding(inflater: LayoutInflater): ActivityContentListBinding = ActivityContentListBinding.inflate(inflater)

    override fun initListener() {
        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        binding.recyclerView.adapter = adapter
        adapter.onLockedItemClick = ::showRewardedAndUnlock
    }

    override fun initObserver() {
        lifecycleScope.launch {
            viewModel.rows.collect(adapter::submitList)
        }
    }

    override fun release() {
        loadingDialog?.dismiss()
        loadingDialog = null
    }

    private fun showRewardedAndUnlock(itemId: String) {
        if (loadingDialog != null) return
        val dialog = LoadingDialog.show(this)
        loadingDialog = dialog
        adGateway.loadRewarded(AdPlacements.REWARDED)
        lifecycleScope.launch {
            val state =
                adGateway.observeRewardedState(AdPlacements.REWARDED)
                    .first { it is AdState.Loaded || it is AdState.Failed }
            dialog.dismiss()
            loadingDialog = null
            if (state is AdState.Loaded && !isFinishing && !isDestroyed) {
                adGateway.showRewarded(
                    this@ContentListActivity,
                    AdPlacements.REWARDED,
                    onReward = { viewModel.unlock(itemId) },
                    onClose = {},
                )
            }
        }
    }

    companion object : AnalyticsScreen {
        override val analyticsScreenName = "content_list"
    }
}
