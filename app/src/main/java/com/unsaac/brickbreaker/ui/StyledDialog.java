package com.unsaac.brickbreaker.ui;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

public class StyledDialog {

    public interface OnActionListener {
        void onAction();
    }

    public static class ActionItem {
        public final String label;
        public final int buttonColor;
        public final OnActionListener listener;

        public ActionItem(String label, int buttonColor, OnActionListener listener) {
            this.label = label;
            this.buttonColor = buttonColor;
            this.listener = listener;
        }
    }

    public static Dialog create(
            Context context,
            String title,
            String message,
            int accentColor,
            boolean cancelable,
            ActionItem... actions
    ) {
        Dialog dialog = new Dialog(context);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setCancelable(cancelable);
        dialog.setCanceledOnTouchOutside(cancelable);

        // Contenedor principal con fondo oscuro y borde de color
        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(44, 40, 44, 36);

        GradientDrawable cardBg = new GradientDrawable();
        cardBg.setColor(Color.parseColor("#162033"));
        cardBg.setCornerRadius(36f);
        cardBg.setStroke(4, accentColor);
        card.setBackground(cardBg);

        // Franja superior / Título
        TextView tvTitle = new TextView(context);
        tvTitle.setText(title);
        tvTitle.setTextColor(accentColor);
        tvTitle.setTextSize(20f);
        tvTitle.setTypeface(Typeface.DEFAULT_BOLD);
        tvTitle.setGravity(Gravity.CENTER);
        tvTitle.setPadding(0, 0, 0, 18);
        card.addView(tvTitle);

        // Línea separadora sutil
        View divider = new View(context);
        divider.setBackgroundColor(Color.parseColor("#2E3F5E"));
        LinearLayout.LayoutParams divParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 3
        );
        divParams.bottomMargin = 22;
        card.addView(divider, divParams);

        // Mensaje desplazable (útil si el tutorial es largo en pantallas pequeñas)
        ScrollView scrollView = new ScrollView(context);
        LinearLayout.LayoutParams scrollParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
        );
        scrollParams.bottomMargin = 28;

        TextView tvMessage = new TextView(context);
        tvMessage.setText(message);
        tvMessage.setTextColor(Color.parseColor("#E6EEF8"));
        tvMessage.setTextSize(14.5f);
        tvMessage.setLineSpacing(8f, 1.15f);
        scrollView.addView(tvMessage);
        card.addView(scrollView, scrollParams);

        // Botones estilizados
        LinearLayout buttonsBox = new LinearLayout(context);
        buttonsBox.setOrientation(LinearLayout.VERTICAL);

        for (int i = 0; i < actions.length; i++) {
            ActionItem item = actions[i];
            Button btn = new Button(context);
            btn.setText(item.label);
            btn.setTextColor(Color.WHITE);
            btn.setTextSize(14.5f);
            btn.setTypeface(Typeface.DEFAULT_BOLD);
            btn.setAllCaps(true);

            GradientDrawable btnBg = new GradientDrawable();
            btnBg.setColor(item.buttonColor);
            btnBg.setCornerRadius(24f);
            btn.setBackground(btnBg);

            LinearLayout.LayoutParams btnParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            if (i > 0) {
                btnParams.topMargin = 16;
            }

            btn.setOnClickListener(v -> {
                dialog.dismiss();
                if (item.listener != null) {
                    item.listener.onAction();
                }
            });

            buttonsBox.addView(btn, btnParams);
        }

        card.addView(buttonsBox);
        dialog.setContentView(card);

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
            int width = (int) (context.getResources().getDisplayMetrics().widthPixels * 0.88);
            dialog.getWindow().setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
        }

        return dialog;
    }
}