package com.example.calculator;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

public class MenuActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_menu);

        // Кнопка "Калькулятор" — открывает активность калькулятора
        Button btnCalculator = findViewById(R.id.btnCalculator);
        btnCalculator.setOnClickListener(v -> {
            Intent intent = new Intent(MenuActivity.this, MainActivity.class);
            startActivity(intent);
        });

        // Кнопка "Графики" — открывает активность с графиком функции
        Button btnGraphics = findViewById(R.id.btnGraphics);
        btnGraphics.setEnabled(true);
        btnGraphics.setOnClickListener(v -> {
            Intent intent = new Intent(MenuActivity.this, GraphActivity.class);
            startActivity(intent);
        });

        // Кнопка "Выход" — завершает приложение
        Button btnExit = findViewById(R.id.btnExit);
        btnExit.setOnClickListener(v -> {
            new AlertDialog.Builder(MenuActivity.this)
                    .setTitle("Выход")
                    .setMessage("Вы действительно хотите выйти из приложения?")
                    .setCancelable(false)
                    .setPositiveButton("Да", (dialog, which) -> {
                        finishAffinity();
                    })
                    .setNegativeButton("Нет", (dialog, which) -> dialog.dismiss())
                    .show();
        });
    }
}
