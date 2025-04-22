package edu.sjsu.android.project4zaybasyed;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import androidx.annotation.Nullable;

public class LocationsDB extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "LocationsDatabase";
    private static final int VERSION = 1;
    public static final String TABLE_NAME = "Locations";

    protected static final String ID = "_id";
    protected static final String LAT = "latitude";
    protected static final String LONG = "longitude";
    protected static final String ZOOM = "zoom_level";

    private static final String CREATE_TABLE = String.format(
            "CREATE TABLE %s (" +
                    "%s INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "%s DOUBLE NOT NULL, " +
                    "%s DOUBLE NOT NULL, " +
                    "%s FLOAT NOT NULL)",
            TABLE_NAME, ID, LAT, LONG, ZOOM
    );

    public LocationsDB(@Nullable Context context) {
        super(context, DATABASE_NAME, null, VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase sqLiteDatabase) {
        sqLiteDatabase.execSQL(CREATE_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase sqLiteDatabase, int i, int i1) {
        sqLiteDatabase.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
        onCreate(sqLiteDatabase);
    }

    public long insert(ContentValues values) {
        return getWritableDatabase().insert(TABLE_NAME, null, values);
    }

    public int deleteAll() {
        return getWritableDatabase().delete(TABLE_NAME, null, null);
    }

    public Cursor getAll() {
        return getReadableDatabase().query(TABLE_NAME, null, null, null, null, null, null);
    }
}
