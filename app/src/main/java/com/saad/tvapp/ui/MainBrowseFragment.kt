package com.saad.tvapp.ui

import android.app.SearchManager
import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Bundle
import android.speech.RecognizerIntent
import android.widget.Toast
import androidx.fragment.app.viewModels
import androidx.leanback.app.BrowseSupportFragment
import androidx.leanback.widget.ArrayObjectAdapter
import androidx.leanback.widget.HeaderItem
import androidx.leanback.widget.ListRow
import androidx.leanback.widget.ListRowPresenter
import com.saad.tvapp.R
import com.saad.tvapp.data.ContentRepository
import com.saad.tvapp.data.local.AppDatabase
import com.saad.tvapp.data.model.ContentItem
import com.saad.tvapp.viewmodel.HomeViewModel
import com.saad.tvapp.viewmodel.HomeViewModelFactory

class MainBrowseFragment : BrowseSupportFragment() {
    private val vm: HomeViewModel by viewModels {
        HomeViewModelFactory(ContentRepository(AppDatabase.get(requireContext()).favoritesDao()))
    }

    private val rowsAdapter by lazy { ArrayObjectAdapter(ListRowPresenter()) }
    private val githubFeedUrl = "https://raw.githubusercontent.com/open-metadata/playground/main/islamic_content.json"
    private val youtubeKey: String? = null // Set from BuildConfig/remote config

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        title = getString(R.string.browse_title)
        brandColor = requireContext().getColor(R.color.fastlane_background)
        searchAffordanceColor = requireContext().getColor(R.color.search_opaque)
        adapter = rowsAdapter

        setOnSearchClickedListener {
            try {
                startActivityForResult(Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH), 100)
            } catch (_: ActivityNotFoundException) {
                Toast.makeText(requireContext(), "Voice search unavailable", Toast.LENGTH_SHORT).show()
            }
        }

        onItemViewClickedListener = ItemClickListener(vm)

        vm.items.observe(viewLifecycleOwner) { renderRows(it) }
        vm.load(githubFeedUrl, youtubeKey)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        val spoken = data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull().orEmpty()
        if (spoken.isNotBlank()) renderRows(vm.filter(spoken))
    }

    private fun renderRows(items: List<ContentItem>) {
        val categories = listOf("Islamic Movies", "Nasheed", "Live Islamic Channels", "Trending", "Recently Added")
        rowsAdapter.clear()
        categories.forEachIndexed { index, category ->
            val rowItems = when (category) {
                "Trending" -> items.shuffled().take(12)
                "Recently Added" -> items.takeLast(12)
                else -> items.filter { it.category.equals(category, true) || (category == "Live Islamic Channels" && it.isLive) }
            }
            if (rowItems.isNotEmpty()) {
                val rowAdapter = ArrayObjectAdapter(ContentCardPresenter())
                rowItems.forEach { rowAdapter.add(it) }
                rowsAdapter.add(ListRow(HeaderItem(index.toLong(), category), rowAdapter))
            }
        }
    }
}
