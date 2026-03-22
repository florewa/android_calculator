package com.example.calculator;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.view.View;

/**
 * Пользовательский элемент View для отображения координатной сетки
 * и графика функции y = arctan(x).
 */
public class GraphView extends View {

    private Paint paintGrid;    // Кисть для координатной сетки
    private Paint paintAxis;    // Кисть для осей координат
    private Paint paintGraph;   // Кисть для графика функции
    private Paint paintText;    // Кисть для подписей осей

    private static final int GRID_STEP = 30; // Шаг сетки в пикселях

    public GraphView(Context context) {
        super(context);
        init();
    }

    public GraphView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    /** Инициализация графических кистей */
    private void init() {
        // Сетка — тонкие серые линии
        paintGrid = new Paint();
        paintGrid.setColor(Color.LTGRAY);
        paintGrid.setStrokeWidth(1f);
        paintGrid.setStyle(Paint.Style.STROKE);

        // Оси — тёмные линии средней толщины
        paintAxis = new Paint();
        paintAxis.setColor(Color.DKGRAY);
        paintAxis.setStrokeWidth(2f);
        paintAxis.setStyle(Paint.Style.STROKE);

        // График — синяя линия
        paintGraph = new Paint();
        paintGraph.setColor(Color.BLUE);
        paintGraph.setStrokeWidth(3f);
        paintGraph.setStyle(Paint.Style.STROKE);
        paintGraph.setAntiAlias(true);

        // Подписи осей
        paintText = new Paint();
        paintText.setColor(Color.BLACK);
        paintText.setTextSize(24f);
        paintText.setAntiAlias(true);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        int width  = getWidth();
        int height = getHeight();

        // Центр координат — середина экрана
        float cx = width  / 2f;
        float cy = height / 2f;

        drawGrid(canvas, width, height);
        drawAxes(canvas, cx, cy, width, height);
        drawGraph(canvas, cx, cy, width, height);
    }

    /** Рисует координатную сетку с шагом GRID_STEP пикселей */
    private void drawGrid(Canvas canvas, int width, int height) {
        // Вертикальные линии
        for (int x = 0; x < width; x += GRID_STEP) {
            canvas.drawLine(x, 0, x, height, paintGrid);
        }
        // Горизонтальные линии
        for (int y = 0; y < height; y += GRID_STEP) {
            canvas.drawLine(0, y, width, y, paintGrid);
        }
    }

    /** Рисует оси координат и подписи */
    private void drawAxes(Canvas canvas, float cx, float cy,
                          int width, int height) {
        // Ось X
        canvas.drawLine(0, cy, width, cy, paintAxis);
        // Ось Y
        canvas.drawLine(cx, 0, cx, height, paintAxis);

        // Стрелки осей
        canvas.drawLine(width - 20, cy - 10, width, cy, paintAxis);
        canvas.drawLine(width - 20, cy + 10, width, cy, paintAxis);
        canvas.drawLine(cx - 10, 20, cx, 0, paintAxis);
        canvas.drawLine(cx + 10, 20, cx, 0, paintAxis);

        // Подписи осей
        canvas.drawText("X", width - 20, cy - 15, paintText);
        canvas.drawText("Y", cx + 8,  20, paintText);
        canvas.drawText("0", cx + 4,  cy - 4, paintText);
    }

    /**
     * Рисует график функции y = arctan(x).
     * Масштаб: 1 единица = GRID_STEP пикселей по обеим осям.
     * Диапазон x: от левого до правого края экрана.
     */
    private void drawGraph(Canvas canvas, float cx, float cy,
                           int width, int height) {
        Path path = new Path();
        boolean firstPoint = true;

        // Количество шагов по пикселям (по ширине экрана)
        for (int px = 0; px < width; px++) {
            // Переводим пиксель в математическую координату x
            double x = (px - cx) / GRID_STEP;

            // Вычисляем y = arctan(x) в радианах
            double y = Math.atan(x);

            // Переводим математическую y обратно в пиксели
            // (ось Y инвертирована: вниз — положительное направление экрана)
            float pyScreen = cy - (float)(y * GRID_STEP);

            // Проверяем что точка в пределах экрана
            if (pyScreen < 0 || pyScreen > height) {
                firstPoint = true;
                continue;
            }

            if (firstPoint) {
                path.moveTo(px, pyScreen);
                firstPoint = false;
            } else {
                path.lineTo(px, pyScreen);
            }
        }

        canvas.drawPath(path, paintGraph);
    }
}
