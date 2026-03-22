package com.example.calculator;

import android.app.AlertDialog;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private TextView tvDisplayA, tvDisplayB, tvResult;
    private final StringBuilder inputA = new StringBuilder();
    private final StringBuilder inputB = new StringBuilder();
    private boolean editingA = true;
    private boolean hasDecimalA = false;
    private boolean hasDecimalB = false;
    private String currentOp = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        checkScreenResolution();

        tvDisplayA = findViewById(R.id.tvDisplayA);
        tvDisplayB = findViewById(R.id.tvDisplayB);
        tvResult   = findViewById(R.id.tvResult);

        // Переключение активного поля по нажатию
        tvDisplayA.setOnClickListener(v -> setFocusA(true));
        tvDisplayB.setOnClickListener(v -> setFocusA(false));

        // Кнопки цифр
        int[] btnIds = {R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3, R.id.btn4,
                        R.id.btn5, R.id.btn6, R.id.btn7, R.id.btn8, R.id.btn9};
        String[] digits = {"0","1","2","3","4","5","6","7","8","9"};
        for (int i = 0; i < btnIds.length; i++) {
            final String d = digits[i];
            Button btn = findViewById(btnIds[i]);
            if (btn != null) btn.setOnClickListener(v -> onDigit(d));
        }

        // Кнопка запятой (ввод вещественных чисел)
        Button btnComma = findViewById(R.id.btnDecimal);
        if (btnComma != null) btnComma.setOnClickListener(v -> onComma());

        // Кнопки очистки
        Button btnC = findViewById(R.id.btnC);
        if (btnC != null) btnC.setOnClickListener(v -> clearAll());

        Button btnCE = findViewById(R.id.btnCE);
        if (btnCE != null) btnCE.setOnClickListener(v -> clearCurrent());

        // Кнопки арифметических операций
        Button btnAdd = findViewById(R.id.btnAdd);
        if (btnAdd != null) btnAdd.setOnClickListener(v -> setOperation("+"));

        Button btnSub = findViewById(R.id.btnSub);
        if (btnSub != null) btnSub.setOnClickListener(v -> setOperation("-"));

        Button btnMul = findViewById(R.id.btnMul);
        if (btnMul != null) btnMul.setOnClickListener(v -> setOperation("*"));

        Button btnDiv = findViewById(R.id.btnDiv);
        if (btnDiv != null) btnDiv.setOnClickListener(v -> setOperation("/"));

        Button btnPow = findViewById(R.id.btnPow);
        if (btnPow != null) btnPow.setOnClickListener(v -> setOperation("^"));

        // Кнопка вычисления результата
        Button btnEq = findViewById(R.id.btnEquals);
        if (btnEq != null) btnEq.setOnClickListener(v -> calculate());

        // Инженерные функции (применяются к числу А)
        Button btnSin = findViewById(R.id.btnSin);
        if (btnSin != null) btnSin.setOnClickListener(v -> applyToA("sin"));

        Button btnCos = findViewById(R.id.btnCos);
        if (btnCos != null) btnCos.setOnClickListener(v -> applyToA("cos"));

        Button btnSqrt = findViewById(R.id.btnSqrt);
        if (btnSqrt != null) btnSqrt.setOnClickListener(v -> applyToA("sqrt"));

        // Кнопка "Выход" — закрывает калькулятор и возвращает в главное меню
        Button btnExitCalc = findViewById(R.id.btnExitCalc);
        if (btnExitCalc != null) btnExitCalc.setOnClickListener(v -> finish());

        updateDisplay();
    }

    /** Устанавливает активное поле (А или В) и подсвечивает его */
    private void setFocusA(boolean focusOnA) {
        editingA = focusOnA;
        updateFocus();
    }

    /** Обновляет визуальное выделение активного поля */
    private void updateFocus() {
        int activeColor   = 0xFFBBDEFB; // голубой
        int inactiveColor = 0xFFEEEEEE; // серый
        tvDisplayA.setBackgroundColor(editingA ? activeColor : inactiveColor);
        tvDisplayB.setBackgroundColor(editingA ? inactiveColor : activeColor);
    }

    /** Добавляет цифру в активное поле */
    private void onDigit(String d) {
        if (editingA) {
            if (inputA.length() == 1 && inputA.charAt(0) == '0') inputA.setLength(0);
            inputA.append(d);
            tvDisplayA.setText(inputA);
        } else {
            if (inputB.length() == 1 && inputB.charAt(0) == '0') inputB.setLength(0);
            inputB.append(d);
            tvDisplayB.setText(inputB);
        }
    }

    /** Добавляет запятую (десятичный разделитель) в активное поле */
    private void onComma() {
        if (editingA) {
            if (!hasDecimalA) {
                if (inputA.length() == 0) inputA.append("0");
                inputA.append(",");
                hasDecimalA = true;
                tvDisplayA.setText(inputA);
            }
        } else {
            if (!hasDecimalB) {
                if (inputB.length() == 0) inputB.append("0");
                inputB.append(",");
                hasDecimalB = true;
                tvDisplayB.setText(inputB);
            }
        }
    }

    /** Устанавливает текущую операцию и переключает фокус на поле В */
    private void setOperation(String op) {
        if (inputA.length() == 0) {
            showError("Введите Число А!");
            return;
        }
        currentOp = op;
        setFocusA(false);
    }

    /** Вычисляет результат на основе двух операндов и выбранной операции */
    private void calculate() {
        if (inputA.length() == 0 || inputB.length() == 0) {
            showError("Введите оба числа!");
            return;
        }
        if (currentOp.isEmpty()) {
            showError("Выберите операцию!");
            return;
        }
        try {
            double a = toDouble(inputA.toString());
            double b = toDouble(inputB.toString());
            double result;
            switch (currentOp) {
                case "+": result = a + b; break;
                case "-": result = a - b; break;
                case "*": result = a * b; break;
                case "/":
                    if (b == 0) { showError("Деление на ноль невозможно!"); return; }
                    result = a / b;
                    break;
                case "^": result = Math.pow(a, b); break;
                default: return;
            }
            tvResult.setText(format(result));
        } catch (NumberFormatException e) {
            showError("Некорректный ввод данных!");
        }
    }

    /** Применяет унарную инженерную функцию к числу А */
    private void applyToA(String func) {
        if (inputA.length() == 0) {
            showError("Введите Число А!");
            return;
        }
        try {
            double a = toDouble(inputA.toString());
            double result;
            switch (func) {
                case "sin":
                    result = Math.sin(Math.toRadians(a));
                    break;
                case "cos":
                    result = Math.cos(Math.toRadians(a));
                    break;
                case "sqrt":
                    if (a < 0) { showError("Нельзя извлечь корень из отрицательного числа!"); return; }
                    result = Math.sqrt(a);
                    break;
                default: return;
            }
            String formatted = format(result);
            inputA.setLength(0);
            inputA.append(formatted);
            hasDecimalA = formatted.contains(",");
            tvDisplayA.setText(formatted);
        } catch (NumberFormatException e) {
            showError("Некорректный ввод данных!");
        }
    }

    /** Очищает все поля и сбрасывает состояние калькулятора */
    private void clearAll() {
        inputA.setLength(0);
        inputB.setLength(0);
        hasDecimalA = false;
        hasDecimalB = false;
        currentOp = "";
        editingA = true;
        tvDisplayA.setText("0");
        tvDisplayB.setText("0");
        tvResult.setText("0");
        updateFocus();
    }

    /** Очищает только активное поле */
    private void clearCurrent() {
        if (editingA) {
            inputA.setLength(0);
            hasDecimalA = false;
            tvDisplayA.setText("0");
        } else {
            inputB.setLength(0);
            hasDecimalB = false;
            tvDisplayB.setText("0");
        }
    }

    /** Обновляет отображение полей при запуске */
    private void updateDisplay() {
        tvDisplayA.setText(inputA.length() > 0 ? inputA : "0");
        tvDisplayB.setText(inputB.length() > 0 ? inputB : "0");
        updateFocus();
    }

    /** Конвертирует строку с запятой в double */
    private double toDouble(String s) {
        return Double.parseDouble(s.replace(",", "."));
    }

    /** Форматирует результат: целые без дробной части, дробные — до 8 знаков */
    private String format(double v) {
        if (Double.isNaN(v) || Double.isInfinite(v)) return "Ошибка";
        if (v == Math.floor(v) && !Double.isInfinite(v) && Math.abs(v) < 1e12)
            return String.valueOf((long) v);
        String s = String.format("%.8f", v).replace(".", ",");
        s = s.replaceAll("0+$", "");
        if (s.endsWith(",")) s = s.substring(0, s.length() - 1);
        return s;
    }

    /** Отображает диалоговое окно с сообщением об ошибке */
    private void showError(String msg) {
        new AlertDialog.Builder(this)
                .setTitle("Ошибка!")
                .setMessage(msg)
                .setCancelable(false)
                .setPositiveButton("ОК", (d, w) -> d.dismiss())
                .show();
    }

    /** Проверяет разрешение экрана устройства (минимум 1080×1920) */
    private void checkScreenResolution() {
        DisplayMetrics dm = getResources().getDisplayMetrics();
        // Минимальное требование: разрешение не ниже 720x1280 (HD)
        // На физическом устройстве порог: 1080x1920 (Full HD)
        boolean ok = (dm.heightPixels >= 1280 && dm.widthPixels >= 720) ||
                     (dm.heightPixels >= 720 && dm.widthPixels >= 1280);
        if (!ok) {
            new AlertDialog.Builder(this)
                    .setTitle("Ошибка!")
                    .setMessage("Несовместимое устройство!\nТребуется разрешение не менее 720×1280 пикселей.")
                    .setCancelable(false)
                    .setNegativeButton("Выход", (d, w) -> {
                        android.os.Process.killProcess(android.os.Process.myPid());
                        System.exit(1);
                    })
                    .show();
        }
    }
}
