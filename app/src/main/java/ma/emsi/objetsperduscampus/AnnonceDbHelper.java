package ma.emsi.objetsperduscampus;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class AnnonceDbHelper extends SQLiteOpenHelper {
    public static final String DB_NAME = "objets_campus.db";
    public static final String TABLE = "annonces";
    public static final String COL_ID = "id";
    public static final String COL_TYPE = "type";
    public static final String COL_TITRE = "titre";
    public static final String COL_DESCRIPTION = "description";
    public static final String COL_LIEU = "lieu";
    public static final String COL_PHOTO = "photo";

    public AnnonceDbHelper(Context context) {
        super(context, DB_NAME, null, 2);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_TYPE + " TEXT NOT NULL, " +
                COL_TITRE + " TEXT NOT NULL, " +
                COL_DESCRIPTION + " TEXT NOT NULL, " +
                COL_LIEU + " TEXT NOT NULL, " + COL_PHOTO + " BLOB)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            db.execSQL("ALTER TABLE " + TABLE + " ADD COLUMN " + COL_PHOTO + " BLOB");
        }
    }

    public long ajouter(String type, String titre, String description, String lieu, byte[] photo) {
        ContentValues values = new ContentValues();
        values.put(COL_TYPE, type);
        values.put(COL_TITRE, titre);
        values.put(COL_DESCRIPTION, description);
        values.put(COL_LIEU, lieu);
        values.put(COL_PHOTO, photo);
        return getWritableDatabase().insert(TABLE, null, values);
    }

    public int modifier(long id, String type, String titre, String description, String lieu, byte[] photo) {
        ContentValues values = new ContentValues();
        values.put(COL_TYPE, type);
        values.put(COL_TITRE, titre);
        values.put(COL_DESCRIPTION, description);
        values.put(COL_LIEU, lieu);
        values.put(COL_PHOTO, photo);
        return getWritableDatabase().update(TABLE, values, COL_ID + "=?",
                new String[]{String.valueOf(id)});
    }

    public int supprimer(long id) {
        return getWritableDatabase().delete(TABLE, COL_ID + "=?",
                new String[]{String.valueOf(id)});
    }

    public Cursor toutesLesAnnonces() {
        return getReadableDatabase().query(TABLE, new String[]{COL_ID, COL_TYPE, COL_TITRE, COL_DESCRIPTION, COL_LIEU}, null, null, null, null,
                COL_ID + " DESC");
    }

    public Cursor obtenir(long id) {
        return getReadableDatabase().query(TABLE, null, COL_ID + "=?",
                new String[]{String.valueOf(id)}, null, null, null);
    }
}
