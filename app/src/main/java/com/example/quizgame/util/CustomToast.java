package com.example.quizgame.util;

import android.app.Activity;
import android.content.Context;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.example.quizgame.R;

public class CustomToast {

    private static void showInternal(Context context, String message, int layoutRes) {
        if (!(context instanceof Activity)) {
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show();
            return;
        }
        Activity activity = (Activity) context;
        LayoutInflater inflater = activity.getLayoutInflater();
        View layout = inflater.inflate(layoutRes, null);

        TextView tv = layout.findViewById(R.id.tvToast);
        tv.setText(message);

        Toast toast = new Toast(context);
        toast.setView(layout);
        toast.setDuration(Toast.LENGTH_LONG);

        // Căn top-center, offset theo trục Y
        int xOffsetPx = 0;
        int yOffsetPx = (int) (activity.getResources().getDisplayMetrics().density * 72);
        toast.setGravity(Gravity.TOP | Gravity.CENTER_HORIZONTAL, xOffsetPx, yOffsetPx);

        // Áp dụng animation trượt từ phải ra
        try {
            android.view.animation.Animation anim = android.view.animation.AnimationUtils.loadAnimation(context, R.anim.slide_in_right_toast);
            layout.startAnimation(anim);
        } catch (Exception ignored) { }

        toast.show();
    }

    public static void showSuccess(Context context, String message) {
        showInternal(context, message, R.layout.view_toast_success);
    }

    public static void showError(Context context, String message) {
        showInternal(context, message, R.layout.view_toast_error);
    }

    public static void showWarning(Context context, String message) {
        showInternal(context, message, R.layout.view_toast_warning);
    }
}
