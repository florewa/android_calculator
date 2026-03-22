package com.example.calculator;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.view.View;

import java.util.ArrayList;
import java.util.List;

/**
 * Пользовательский элемент View для отображения координатной сетки,
 * графика синусоиды y = sin(x) и её экстремумов.
 */
public class GraphView extends View {

    static final int GRID_STEP = 30; // шаг сетки и масштаб: 1 единица = 30 пикселей

    private Paint paintGrid;
    private Paint paintAxis;
    private Paint paintGraph;
    private Paint paintText;
    private Paint paintExtrema;

    private List<double[]> extrema = new ArrayList<>();

    public GraphView(Context context) {
        super(context);
        init();
    }

    public GraphView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        paintGrid = new Paint();
        paintGrid.setColor(Color.LTGRAY);
        paintGrid.setStrokeWidth(1f);
        paintGrid.setStyle(Paint.Style.STROKE);

        paintAxis = new Paint();
        paintAxis.setColor(Color.DKGRAY);
        paintAxis.setStrokeWidth(2f);
        paintAxis.setStyle(Paint.Style.STROKE);

        paintGraph = new Paint();
        paintGraph.setColor(Color.BLUE);
        paintGraph.setStrokeWidth(3f);
        paintGraph.setStyle(Paint.Style.STROKE);
        paintGraph.setAntiAlias(true);

        paintText = new Paint();
        paintText.setColor(Color.BLACK);
        paintText.setTextSize(24f);
        paintText.setAntiAlias(true);

        paintExtrema = new Paint();
        paintExtrema.setColor(Color.RED);
        paintExtrema.setStyle(Paint.Style.FILL);
        paintExtrema.setAntiAlias(true);
    }

    /** Передать список экстремумов {x_math, y_math} для отображения */
    public void setExtrema(List<double[]> extrema) {
        this.extrema = extrema;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        int width  = getWidth();
        int height = getHeight();
        float cx = width  / 2f;
        float cy = height / 2f;

        drawGrid(canvas, width, height);
        drawAxes(canvas, cx, cy, width, height);
        drawSinusoid(canvas, cx, cy, width, height);
        drawExtrema(canvas, cx, cy);
    }

    private void drawGrid(Canvas canvas, int width, int height) {
        for (int x = 0; x < width; x += GRID_STEP)
            canvas.drawLine(x, 0, x, height, paintGrid);
        for (int y = 0; y < height; y += GRID_STEP)
            canvas.drawLine(0, y, width, y, paintGrid);
    }

    private void drawAxes(Canvas canvas, float cx, float cy, int width, int height) {
        canvas.drawLine(0, cy, width, cy, paintAxis);
        canvas.drawLine(cx, 0, cx, height, paintAxis);

        canvas.drawLine(width - 20, cy - 10, width, cy, paintAxis);
        canvas.drawLine(width - 20, cy + 10, width, cy, paintAxis);
        canvas.drawLine(cx - 10, 20, cx, 0, paintAxis);
        canvas.drawLine(cx + 10, 20, cx, 0, paintAxis);

        canvas.drawText("X", width - 20, cy - 15, paintText);
        canvas.drawText("Y", cx + 8,  20, paintText);
        canvas.drawText("0", cx + 4,  cy - 4, paintText);
    }

    /** Рисует график y = sin(x) по пикселям */
    private void drawSinusoid(Canvas canvas, float cx, float cy, int width, int height) {
        Path path = new Path();
        boolean first = true;

        for (int px = 0; px < width; px++) {
            double x = (px - cx) / GRID_STEP;
            double y = Math.sin(x);
            float pyScreen = cy - (float)(y * GRID_STEP);

            if (pyScreen < 0 || pyScreen > height) { first = true; continue; }

            if (first) { path.moveTo(px, pyScreen); first = false; }
            else        path.lineTo(px, pyScreen);
        }

        canvas.drawPath(path, paintGraph);
    }

    /** Рисует экстремумы в виде красных закрашенных кружков */
    private void drawExtrema(Canvas canvas, float cx, float cy) {
        for (double[] pt : extrema) {
            float px = cx + (float)(pt[0] * GRID_STEP);
            float py = cy - (float)(pt[1] * GRID_STEP);
            canvas.drawCircle(px, py, 10, paintExtrema);
        }
    }
}
