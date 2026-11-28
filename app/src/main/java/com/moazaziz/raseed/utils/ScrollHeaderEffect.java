package com.moazaziz.raseed.utils;

import android.view.View;

import androidx.core.widget.NestedScrollView;

public class ScrollHeaderEffect {

    /** يخلّي المحتوى يتلاشى ويتحرك مع السكرول */
    public static void attach(NestedScrollView scrollView,
                              View headerContent) {
        if (scrollView == null || headerContent == null) return;

        scrollView.setOnScrollChangeListener(
                (NestedScrollView.OnScrollChangeListener)
                        (v, x, y, oldX, oldY) -> {
                            float max = 280f;
                            float ratio = Math.min(y / max, 1f);

                            headerContent.setAlpha(1f - ratio);
                            headerContent.setTranslationY(-y * 0.4f);
                            headerContent.setScaleX(1f - ratio * 0.08f);
                            headerContent.setScaleY(1f - ratio * 0.08f);
                        });
    }
}
