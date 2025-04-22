package edu.sjsu.android.project4zaybasyed;

import android.content.ContentProvider;
import android.content.ContentUris;
import android.content.ContentValues;
import android.content.Context;
import android.content.UriMatcher;
import android.database.Cursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;

public class LocationsProvider extends ContentProvider {
    public static final String AUTHORITY = "edu.sjsu.android.project4zaybasyed.provider";
    public static final Uri CONTENT_URI = Uri.parse("content://" + AUTHORITY + "/" + LocationsDB.TABLE_NAME);
    private LocationsDB db;

    @Override
    public boolean onCreate() {
        db = new LocationsDB(getContext());
        return true;
    }

    @Override
    public Uri insert(Uri uri, ContentValues values) {
        long rowID = db.getWritableDatabase().insert(LocationsDB.TABLE_NAME, "", values);
        if (rowID > 0) {
            Uri newUri = ContentUris.withAppendedId(CONTENT_URI, rowID);
            getContext().getContentResolver().notifyChange(newUri, null);
            return newUri;
        }
        throw new SQLException("Failed to insert row: " + uri);
    }

    @Override
    public int delete(Uri uri, String selection, String[] selectionArgs) {
        int count = db.getWritableDatabase().delete(LocationsDB.TABLE_NAME, null, null);
        getContext().getContentResolver().notifyChange(uri, null);
        return count;
    }

    @Override
    public Cursor query(Uri uri, String[] projection, String selection,
                        String[] selectionArgs, String sortOrder) {
        Cursor c = db.getReadableDatabase().query(LocationsDB.TABLE_NAME,
                projection, selection, selectionArgs, null, null, null);
        c.setNotificationUri(getContext().getContentResolver(), uri);
        return c;
    }

    @Override public String getType(Uri uri) { return null; }
    @Override public int update(Uri uri, ContentValues values, String selection, String[] selectionArgs) { return 0; }
}

