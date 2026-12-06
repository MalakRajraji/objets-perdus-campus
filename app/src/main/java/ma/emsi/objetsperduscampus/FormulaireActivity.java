package ma.emsi.objetsperduscampus;

import android.content.ContentValues;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class FormulaireActivity extends AppCompatActivity {

    private EditText editTitre, editDescription, editLieu;
    private Spinner spinnerType;
    private SQLiteOpenHelper base;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_formulaire);

        editTitre = findViewById(R.id.editTitre);
        editDescription = findViewById(R.id.editDescription);
        editLieu = findViewById(R.id.editLieu);
        spinnerType = findViewById(R.id.spinnerType);
        Button btnEnregistrer = findViewById(R.id.btnEnregistrer);

        String[] types = {"Perdu", "Trouvé"};
        ArrayAdapter<String> choixTypes = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, types);
        choixTypes.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerType.setAdapter(choixTypes);

        base = new SQLiteOpenHelper(this, "objets_campus.db", null, 1) {
            @Override
            public void onCreate(SQLiteDatabase db) {
                db.execSQL("CREATE TABLE annonces (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "type TEXT, titre TEXT, description TEXT, lieu TEXT)");
            }

            @Override
            public void onUpgrade(SQLiteDatabase db, int ancienneVersion, int nouvelleVersion) {
                db.execSQL("DROP TABLE IF EXISTS annonces");
                onCreate(db);
            }
        };

        btnEnregistrer.setOnClickListener(v -> enregistrerAnnonce());
    }

    private void enregistrerAnnonce() {
        String titre = editTitre.getText().toString().trim();
        String description = editDescription.getText().toString().trim();
        String lieu = editLieu.getText().toString().trim();

        if (titre.isEmpty() || description.isEmpty() || lieu.isEmpty()) {
            Toast.makeText(this, "Remplis tous les champs", Toast.LENGTH_SHORT).show();
            return;
        }

        ContentValues valeurs = new ContentValues();
        valeurs.put("type", spinnerType.getSelectedItem().toString());
        valeurs.put("titre", titre);
        valeurs.put("description", description);
        valeurs.put("lieu", lieu);

        long resultat = base.getWritableDatabase().insert("annonces", null, valeurs);

        if (resultat != -1) {
            Toast.makeText(this, "Annonce enregistrée", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Erreur lors de l'enregistrement", Toast.LENGTH_SHORT).show();
        }
    }
}