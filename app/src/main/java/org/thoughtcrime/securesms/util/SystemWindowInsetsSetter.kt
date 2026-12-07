package org.thoughtcrime.securesms.util

import android.os.Build
import android.view.View
import android.view.ViewGroup
import androidx.core.graphics.Insets
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner

object SystemWindowInsetsSetter {
  @JvmField
  val SAFE_AREA_WITH_KEYBOARD: Int = WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime()

  enum class ApplyMode { PADDING, MARGIN }

  @JvmStatic
  @JvmOverloads
  fun attach(
    view: View,
    lifecycleOwner: LifecycleOwner,
    @WindowInsetsCompat.Type.InsetsType insetType: Int = WindowInsetsCompat.Type.systemBars(),
    applyMode: ApplyMode = ApplyMode.PADDING
  ) {
    val base = if (applyMode == ApplyMode.MARGIN) {
      val params = view.layoutParams as? ViewGroup.MarginLayoutParams
      Insets.of(params?.leftMargin ?: 0, params?.topMargin ?: 0, params?.rightMargin ?: 0, params?.bottomMargin ?: 0)
    } else {
      Insets.of(view.paddingLeft, view.paddingTop, view.paddingRight, view.paddingBottom)
    }

    fun applyInsets() {
      val insets = resolveInsets(view, insetType)
      val left = base.left + insets.left
      val top = base.top + insets.top
      val right = base.right + insets.right
      val bottom = base.bottom + insets.bottom
      when (applyMode) {
        ApplyMode.PADDING -> if (view.paddingLeft != left || view.paddingTop != top || view.paddingRight != right || view.paddingBottom != bottom) view.setPadding(left, top, right, bottom)
        ApplyMode.MARGIN -> {
          val params = view.layoutParams as? ViewGroup.MarginLayoutParams
          if (params != null && (params.leftMargin != left || params.topMargin != top || params.rightMargin != right || params.bottomMargin != bottom)) {
            params.setMargins(left, top, right, bottom)
            view.layoutParams = params
          }
        }
      }
    }

    ViewCompat.setOnApplyWindowInsetsListener(view) { target, windowInsets ->
      val result = ViewCompat.onApplyWindowInsets(target, windowInsets)
      applyInsets()
      result
    }

    val listener = view.doOnEachLayout { view.post { applyInsets() } }
    lifecycleOwner.lifecycle.addObserver(object : DefaultLifecycleObserver {
      override fun onDestroy(owner: LifecycleOwner) {
        view.removeOnLayoutChangeListener(listener)
        ViewCompat.setOnApplyWindowInsetsListener(view, null)
      }
    })
  }

  private fun resolveInsets(view: View, @WindowInsetsCompat.Type.InsetsType insetType: Int): Insets {
    val rootInsets = ViewCompat.getRootWindowInsets(view)
    val insets = rootInsets?.getInsets(insetType)
    val canTrustInsets = Build.VERSION.SDK_INT > 29 || (WindowInsetsCompat.Type.ime() and insetType == 0)
    if (canTrustInsets && insets != null && (!insets.isEmpty() || ViewUtil.isGestureNavigation(view.resources, rootInsets))) return insets

    val top = if (insetType and WindowInsetsCompat.Type.statusBars() != 0) ViewUtil.getStatusBarHeight(view) else 0
    val bottom = if (insetType and WindowInsetsCompat.Type.navigationBars() != 0) ViewUtil.getNavigationBarHeight(view) else 0
    return Insets.of(0, top, 0, bottom)
  }

  private fun Insets.isEmpty(): Boolean = (top + bottom + right + left) == 0
}
