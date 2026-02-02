package com.finalexam.aurawell.view;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.View;

public class SimpleBarChartView extends View {
    
    private String[] labels;
    private float[] values;
    private int[] colors;
    private Paint barPaint, textPaint, linePaint;
    private float maxValue;
    
    public SimpleBarChartView(Context context) {
        super(context);
        init();
    }

    public SimpleBarChartView(Context context, android.util.AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public SimpleBarChartView(Context context, android.util.AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }
    
    private void init() {
        barPaint = new Paint();
        barPaint.setAntiAlias(true);
        barPaint.setStyle(Paint.Style.FILL);
        
        textPaint = new Paint();
        textPaint.setAntiAlias(true);
        textPaint.setColor(0xFF666666);
        textPaint.setTextSize(32f);
        textPaint.setTextAlign(Paint.Align.CENTER);
        
        linePaint = new Paint();
        linePaint.setColor(0xFFE0E0E0);
        linePaint.setStrokeWidth(2f);
    }
    
    public void setData(String[] labels, float[] values, int[] colors) {
        this.labels = labels;
        this.values = values;
        this.colors = colors;
        
        // Find max value
        maxValue = 0;
        for (float value : values) {
            if (value > maxValue) maxValue = value;
        }
        
        if (maxValue == 0) maxValue = 1; // Prevent div by zero
        invalidate();
    }
    
    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int width = MeasureSpec.getSize(widthMeasureSpec);
        int height = 600; // Fixed height in pixels
        setMeasuredDimension(width, height);
    }
    
    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        
        if (labels == null || values == null) return;
        
        int width = getWidth();
        int height = getHeight();
        float barWidth = (float) width / labels.length * 0.6f;
        float spacing = (float) width / labels.length;
        float bottomPadding = 100f;
        float topPadding = 50f;
        float chartHeight = height - bottomPadding - topPadding;
        
        // Draw grid lines
        for (int i = 0; i <= 5; i++) {
            float y = topPadding + (chartHeight / 5 * i);
            canvas.drawLine(0, y, width, y, linePaint);
        }
        
        // Draw bars
        for (int i = 0; i < labels.length && i < values.length; i++) {
            float x = spacing * i + (spacing - barWidth) / 2;
            float barHeight = (values[i] / maxValue) * chartHeight;
            float top = height - bottomPadding - barHeight;
            
            barPaint.setColor(colors[i % colors.length]);
            RectF rect = new RectF(x, top, x + barWidth, height - bottomPadding);
            canvas.drawRoundRect(rect, 12f, 12f, barPaint);
            
            // Draw label
            canvas.drawText(labels[i], x + barWidth / 2, height - bottomPadding + 40, textPaint);
            
            // Draw value
            textPaint.setTextSize(28f);
            canvas.drawText(String.valueOf((int)values[i]), x + barWidth / 2, top - 10, textPaint);
            textPaint.setTextSize(32f);
        }
    }
}
