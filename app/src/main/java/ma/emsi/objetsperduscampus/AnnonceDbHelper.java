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

    public AnnonceDbHelper(Context context) {
        super(context, DB_NAME, null, 1);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_TYPE + " TEXT NOT NULL, " +
                COL_TITRE + " TEXT NOT NULL, " +
                COL_DESCRIPTION + " TEXT NOT NULL, " +
                COL_LIEU + " TEXT NOT NULL)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE);
        onCreate(db);
    }

    public long ajouter(String type, String titre, String description, String lieu) {
        ContentValues values = new ContentValues();
        values.put(COL_TYPE, type);
        values.put(COL_TITRE, titre);
        values.put(COL_DESCRIPTION, description);
        values.put(COL_LIEU, lieu);
        return getWritableDatabase().insert(TABLE, null, values);
    }

    public int modifier(long id, String type, String titre, String description, String lieu) {
        ContentValues values = new ContentValues();
        values.put(COL_TYPE, type);
        values.put(COL_TITRE, titre);
        values.put(COL_DESCRIPTION, description);
        values.put(COL_LIEU, lieu);
        return getWritableDatabase().update(TABLE, values, COL_ID + "=?",
                new String[]{String.valueOf(id)});
    }

    public int supprimer(long id) {
        return getWritableDatabase().delete(TABLE, COL_ID + "=?",
                new String[]{String.valueOf(id)});
    }

    public Cursor toutesLesAnnonces() {
        return getReadableDatabase().query(TABLE, null, null, null, null, null,
                COL_ID + " DESC");
    }

    public Cursor obtenir(long id) {
        return getReadableDatabase().query(TABLE, null, COL_ID + "=?",
                new String[]{String.valueOf(id)}, null, null, null);
    }
}
