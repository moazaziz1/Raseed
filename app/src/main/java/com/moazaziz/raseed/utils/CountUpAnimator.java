package com.moazaziz.raseed.utils;

import android.animation.ValueAnimator;
import android.view.animation.DecelerateInterpolator;
import android.widget.TextView;

public class CountUpAnimator {

    /** يعدّ المبلغ من الصفر للقيمة النهائية */
    public static void animateMoney(TextView view, double target) {
        if (view == null) return;

        ValueAnimator animator =
                ValueAnimator.ofFloat(0f, (float) target);
        animator.setDuration(1100);
        animator.setInterpolator(new DecelerateInterpolator(1.6f));
        animator.addUpdateListener(a -> {
            float v = (float) a.getAnimatedValue();
            view.setText(CurrencyFormatter.format(v));
        });
        animator.start();
    }

    /** يعدّ عدد صحيح مع لاحقة نصية */
    public static void animateInt(TextView view, int target,
                                  String suffix) {
        if (view == null) return;

        ValueAnimator animator = ValueAnimator.ofInt(0, target);
        animator.setDuration(800);
        animator.setInterpolator(new DecelerateInterpolator(1.6f));
        animator.addUpdateListener(a ->
                view.setText(a.getAnimatedValue() + suffix));
        animator.start();
    }
}
