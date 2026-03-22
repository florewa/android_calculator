package com.example.calculator;

import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

/**
 * Активность отображения графика синусоиды y = sin(x).
 * При открытии записывает координаты точек в БД SQLite,
 * определяет экстремумы и выделяет их на графике.
 */
public class GraphActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_graph);

        GraphView graphView = findViewById(R.id.graphView);

        Button btnExitGraph = findViewById(R.id.btnExitGraph);
        btnExitGraph.setOnClickListener(v -> finish());

        // После получения View реальных размеров — работа с БД
        graphView.post(() -> populateDatabase(graphView));
    }

    /**
     * Очищает таблицу БД, записывает координаты синусоиды,
     * находит экстремумы и передаёт их в GraphView.
     */
    private void populateDatabase(GraphView graphView) {
        int width = graphView.getWidth();
        int height = graphView.getHeight();
        float cx = width  / 2f;

        DatabaseHelper db = new DatabaseHelper(this);

        // Шаг 1: удалить старые данные из таблицы
        db.clearPoints();

        // Шаг 2: сформировать точки синусоиды и записать в БД
        List<double[]> points = new ArrayList<>(width);
        for (int px = 0; px < width; px++) {
            double x = (px - cx) / GraphView.GRID_STEP;
            double y = Math.sin(x);
            points.add(new double[]{x, y});
        }
        db.insertPoints(points);

        // Шаг 3: найти экстремумы из данных БД
        List<double[]> extrema = db.findExtrema();
        db.close();

        // Шаг 4: передать экстремумы в GraphView для отображения
        graphView.setExtrema(extrema);
    }
}
