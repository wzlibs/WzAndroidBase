package com.wz.base.feature.onboarding

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.wz.base.R
import com.wz.base.databinding.ItemOnboardingPageBinding

/**
 * Simple pager adapter rendering 3 static onboarding pages.
 */
class OnboardingPagerAdapter(
    private val context: android.content.Context,
) : RecyclerView.Adapter<OnboardingPagerAdapter.PageViewHolder>() {
    private val pages =
        listOf(
            Page(R.string.onboarding_title_1, R.string.onboarding_desc_1),
            Page(R.string.onboarding_title_2, R.string.onboarding_desc_2),
            Page(R.string.onboarding_title_3, R.string.onboarding_desc_3),
        )

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int,
    ): PageViewHolder {
        val binding =
            ItemOnboardingPageBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false,
            )
        return PageViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: PageViewHolder,
        position: Int,
    ) {
        val page = pages[position]
        holder.binding.tvTitle.setText(page.titleRes)
        holder.binding.tvDescription.setText(page.descRes)
    }

    override fun getItemCount(): Int = pages.size

    class PageViewHolder(
        val binding: ItemOnboardingPageBinding,
    ) : RecyclerView.ViewHolder(binding.root)

    private data class Page(
        val titleRes: Int,
        val descRes: Int,
    )
}
