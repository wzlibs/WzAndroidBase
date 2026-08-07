package com.wz.base.feature.premium

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import androidx.activity.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.core.view.isVisible
import com.wz.base.R
import com.wz.base.core.analytics.screen.AnalyticsScreen
import com.wz.base.core.billing.StoreProduct
import com.wz.base.core.ui.BaseActivity
import com.wz.base.core.ui.SnackbarHelper
import com.wz.base.databinding.ActivityPremiumBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

/**
 * Purchase screen: lists the configured products (subscription, one-time, consumable) with live
 * prices from billing, a Buy button per product, and a restore-purchases action. To customize the
 * catalog, edit [PremiumProducts] — no code changes needed here.
 */
@AndroidEntryPoint
class PremiumActivity : BaseActivity<ActivityPremiumBinding>() {
    private val viewModel: PremiumViewModel by viewModels()

    private val adapter = PremiumAdapter(::onBuy)

    override fun onCreateBinding(inflater: LayoutInflater): ActivityPremiumBinding = ActivityPremiumBinding.inflate(inflater)

    override fun initConfig(savedInstanceState: Bundle?) {
        binding.rvProducts.layoutManager = LinearLayoutManager(this)
        binding.rvProducts.adapter = adapter
        binding.viewEmpty.tvEmptyMessage.setText(R.string.premium_no_products)
    }

    override fun initListener() {
        binding.btnRestore.setOnClickListener { viewModel.restore() }
    }

    override fun initObserver() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.products.collect { products ->
                    adapter.submitList(products)
                    binding.viewEmpty.root.isVisible = products.isEmpty()
                    binding.rvProducts.isVisible = products.isNotEmpty()
                }
            }
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.isPremium.collect { premium ->
                    binding.tvSubtitle.setText(
                        if (premium) {
                            R.string.premium_subtitle_premium
                        } else {
                            R.string.premium_subtitle_free
                        },
                    )
                }
            }
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.message.collect { showMessage(it) }
            }
        }
    }

    private fun onBuy(product: StoreProduct) {
        viewModel.buy(this, product.product.productId)
    }

    private fun showMessage(message: PremiumMessage) {
        val res =
            when (message) {
                PremiumMessage.PurchaseSucceeded -> R.string.premium_purchase_success
                PremiumMessage.PurchaseCanceled -> R.string.premium_purchase_canceled
                PremiumMessage.PurchaseError -> R.string.premium_purchase_error
                PremiumMessage.RestoreSucceeded -> R.string.premium_restore_success
                PremiumMessage.RestoreEmpty -> R.string.premium_restore_empty
            }
        SnackbarHelper.show(this, getString(res))
    }

    companion object : AnalyticsScreen {
        override val analyticsScreenName = "premium"
    }
}
