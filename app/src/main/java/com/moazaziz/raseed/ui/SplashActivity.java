package com.moazaziz.raseed.ui;

import android.animation.ValueAnimator;
import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;

import androidx.appcompat.app.AppCompatActivity;

import com.moazaziz.raseed.R;
import com.moazaziz.raseed.ui.settings.PinLockActivity;
import com.moazaziz.raseed.utils.PinManager;

@SuppressLint("CustomSplashScreen")
public class SplashActivity extends AppCompatActivity {

    private static final int SPLASH_DELAY = 2000;

    private final Handler splashHandler =
            new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        playIntro();

        Runnable navigateRunnable = () -> {
            SharedPreferences prefs = getSharedPreferences(
                    OnboardingActivity.PREFS_NAME, MODE_PRIVATE);

            boolean onboardingDone = prefs.getBoolean(
                    OnboardingActivity.KEY_ONBOARDING_DONE, false);

            if (!onboardingDone) {
                startActivity(new Intent(this, OnboardingActivity.class));
            } else {
                PinManager pinManager = new PinManager(this);
                if (pinManager.isLockEnabled()) {
                    startActivity(new Intent(this, PinLockActivity.class));
                } else {
                    startActivity(new Intent(this, MainActivity.class));
                }
            }
            overridePendingTransition(
                    android.R.anim.fade_in, android.R.anim.fade_out);
            finish();
        };

        splashHandler.postDelayed(navigateRunnable, SPLASH_DELAY);
    }

    private void playIntro() {
        View logo = findViewById(R.id.image_logo);
        View glow = findViewById(R.id.logo_glow);
        View shimmer = findViewById(R.id.shimmer_sweep);
        if (logo == null) return;

        logo.setAlpha(0f);
        logo.setScaleX(0.7f);
        logo.setScaleY(0.7f);
        logo.animate()
                .alpha(1f)
                .scaleX(1f).scaleY(1f)
                .setDuration(600)
                .setInterpolator(new OvershootInterpolator(1.6f))
                .withEndAction(() -> {
                    playGlowPulse(glow);
                    playShimmerSweep(shimmer);
                })
                .start();
    }

    private void playGlowPulse(View glow) {
        if (glow == null) return;
        glow.animate().alpha(1f).setDuration(400).start();

        ValueAnimator pulse = ValueAnimator.ofFloat(0.9f, 1.15f);
        pulse.setDuration(1300);
        pulse.setRepeatCount(ValueAnimator.INFINITE);
        pulse.setRepeatMode(ValueAnimator.REVERSE);
        pulse.setInterpolator(new DecelerateInterpolator());
        pulse.addUpdateListener(a -> {
            float s = (float) a.getAnimatedValue();
            glow.setScaleX(s);
            glow.setScaleY(s);
        });
        pulse.start();
    }

    private void playShimmerSweep(View shimmer) {
        if (shimmer == null) return;
        shimmer.setTranslationX(-200f);
        shimmer.setAlpha(1f);
        shimmer.animate()
                .translationX(200f)
                .setDuration(750)
                .setInterpolator(new DecelerateInterpolator())
                .withEndAction(() -> shimmer.setAlpha(0f))
                .start();
    }
}
