package com.example.calculator;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

/**
 * Вспомогательный класс для работы с базой данных SQLite.
 * Хранит координаты точек графика синусоиды.
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME    = "sinusoid.db";
    private static final int    DB_VERSION = 1;
    private static final String TABLE      = "sinusoid_points";

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE +
                   " (id INTEGER PRIMARY KEY AUTOINCREMENT, x REAL, y REAL)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE);
        onCreate(db);
    }

    /** Удалить все точки из таблицы */
    public void clearPoints() {
        getWritableDatabase().delete(TABLE, null, null);
    }

    /**
     * Сохранить список точек (x, y) в БД одной транзакцией.
     * @param points список пар {x_math, y_math}
     */
    public void insertPoints(List<double[]> points) {
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            ContentValues cv = new ContentValues(2);
            for (double[] pt : points) {
                cv.put("x", pt[0]);
                cv.put("y", pt[1]);
                db.insert(TABLE, null, cv);
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    /**
     * Найти локальные экстремумы: точки, где y больше или меньше обоих соседей.
     * @return список пар {x_math, y_math}
     */
    public List<double[]> findExtrema() {
        List<double[]> result = new ArrayList<>();

        Cursor cursor = getReadableDatabase().rawQuery(
                "SELECT x, y FROM " + TABLE + " ORDER BY id", null);

        List<Double> xs = new ArrayList<>(cursor.getCount());
        List<Double> ys = new ArrayList<>(cursor.getCount());

        while (cursor.moveToNext()) {
            xs.add(cursor.getDouble(0));
            ys.add(cursor.getDouble(1));
        }
        cursor.close();

        for (int i = 1; i < ys.size() - 1; i++) {
            double prev = ys.get(i - 1);
            double curr = ys.get(i);
            double next = ys.get(i + 1);
            if ((curr > prev && curr > next) || (curr < prev && curr < next)) {
                result.add(new double[]{xs.get(i), ys.get(i)});
            }
        }

        return result;
    }
}
