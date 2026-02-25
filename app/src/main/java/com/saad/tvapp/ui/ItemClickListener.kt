package com.saad.tvapp.ui

import android.content.Intent
import androidx.core.net.toUri
import androidx.leanback.widget.OnItemViewClickedListener
import androidx.leanback.widget.Presenter
import androidx.leanback.widget.Row
import com.saad.tvapp.data.model.ContentItem
import com.saad.tvapp.viewmodel.HomeViewModel

class ItemClickListener(private val vm: HomeViewModel) : OnItemViewClickedListener {
    override fun onItemClicked(
        itemViewHolder: Presenter.ViewHolder?,
        item: Any,
        rowViewHolder: androidx.leanback.widget.RowPresenter.ViewHolder?,
        row: Row?
    ) {
        val content = item as? ContentItem ?: return
        vm.toggleFavorite(content)
        val context = itemViewHolder?.view?.context ?: return
        if (content.videoUrl.contains("youtube.com") || content.videoUrl.contains("youtu.be")) {
            context.startActivity(Intent(Intent.ACTION_VIEW, content.videoUrl.toUri()))
            return
        }
        context.startActivity(Intent(context, PlaybackActivity::class.java).putExtra(PlaybackActivity.EXTRA_URL, content.videoUrl))
    }
}
