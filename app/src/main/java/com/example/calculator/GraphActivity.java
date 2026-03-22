package com.example.calculator;

import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

/**
 * Активность отображения графика функции y = arctan(x).
 * Содержит элемент Canvas (GraphView) и графическую кнопку «Выход».
 */
public class GraphActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_graph);

        // Графическая кнопка «Выход» — возврат на основную активность
        Button btnExitGraph = findViewById(R.id.btnExitGraph);
        btnExitGraph.setOnClickListener(v -> finish());
    }
}
