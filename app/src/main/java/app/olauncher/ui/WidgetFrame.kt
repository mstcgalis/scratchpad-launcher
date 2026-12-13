package app.olauncher.ui

import android.content.Context
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import android.view.ViewGroup
import android.widget.FrameLayout
import kotlin.math.abs

/**
 * Hosts the home widget. Widgets swallow touches, so a downward drag that starts on one never reached
 * the home swipe-down action; take it over here unless the widget content can still scroll up.
 */
class WidgetFrame @JvmOverloads constructor(context: Context, attrs: AttributeSet? = null) : FrameLayout(context, attrs) {
    var onSwipeDown: (() -> Unit)? = null
    private val slop = ViewConfiguration.get(context).scaledTouchSlop
    private var downX = 0f
    private var downY = 0f
    private var taken = false

    override fun onInterceptTouchEvent(e: MotionEvent): Boolean {
        when (e.actionMasked) {
            MotionEvent.ACTION_DOWN -> { downX = e.x; downY = e.y; taken = false }
            MotionEvent.ACTION_MOVE -> {
                val dy = e.y - downY
                if (!taken && dy > slop * 2 && dy > abs(e.x - downX) && !canScrollUp(this)) taken = true
            }
        }
        return taken
    }

    override fun onTouchEvent(e: MotionEvent): Boolean {
        if (taken && e.actionMasked == MotionEvent.ACTION_UP) onSwipeDown?.invoke()
        return taken
    }

    private fun canScrollUp(v: View): Boolean =
        v.canScrollVertically(-1) || (v is ViewGroup && (0 until v.childCount).any { canScrollUp(v.getChildAt(it)) })
}
