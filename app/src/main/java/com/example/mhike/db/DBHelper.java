package com.example.mhike.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.mhike.model.Hike;
import com.example.mhike.model.Observation;

import java.util.ArrayList;
import java.util.List;

public class DBHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "mhike.db";
    private static final int DATABASE_VERSION = 1;

    // Hike table
    public static final String TABLE_HIKE = "Hike";
    public static final String COL_HIKE_ID = "id";
    public static final String COL_HIKE_NAME = "name";
    public static final String COL_HIKE_LOCATION = "location";
    public static final String COL_HIKE_DATE = "date";
    public static final String COL_HIKE_PARKING = "parking";
    public static final String COL_HIKE_LENGTH = "length";
    public static final String COL_HIKE_DIFFICULTY = "difficulty";
    public static final String COL_HIKE_DESCRIPTION = "description";
    public static final String COL_HIKE_WEATHER = "weather";
    public static final String COL_HIKE_GROUP_SIZE = "groupSize";


    // Observation table
    public static final String TABLE_OBSERVATION = "Observation";
    public static final String COL_OB_ID = "id";
    public static final String COL_OB_HIKE_ID = "hikeId";
    public static final String COL_OB_TEXT = "observationText";
    public static final String COL_OB_TIME = "time";
    public static final String COL_OB_COMMENTS = "comments";

    public DBHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createHikeTable = "CREATE TABLE " + TABLE_HIKE + " (" +
                COL_HIKE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_HIKE_NAME + " TEXT NOT NULL, " +
                COL_HIKE_LOCATION + " TEXT NOT NULL, " +
                COL_HIKE_DATE + " TEXT NOT NULL, " +
                COL_HIKE_PARKING + " TEXT NOT NULL, " +
                COL_HIKE_LENGTH + " REAL NOT NULL, " +
                COL_HIKE_DIFFICULTY + " TEXT NOT NULL, " +
                COL_HIKE_DESCRIPTION + " TEXT, " +
                COL_HIKE_WEATHER + " TEXT, " +
                COL_HIKE_GROUP_SIZE + " INTEGER" +
                ");";

        String createObservationTable = "CREATE TABLE " + TABLE_OBSERVATION + " (" +
                COL_OB_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_OB_HIKE_ID + " INTEGER NOT NULL, " +
                COL_OB_TEXT + " TEXT NOT NULL, " +
                COL_OB_TIME + " TEXT NOT NULL, " +
                COL_OB_COMMENTS + " TEXT" +
                ");";

        db.execSQL(createHikeTable);
        db.execSQL(createObservationTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_OBSERVATION);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_HIKE);
        onCreate(db);
    }

    // ====== CRUD Hike ======

    public long addHike(Hike hike) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_HIKE_NAME, hike.getName());
        values.put(COL_HIKE_LOCATION, hike.getLocation());
        values.put(COL_HIKE_DATE, hike.getDate());
        values.put(COL_HIKE_PARKING, hike.getParking());
        values.put(COL_HIKE_LENGTH, hike.getLength());
        values.put(COL_HIKE_DIFFICULTY, hike.getDifficulty());
        values.put(COL_HIKE_DESCRIPTION, hike.getDescription());
        values.put(COL_HIKE_WEATHER, hike.getWeather());
        if (hike.getGroupSize() != null) {
            values.put(COL_HIKE_GROUP_SIZE, hike.getGroupSize());
        } else {
            values.putNull(COL_HIKE_GROUP_SIZE);
        }

        long id = db.insert(TABLE_HIKE, null, values);
        db.close();
        return id;
    }

    public List<Hike> getAllHikes() {
        List<Hike> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.query(TABLE_HIKE, null,
                null, null, null, null,
                COL_HIKE_DATE + " DESC");

        if (c != null) {
            while (c.moveToNext()) {
                Hike h = new Hike();
                h.setId(c.getLong(c.getColumnIndexOrThrow(COL_HIKE_ID)));
                h.setName(c.getString(c.getColumnIndexOrThrow(COL_HIKE_NAME)));
                h.setLocation(c.getString(c.getColumnIndexOrThrow(COL_HIKE_LOCATION)));
                h.setDate(c.getString(c.getColumnIndexOrThrow(COL_HIKE_DATE)));
                h.setParking(c.getString(c.getColumnIndexOrThrow(COL_HIKE_PARKING)));
                h.setLength(c.getDouble(c.getColumnIndexOrThrow(COL_HIKE_LENGTH)));
                h.setDifficulty(c.getString(c.getColumnIndexOrThrow(COL_HIKE_DIFFICULTY)));
                h.setDescription(c.getString(c.getColumnIndexOrThrow(COL_HIKE_DESCRIPTION)));
                h.setWeather(c.getString(c.getColumnIndexOrThrow(COL_HIKE_WEATHER)));
                int idxGroup = c.getColumnIndexOrThrow(COL_HIKE_GROUP_SIZE);
                if (!c.isNull(idxGroup)) {
                    h.setGroupSize(c.getInt(idxGroup));
                }
                list.add(h);
            }
            c.close();
        }
        db.close();
        return list;
    }

    public Hike getHikeById(long id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Hike h = null;
        Cursor c = db.query(TABLE_HIKE, null,
                COL_HIKE_ID + "=?",
                new String[]{String.valueOf(id)},
                null, null, null);

        if (c != null) {
            if (c.moveToFirst()) {
                h = new Hike();
                h.setId(c.getLong(c.getColumnIndexOrThrow(COL_HIKE_ID)));
                h.setName(c.getString(c.getColumnIndexOrThrow(COL_HIKE_NAME)));
                h.setLocation(c.getString(c.getColumnIndexOrThrow(COL_HIKE_LOCATION)));
                h.setDate(c.getString(c.getColumnIndexOrThrow(COL_HIKE_DATE)));
                h.setParking(c.getString(c.getColumnIndexOrThrow(COL_HIKE_PARKING)));
                h.setLength(c.getDouble(c.getColumnIndexOrThrow(COL_HIKE_LENGTH)));
                h.setDifficulty(c.getString(c.getColumnIndexOrThrow(COL_HIKE_DIFFICULTY)));
                h.setDescription(c.getString(c.getColumnIndexOrThrow(COL_HIKE_DESCRIPTION)));
                h.setWeather(c.getString(c.getColumnIndexOrThrow(COL_HIKE_WEATHER)));
                int idxGroup = c.getColumnIndexOrThrow(COL_HIKE_GROUP_SIZE);
                if (!c.isNull(idxGroup)) {
                    h.setGroupSize(c.getInt(idxGroup));
                }
            }
            c.close();
        }
        db.close();
        return h;
    }


    public int updateHike(Hike hike) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_HIKE_NAME, hike.getName());
        values.put(COL_HIKE_LOCATION, hike.getLocation());
        values.put(COL_HIKE_DATE, hike.getDate());
        values.put(COL_HIKE_PARKING, hike.getParking());
        values.put(COL_HIKE_LENGTH, hike.getLength());
        values.put(COL_HIKE_DIFFICULTY, hike.getDifficulty());
        values.put(COL_HIKE_DESCRIPTION, hike.getDescription());
        values.put(COL_HIKE_WEATHER, hike.getWeather());
        if (hike.getGroupSize() != null) {
            values.put(COL_HIKE_GROUP_SIZE, hike.getGroupSize());
        } else {
            values.putNull(COL_HIKE_GROUP_SIZE);
        }

        int rows = db.update(TABLE_HIKE, values,
                COL_HIKE_ID + "=?",
                new String[]{String.valueOf(hike.getId())});
        db.close();
        return rows;
    }

    public int deleteHike(long id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = db.delete(TABLE_HIKE,
                COL_HIKE_ID + "=?",
                new String[]{String.valueOf(id)});
        db.close();
        return rows;
    }

    public void deleteAllHikes() {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_HIKE, null, null);
        db.close();
    }

    // ====== CRUD Observation ======

    public long addObservation(Observation ob) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put(COL_OB_HIKE_ID, ob.getHikeId());
        v.put(COL_OB_TEXT, ob.getObservationText());
        v.put(COL_OB_TIME, ob.getTime());
        v.put(COL_OB_COMMENTS, ob.getComments());
        long id = db.insert(TABLE_OBSERVATION, null, v);
        db.close();
        return id;
    }

    public List<Observation> getObservationsForHike(long hikeId) {
        List<Observation> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.query(TABLE_OBSERVATION, null,
                COL_OB_HIKE_ID + "=?",
                new String[]{String.valueOf(hikeId)},
                null, null,
                COL_OB_TIME + " DESC");

        if (c != null) {
            while (c.moveToNext()) {
                Observation o = new Observation();
                o.setId(c.getLong(c.getColumnIndexOrThrow(COL_OB_ID)));
                o.setHikeId(c.getLong(c.getColumnIndexOrThrow(COL_OB_HIKE_ID)));
                o.setObservationText(c.getString(c.getColumnIndexOrThrow(COL_OB_TEXT)));
                o.setTime(c.getString(c.getColumnIndexOrThrow(COL_OB_TIME)));
                o.setComments(c.getString(c.getColumnIndexOrThrow(COL_OB_COMMENTS)));
                list.add(o);
            }
            c.close();
        }
        db.close();
        return list;
    }

    public int updateObservation(Observation ob) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put(COL_OB_TEXT, ob.getObservationText());
        v.put(COL_OB_TIME, ob.getTime());
        v.put(COL_OB_COMMENTS, ob.getComments());
        int rows = db.update(TABLE_OBSERVATION, v,
                COL_OB_ID + "=?",
                new String[]{String.valueOf(ob.getId())});
        db.close();
        return rows;
    }

    public int deleteObservation(long id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = db.delete(TABLE_OBSERVATION,
                COL_OB_ID + "=?",
                new String[]{String.valueOf(id)});
        db.close();
        return rows;
    }
}
