package com.saad.tvapp.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView
import androidx.leanback.widget.Presenter
import coil.load
import com.saad.tvapp.R
import com.saad.tvapp.data.model.ContentItem

class ContentCardPresenter : Presenter() {

    override fun onCreateViewHolder(parent: ViewGroup): ViewHolder {
        val root = FrameLayout(parent.context).apply {
            layoutParams = ViewGroup.LayoutParams(360, 220)
            isFocusable = true
            isFocusableInTouchMode = true
        }

        val image = ImageView(parent.context).apply {
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
            scaleType = ImageView.ScaleType.CENTER_CROP
        }
        val overlay = LayoutInflater.from(parent.context).inflate(R.layout.item_overlay, root, false)
        root.addView(image)
        root.addView(overlay)

        root.setOnFocusChangeListener { v, hasFocus ->
            v.animate().scaleX(if (hasFocus) 1.08f else 1f).scaleY(if (hasFocus) 1.08f else 1f).setDuration(120).start()
            v.foreground = if (hasFocus) v.context.getDrawable(R.drawable.focus_glow) else null
        }

        return ViewHolder(root).also {
            it.view.setTag(R.id.movie, Triple(image, overlay.findViewById<TextView>(R.id.title), overlay.findViewById<TextView>(R.id.subtitle)))
        }
    }

    @Suppress("UNCHECKED_CAST")
    override fun onBindViewHolder(viewHolder: ViewHolder, item: Any) {
        val content = item as ContentItem
        val refs = viewHolder.view.getTag(R.id.movie) as Triple<ImageView, TextView, TextView>
        refs.first.load(content.thumbnail)
        refs.second.text = if (content.isLive) "🔴 ${content.title}" else content.title
        refs.third.text = listOf(content.duration, content.programTitle ?: content.description).filter { it.isNotBlank() }.joinToString(" • ")
    }

    override fun onUnbindViewHolder(viewHolder: ViewHolder) = Unit
}
