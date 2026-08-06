package com.wz.base.feature.premium

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import com.src.billing_library.model.product.BillingProductType
import com.wz.base.R
import com.wz.base.core.billing.StoreProduct
import com.wz.base.core.ui.BaseAdapter
import com.wz.base.databinding.ItemPremiumProductBinding

/**
 * Renders the purchase screen product list. Prices/names come from the billing query result;
 * type badge comes from the configured [BillingProductType]. Owned items show a disabled
 * "Owned" button.
 */
class PremiumAdapter(
    private val onBuyClick: (StoreProduct) -> Unit,
) : BaseAdapter<StoreProduct, ItemPremiumProductBinding>(diffCallback) {
    override fun createBinding(
        inflater: LayoutInflater,
        parent: ViewGroup,
    ): ItemPremiumProductBinding = ItemPremiumProductBinding.inflate(inflater, parent, false)

    override fun bind(
        viewBinding: ItemPremiumProductBinding,
        item: StoreProduct,
        position: Int,
    ) {
        val context = viewBinding.root.context
        viewBinding.tvName.text = item.detail?.name ?: item.product.productId
        viewBinding.tvType.setText(typeLabel(item.product.type))
        viewBinding.tvDescription.text = item.detail?.description.orEmpty()
        viewBinding.tvPrice.text =
            item.detail
                ?.getFormattedPrice()
                ?.takeIf { it.isNotBlank() }
                ?: context.getString(R.string.premium_price_unavailable)

        val buyable = !item.owned && item.detail != null
        viewBinding.btnBuy.isEnabled = buyable
        viewBinding.btnBuy.text = context.getString(if (item.owned) R.string.premium_owned else R.string.premium_buy)
        viewBinding.btnBuy.setOnClickListener { onBuyClick(item) }
    }

    private fun typeLabel(type: BillingProductType): Int =
        when (type) {
            BillingProductType.SUBS -> R.string.premium_type_subscription
            BillingProductType.NON_CONSUMABLE -> R.string.premium_type_one_time
            BillingProductType.CONSUMABLE -> R.string.premium_type_consumable
        }

    companion object {
        private val diffCallback =
            object : DiffUtil.ItemCallback<StoreProduct>() {
                override fun areItemsTheSame(
                    oldItem: StoreProduct,
                    newItem: StoreProduct,
                ): Boolean = oldItem.product.productId == newItem.product.productId

                override fun areContentsTheSame(
                    oldItem: StoreProduct,
                    newItem: StoreProduct,
                ): Boolean = oldItem == newItem
            }
    }
}
