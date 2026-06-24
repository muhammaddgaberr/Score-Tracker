package com.example.scoretracker.ui.widget

import com.example.scoretracker.R
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.LinearSnapHelper
import androidx.recyclerview.widget.RecyclerView
import coil.Coil
import coil.load
import coil.transform.CircleCropTransformation

/**
 * WheelPickerView
 *
 * A vertically scrollable wheel picker with:
 * - Snap-to-center behavior
 * - Fade gradient overlay on top and bottom
 * - Teal selector lines in the center
 * - Supports two modes: PLAYER (photo + name) and SCORE (numbers 0-9)
 */
class WheelPickerView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : RecyclerView(context, attrs, defStyleAttr) {

    enum class Mode { PLAYER, SCORE }

    // ── Public state ──────────────────────────────────────────────────────────
    var mode: Mode = Mode.SCORE
        set(value) { field = value; applyMode() }

    var onItemSelected: ((index: Int) -> Unit)? = null

    // ── Internal ──────────────────────────────────────────────────────────────
    private val snapHelper = LinearSnapHelper()
    private val itemHeightPx: Int get() = (ITEM_HEIGHT_DP * resources.displayMetrics.density).toInt()

    // Paint for selector lines
    private val selectorPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#46F0D2")
        strokeWidth = 2f * resources.displayMetrics.density
        style = Paint.Style.STROKE
    }

    // Paint for fade gradient (drawn via a shader in dispatchDraw)
    private val fadePaint = Paint()

    private val wheelAdapter = WheelAdapter()

    companion object {
        const val ITEM_HEIGHT_DP = 46
        const val VISIBLE_ITEMS = 3 // items visible at a time (centre + 1 above + 1 below)
    }

    init {
        layoutManager = LinearLayoutManager(context, VERTICAL, false)
        adapter = wheelAdapter
        snapHelper.attachToRecyclerView(this)
        clipToPadding = false
        overScrollMode = OVER_SCROLL_NEVER

        // Fire callback whenever scroll settles on an item
        addOnScrollListener(object : OnScrollListener() {
            override fun onScrollStateChanged(recyclerView: RecyclerView, newState: Int) {
                if (newState == SCROLL_STATE_IDLE) {
                    val snap = snapHelper.findSnapView(layoutManager) ?: return
                    val pos = layoutManager!!.getPosition(snap)
                    // Adjust for padding items
                    val dataPos = (pos - 1).coerceAtLeast(0)
                    onItemSelected?.invoke(dataPos)
                    wheelAdapter.setSelected(pos)
                }
            }
        })
    }

    // ── Public API ────────────────────────────────────────────────────────────

    /** Feed player items; switches mode to PLAYER automatically. */
    fun setPlayers(players: List<WheelItem.Player>) {
        mode = Mode.PLAYER
        wheelAdapter.setItems(players)
        scrollToPosition(1) // default: first real item
    }

    /** Feed score range (e.g. 0..9); switches mode to SCORE automatically. */
    fun setScores(range: IntRange = 0..9) {
        mode = Mode.SCORE
        val items = range.map { WheelItem.Score(it) }
        wheelAdapter.setItems(items)
        scrollToPosition(1)
    }

    /** Jump to a specific data index (0-based, ignoring padding). */
    fun selectIndex(index: Int) {
        val adapterPos = index + 1 // +1 for top padding
        scrollToPosition(adapterPos)
        wheelAdapter.setSelected(adapterPos)
    }

    /** Returns current selected data index. */
    fun selectedIndex(): Int {
        val snap = snapHelper.findSnapView(layoutManager) ?: return 0
        return (layoutManager!!.getPosition(snap) - 1).coerceAtLeast(0)
    }

    // ── Drawing ───────────────────────────────────────────────────────────────

    override fun dispatchDraw(canvas: Canvas) {
        super.dispatchDraw(canvas)

        val centerY = height / 2f
        val itemH = itemHeightPx.toFloat()
        val top = centerY - itemH / 2f
        val bottom = centerY + itemH / 2f

        // Selector lines
        canvas.drawLine(0f, top, width.toFloat(), top, selectorPaint)
        canvas.drawLine(0f, bottom, width.toFloat(), bottom, selectorPaint)

        // Top fade
        drawFade(canvas, fromAlpha = 230, fromY = 0f, toY = top)
        // Bottom fade
        drawFade(canvas, fromAlpha = 0, fromY = bottom, toY = height.toFloat(), bottomToTop = true)
    }

    private fun drawFade(
        canvas: Canvas,
        fromAlpha: Int,
        fromY: Float,
        toY: Float,
        bottomToTop: Boolean = false
    ) {
        val bg = Color.parseColor("#1C1C30")
        val shader = LinearGradient(
            0f, fromY, 0f, toY,
            if (bottomToTop) intArrayOf(Color.TRANSPARENT, bg)
            else intArrayOf(bg, Color.TRANSPARENT),
            null,
            Shader.TileMode.CLAMP
        )
        fadePaint.shader = shader
        canvas.drawRect(0f, fromY, width.toFloat(), toY, fadePaint)
    }

    // ── Sizing ────────────────────────────────────────────────────────────────

    override fun onMeasure(widthSpec: Int, heightSpec: Int) {
        // If height is wrap_content, force it to VISIBLE_ITEMS * itemHeight
        val resolvedHeight = if (MeasureSpec.getMode(heightSpec) == MeasureSpec.AT_MOST ||
            MeasureSpec.getMode(heightSpec) == MeasureSpec.UNSPECIFIED
        ) {
            MeasureSpec.makeMeasureSpec(itemHeightPx * VISIBLE_ITEMS, MeasureSpec.EXACTLY)
        } else heightSpec
        setPadding(0, itemHeightPx, 0, itemHeightPx) // top+bottom padding = 1 item each
        super.onMeasure(widthSpec, resolvedHeight)
    }

    private fun applyMode() { /* Mode is read by adapter cells */ }

    // ── Data ──────────────────────────────────────────────────────────────────

    sealed class WheelItem {
        data class Player(val id: Long, val name: String, val photoUri: String?, val initials: String, val bgColor: Int, val textColor: Int) : WheelItem()
        data class Score(val value: Int) : WheelItem()
        object Padding : WheelItem()
    }

    // ── Adapter ───────────────────────────────────────────────────────────────

    inner class WheelAdapter : Adapter<ViewHolder>() {

        private val items = mutableListOf<WheelItem>()
        private var selectedPos = 1 // default: first real item

        fun setItems(data: List<WheelItem>) {
            items.clear()
            items.add(WheelItem.Padding)  // top spacer
            items.addAll(data)
            items.add(WheelItem.Padding)  // bottom spacer
            selectedPos = 1
            notifyDataSetChanged()
        }

        fun setSelected(pos: Int) {
            val old = selectedPos
            selectedPos = pos
            notifyItemChanged(old)
            notifyItemChanged(pos)
        }

        override fun getItemViewType(position: Int) = when (items[position]) {
            is WheelItem.Player  -> 0
            is WheelItem.Score   -> 1
            is WheelItem.Padding -> 2
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val inflater = LayoutInflater.from(parent.context)
            return when (viewType) {
                0    -> PlayerVH(inflater.inflate(R.layout.item_wheel_player, parent, false))
                1    -> ScoreVH(inflater.inflate(R.layout.item_wheel_score, parent, false))
                else -> PaddingVH(View(parent.context).apply {
                    layoutParams = LayoutParams(MATCH_PARENT, itemHeightPx)
                })
            }
        }

        override fun getItemCount() = items.size

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val isSelected = position == selectedPos
            when (val item = items[position]) {
                is WheelItem.Player  -> (holder as PlayerVH).bind(item, isSelected)
                is WheelItem.Score   -> (holder as ScoreVH).bind(item, isSelected)
                else -> { /* padding – nothing to bind */ }
            }
        }

        inner class PlayerVH(view: View) : ViewHolder(view) {
            private val img: ImageView = view.findViewById(R.id.img_wheel_avatar)
            private val name: TextView = view.findViewById(R.id.tv_wheel_name)

            fun bind(item: WheelItem.Player, selected: Boolean) {
                name.text = item.name
                name.alpha = if (selected) 1f else 0.3f
                img.alpha  = if (selected) 1f else 0.3f
                // Set circular avatar background
                img.setBackgroundColor(item.bgColor)
                name.setTextColor(if (selected) Color.WHITE else Color.parseColor("#6B7A99"))
                // Load photo if available – Glide/Coil call goes here
                if (item.photoUri != null) {
                    img.load(item.photoUri)
                } else {
                    // Show initials placeholder (handled by drawable set in adapter)
                    img.setImageDrawable(null)
                }
            }
        }

        inner class ScoreVH(view: View) : ViewHolder(view) {
            private val tv: TextView = view.findViewById(R.id.tv_wheel_score)

            fun bind(item: WheelItem.Score, selected: Boolean) {
                tv.text = item.value.toString()
                tv.alpha = if (selected) 1f else 0.3f
                tv.setTextColor(if (selected) Color.parseColor("#46F0D2") else Color.WHITE)
                tv.textSize = if (selected) 30f else 26f
            }
        }

        inner class PaddingVH(view: View) : ViewHolder(view)
    }
}