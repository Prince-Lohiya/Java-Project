package com.studentrank.ui.view;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Custom Canvas bar chart displaying grade distribution (O, A+, A, B+, B, C, F).
 */
public class GradeDistributionBarView extends View {
    private final Map<String, Long> distribution = new LinkedHashMap<>();
    private final Paint barPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint countPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    public GradeDistributionBarView(Context context) {
        this(context, null);
    }

    public GradeDistributionBarView(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public GradeDistributionBarView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        float density = getResources().getDisplayMetrics().density;
        trackPaint.setColor(Color.parseColor("#E2E8F0"));
        labelPaint.setColor(Color.parseColor("#334155"));
        labelPaint.setTextSize(11f * density);
        labelPaint.setTextAlign(Paint.Align.CENTER);

        countPaint.setColor(Color.parseColor("#0F172A"));
        countPaint.setTextSize(11f * density);
        countPaint.setFakeBoldText(true);
        countPaint.setTextAlign(Paint.Align.CENTER);
    }

    public void setDistribution(Map<String, Long> map) {
        distribution.clear();
        if (map != null) {
            distribution.putAll(map);
        }
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (distribution.isEmpty()) {
            return;
        }

        float w = getWidth();
        float h = getHeight();
        float density = getResources().getDisplayMetrics().density;

        float padLeft = 12f * density;
        float padRight = 12f * density;
        float padTop = 24f * density;
        float padBottom = 28f * density;

        float chartW = w - padLeft - padRight;
        float chartH = h - padTop - padBottom;
        if (chartW <= 0 || chartH <= 0) {
            return;
        }

        long maxCount = 1;
        for (Long val : distribution.values()) {
            if (val != null && val > maxCount) {
                maxCount = val;
            }
        }

        List<Map.Entry<String, Long>> entries = new ArrayList<>(distribution.entrySet());
        float slotW = chartW / entries.size();
        float barW = Math.min(34f * density, slotW * 0.56f);
        float baseY = padTop + chartH;
        float radius = 5f * density;

        for (int i = 0; i < entries.size(); i++) {
            Map.Entry<String, Long> entry = entries.get(i);
            String grade = entry.getKey();
            long count = entry.getValue() != null ? entry.getValue() : 0L;

            float centerX = padLeft + slotW * i + slotW / 2f;
            float left = centerX - barW / 2f;
            float right = centerX + barW / 2f;

            canvas.drawRoundRect(new RectF(left, padTop, right, baseY), radius, radius, trackPaint);

            float barH = (count / (float) maxCount) * chartH;
            float top = baseY - barH;
            barPaint.setColor("F".equals(grade)
                    ? Color.parseColor("#B91C1C")
                    : Color.parseColor("#0F766E"));

            if (barH > 0) {
                canvas.drawRoundRect(new RectF(left, top, right, baseY), radius, radius, barPaint);
            }

            canvas.drawText(String.valueOf(count), centerX, Math.max(14f * density, top - 6f * density), countPaint);
            canvas.drawText(grade, centerX, baseY + 18f * density, labelPaint);
        }
    }
}
