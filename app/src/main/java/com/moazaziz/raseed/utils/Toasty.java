package com.moazaziz.raseed.utils;

import android.content.Context;
import android.widget.Toast;

import com.google.android.material.snackbar.Snackbar;

import android.view.View;

import com.moazaziz.raseed.R;

/** رسائل بهوية التطبيق */
public final class Toasty {

    private Toasty() {}

    public static void success(View root, String msg) {
        show(root, msg, R.color.color_payment);
    }

    public static void error(View root, String msg) {
        show(root, msg, R.color.color_debt);
    }

    public static void info(View root, String msg) {
        show(root, msg, R.color.brand_night);
    }

    private static void show(View root, String msg, int colorRes) {
        if (root == null) return;
        Context ctx = root.getContext();

        Snackbar bar = Snackbar.make(root, msg,
                Snackbar.LENGTH_SHORT);
        bar.setBackgroundTint(ctx.getColor(colorRes));
        bar.setTextColor(ctx.getColor(R.color.white));
        bar.setActionTextColor(ctx.getColor(R.color.brand_gold));

        View v = bar.getView();
        v.setTranslationY(-24f);
        v.setBackground(ctx.getDrawable(R.drawable.bg_snackbar));

        bar.show();
    }

    /** توست عادي — لو ما في root view */
    public static void quick(Context ctx, String msg) {
        Toast.makeText(ctx, msg, Toast.LENGTH_SHORT).show();
    }
}
