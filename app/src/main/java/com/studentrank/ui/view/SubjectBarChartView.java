package com.studentrank.ui.view;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

import com.studentrank.model.SubjectStats;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Custom Canvas bar chart displaying subject-wise average percentages.
 */
public class SubjectBarChartView extends View {
    private final List<SubjectStats> data = new ArrayList<>();

    private final Paint barPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint gridPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint valuePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint emptyPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    public SubjectBarChartView(Context context) {
        this(context, null);
    }

    public SubjectBarChartView(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public SubjectBarChartView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        float density = getResources().getDisplayMetrics().density;

        barPaint.setColor(Color.parseColor("#1E40AF"));
        trackPaint.setColor(Color.parseColor("#E2E8F0"));
        gridPaint.setColor(Color.parseColor("#CBD5E1"));
        gridPaint.setStrokeWidth(1f * density);

        labelPaint.setColor(Color.parseColor("#334155"));
        labelPaint.setTextSize(11f * density);
        labelPaint.setTextAlign(Paint.Align.CENTER);

        valuePaint.setColor(Color.parseColor("#0F172A"));
        valuePaint.setTextSize(11f * density);
        valuePaint.setFakeBoldText(true);
        valuePaint.setTextAlign(Paint.Align.CENTER);

        emptyPaint.setColor(Color.parseColor("#64748B"));
        emptyPaint.setTextSize(13f * density);
        emptyPaint.setTextAlign(Paint.Align.CENTER);
    }

    public void setData(List<SubjectStats> statsList) {
        data.clear();
        if (statsList != null) {
            data.addAll(statsList);
        }
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float w = getWidth();
        float h = getHeight();
        float density = getResources().getDisplayMetrics().density;

        if (data.isEmpty()) {
            canvas.drawText("No subject data to chart yet", w / 2f, h / 2f, emptyPaint);
            return;
        }

        float padLeft = 16f * density;
        float padRight = 16f * density;
        float padTop = 26f * density;
        float padBottom = 34f * density;

        float chartW = w - padLeft - padRight;
        float chartH = h - padTop - padBottom;
        if (chartW <= 0 || chartH <= 0) {
            return;
        }

        // Baseline
        float baseY = padTop + chartH;
        canvas.drawLine(padLeft, baseY, w - padRight, baseY, gridPaint);

        int count = data.size();
        float slotW = chartW / count;
        float barW = Math.min(44f * density, slotW * 0.56f);
        float radius = 6f * density;

        for (int i = 0; i < count; i++) {
            SubjectStats st = data.get(i);
            float centerX = padLeft + slotW * i + slotW / 2f;
            float left = centerX - barW / 2f;
            float right = centerX + barW / 2f;

            // Track background
            RectF trackRect = new RectF(left, padTop, right, baseY);
            canvas.drawRoundRect(trackRect, radius, radius, trackPaint);

            // Filled bar
            float pct = (float) Math.max(0.0, Math.min(100.0, st.getAveragePercentage()));
            float barH = (pct / 100f) * chartH;
            float top = baseY - barH;

            if (pct >= 75f) {
                barPaint.setColor(Color.parseColor("#15803D"));
            } else if (pct >= 40f) {
                barPaint.setColor(Color.parseColor("#1E40AF"));
            } else {
                barPaint.setColor(Color.parseColor("#B91C1C"));
            }

            if (barH > 0) {
                RectF barRect = new RectF(left, top, right, baseY);
                canvas.drawRoundRect(barRect, radius, radius, barPaint);
            }

            // Percentage text above bar
            String pctText = String.format(Locale.US, "%.0f%%", pct);
            canvas.drawText(pctText, centerX, Math.max(14f * density, top - 6f * density), valuePaint);

            // Subject code below baseline
            String code = st.getSubject().getCode();
            if (code.length() > 8) {
                code = code.substring(0, 8);
            }
            canvas.drawText(code, centerX, baseY + 18f * density, labelPaint);
        }
    }
}
