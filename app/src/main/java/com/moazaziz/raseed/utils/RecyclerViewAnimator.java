package com.moazaziz.raseed.utils;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.Context;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.animation.AnimationUtils;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.LayoutAnimationController;
import android.view.animation.OvershootInterpolator;

import androidx.recyclerview.widget.RecyclerView;

import com.moazaziz.raseed.R;

/**
 * حركات واجهة مشتركة — RecyclerView + عناصر مفردة.
 * كل الدوال آمنة ضد null.
 */
public final class RecyclerViewAnimator {

    private RecyclerViewAnimator() {}

    // ══════════════ RecyclerView ══════════════

    /** يشغّل حركة التتابع على القائمة */
    public static void runLayoutAnimation(RecyclerView rv) {
        if (rv == null || rv.getAdapter() == null) return;

        Context ctx = rv.getContext();
        LayoutAnimationController controller =
                AnimationUtils.loadLayoutAnimation(
                        ctx, R.anim.layout_animation_fall_down);
        rv.setLayoutAnimation(controller);
        rv.getAdapter().notifyDataSetChanged();
        rv.scheduleLayoutAnimation();
    }

    /** يعيد تشغيل الحركة بدون إعادة بناء البيانات */
    public static void replayLayoutAnimation(RecyclerView rv) {
        if (rv == null) return;
        rv.scheduleLayoutAnimation();
    }

    // ══════════════ دخول العناصر ══════════════

    /** العنصر يطلع من تحت — مع تأخير حسب موقعه */
    public static void animateView(View v, int position) {
        if (v == null) return;
        v.setAlpha(0f);
        v.setTranslationY(40f);
        v.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(420)
                .setStartDelay(position * 55L)
                .setInterpolator(new DecelerateInterpolator(1.7f))
                .start();
    }

    /** يظهر بقفزة من الصغر */
    public static void popIn(View v, long delay) {
        if (v == null) return;
        v.setAlpha(0f);
        v.setScaleX(0.55f);
        v.setScaleY(0.55f);
        v.animate()
                .alpha(1f)
                .scaleX(1f).scaleY(1f)
                .setStartDelay(delay)
                .setDuration(480)
                .setInterpolator(new OvershootInterpolator(2f))
                .start();
    }

    /** كل أبناء الحاوية يطلعوا بالتتابع */
    public static void staggerChildren(View container) {
        if (!(container instanceof android.view.ViewGroup)) return;

        android.view.ViewGroup g =
                (android.view.ViewGroup) container;
        for (int i = 0; i < g.getChildCount(); i++) {
            animateView(g.getChildAt(i), i);
        }
    }

    // ══════════════ ردود فعل ══════════════

    /** نبضة خفيفة */
    public static void pulse(View v) {
        if (v == null) return;
        ObjectAnimator sx = ObjectAnimator.ofFloat(
                v, "scaleX", 1f, 1.06f, 1f);
        ObjectAnimator sy = ObjectAnimator.ofFloat(
                v, "scaleY", 1f, 1.06f, 1f);
        AnimatorSet set = new AnimatorSet();
        set.playTogether(sx, sy);
        set.setDuration(320);
        set.setInterpolator(new DecelerateInterpolator());
        set.start();
    }

    /** نبض مستمر — للعناصر الحيّة */
    public static ValueAnimator pulseForever(View v, float scale) {
        if (v == null) return null;
        ValueAnimator a = ValueAnimator.ofFloat(1f, scale);
        a.setDuration(1400);
        a.setRepeatCount(ValueAnimator.INFINITE);
        a.setRepeatMode(ValueAnimator.REVERSE);
        a.setInterpolator(new DecelerateInterpolator());
        a.addUpdateListener(an -> {
            float s = (float) an.getAnimatedValue();
            v.setScaleX(s);
            v.setScaleY(s);
        });
        a.start();
        return a;
    }

    /** اهتزاز — للأخطاء */
    public static void shake(View v) {
        if (v == null) return;
        v.performHapticFeedback(
                HapticFeedbackConstants.LONG_PRESS);
        ObjectAnimator a = ObjectAnimator.ofFloat(
                v, "translationX",
                0f, -14f, 14f, -11f, 11f, -7f, 7f, -3f, 3f, 0f);
        a.setDuration(480);
        a.start();
    }

    /** ضغطة زر — ينكمش ويرجع */
    public static void press(View v) {
        if (v == null) return;
        v.performHapticFeedback(
                HapticFeedbackConstants.KEYBOARD_TAP);
        v.animate()
                .scaleX(0.9f).scaleY(0.9f)
                .setDuration(90)
                .withEndAction(() -> v.animate()
                        .scaleX(1f).scaleY(1f)
                        .setDuration(140)
                        .setInterpolator(
                                new OvershootInterpolator(2.4f))
                        .start())
                .start();
    }

    /** قفزة نجاح */
    public static void success(View v) {
        if (v == null) return;
        v.setScaleX(0.7f);
        v.setScaleY(0.7f);
        v.animate()
                .scaleX(1f).scaleY(1f)
                .setDuration(420)
                .setInterpolator(new OvershootInterpolator(3.2f))
                .start();
    }

    // ══════════════ ظهور واختفاء ══════════════

    /** يظهر بنعومة */
    public static void fadeIn(View v, long duration) {
        if (v == null) return;
        v.setAlpha(0f);
        v.setVisibility(View.VISIBLE);
        v.animate()
                .alpha(1f)
                .setDuration(duration)
                .start();
    }

    /** يختفي بنعومة */
    public static void fadeOut(View v, long duration) {
        if (v == null) return;
        v.animate()
                .alpha(0f)
                .setDuration(duration)
                .withEndAction(() -> v.setVisibility(View.GONE))
                .start();
    }
}
