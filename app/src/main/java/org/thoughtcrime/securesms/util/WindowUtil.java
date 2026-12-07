package org.thoughtcrime.securesms.util;

import android.app.Activity;
import android.content.Context;
import android.graphics.Rect;
import android.os.Build;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;

import androidx.annotation.ColorInt;
import androidx.annotation.NonNull;
import androidx.core.view.WindowInsetsControllerCompat;

import org.signal.core.ui.util.ThemeUtil;

public final class WindowUtil {

  private WindowUtil() {
  }

  public static void initializeScreenshotSecurity(@NonNull Context context, @NonNull Window window) {
    org.signal.core.ui.WindowExtensionsKt.initializeScreenshotSecurity(window);
  }

  public static void setLightNavigationBarFromTheme(@NonNull Activity activity) {
    if (Build.VERSION.SDK_INT < 27) return;

    final boolean isLightNavigationBar = ThemeUtil.getThemedBoolean(activity, android.R.attr.windowLightNavigationBar);

    if (isLightNavigationBar) setLightNavigationBar(activity.getWindow());
    else                      clearLightNavigationBar(activity.getWindow());
  }

  public static void clearLightNavigationBar(@NonNull Window window) {
    if (Build.VERSION.SDK_INT < 27) return;

    controller(window).setAppearanceLightNavigationBars(false);
  }

  public static void clearTranslucentNavigationBar(@NonNull Window window) {
    window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_NAVIGATION);
  }

  public static void setLightNavigationBar(@NonNull Window window) {
    if (Build.VERSION.SDK_INT < 27) return;

    controller(window).setAppearanceLightNavigationBars(true);
  }

  public static void setNavigationBarColor(@NonNull Activity activity, @ColorInt int color) {
    setNavigationBarColor(activity, activity.getWindow(), color);
  }

  public static void setNavigationBarColor(@NonNull Context context, @NonNull Window window, @ColorInt int color) {
    if (Build.VERSION.SDK_INT < 27) {
      window.setNavigationBarColor(ThemeUtil.getThemedColor(context, android.R.attr.navigationBarColor));
    } else {
      window.setNavigationBarColor(color);
    }
  }

  public static void setLightStatusBarFromTheme(@NonNull Activity activity) {
    final boolean isLightStatusBar = ThemeUtil.getThemedBoolean(activity, android.R.attr.windowLightStatusBar);

    if (isLightStatusBar) setLightStatusBar(activity.getWindow());
    else                  clearLightStatusBar(activity.getWindow());
  }

  public static void clearLightStatusBar(@NonNull Window window) {
    controller(window).setAppearanceLightStatusBars(false);
  }

  public static void setLightStatusBar(@NonNull Window window) {
    controller(window).setAppearanceLightStatusBars(true);
  }

  public static void clearTranslucentStatusBar(@NonNull Window window) {
    window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
  }

  public static void setStatusBarColor(@NonNull Window window, @ColorInt int color) {
    window.setStatusBarColor(color);
  }

  public static int getStatusBarColor(@NonNull Window window) {
    return window.getStatusBarColor();
  }

  /**
   * A sort of roundabout way of determining if the status bar is present by seeing if there's a
   * vertical window offset.
   */
  public static boolean isStatusBarPresent(@NonNull Window window) {
    Rect rectangle = new Rect();
    window.getDecorView().getWindowVisibleDisplayFrame(rectangle);
    return rectangle.top > 0;
  }

  private static @NonNull WindowInsetsControllerCompat controller(@NonNull Window window) {
    return new WindowInsetsControllerCompat(window, window.getDecorView());
  }
}
