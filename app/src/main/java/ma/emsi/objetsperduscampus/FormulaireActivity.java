package ma.emsi.objetsperduscampus;

import android.content.Intent;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import java.io.ByteArrayOutputStream;

public class FormulaireActivity extends AppCompatActivity {
    private EditText editTitre, editDescription, editLieu;
    private Spinner spinnerType;
    private ImageView previewPhoto;
    private AnnonceDbHelper base;
    private long annonceId = -1;
    private byte[] photo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_formulaire);

        editTitre = findViewById(R.id.editTitre);
        editDescription = findViewById(R.id.editDescription);
        editLieu = findViewById(R.id.editLieu);
        spinnerType = findViewById(R.id.spinnerType);
        previewPhoto = findViewById(R.id.previewPhoto);
        Button btnEnregistrer = findViewById(R.id.btnEnregistrer);
        Button btnPhoto = findViewById(R.id.btnPhoto);
        base = new AnnonceDbHelper(this);

        String[] types = {"Perdu", "Trouvé"};
        ArrayAdapter<String> choixTypes = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, types);
        choixTypes.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerType.setAdapter(choixTypes);

        annonceId = getIntent().getLongExtra("annonce_id", -1);
        if (annonceId != -1) {
            chargerAnnonceAModifier();
            btnEnregistrer.setText("Enregistrer les modifications");
        } else if (savedInstanceState == null) {
            editLieu.setText(getIntent().getStringExtra("lieu_suggere"));
        }
        if (savedInstanceState != null && savedInstanceState.containsKey("photo")) {
            photo = savedInstanceState.getByteArray("photo");
            afficherPhoto();
        }

        btnPhoto.setOnClickListener(v -> ouvrirCamera());
        btnEnregistrer.setOnClickListener(v -> enregistrerAnnonce());
    }

    private void chargerAnnonceAModifier() {
        try (Cursor cursor = base.obtenir(annonceId)) {
            if (cursor.moveToFirst()) {
                editTitre.setText(cursor.getString(cursor.getColumnIndexOrThrow(AnnonceDbHelper.COL_TITRE)));
                editDescription.setText(cursor.getString(cursor.getColumnIndexOrThrow(AnnonceDbHelper.COL_DESCRIPTION)));
                editLieu.setText(cursor.getString(cursor.getColumnIndexOrThrow(AnnonceDbHelper.COL_LIEU)));
                String type = cursor.getString(cursor.getColumnIndexOrThrow(AnnonceDbHelper.COL_TYPE));
                spinnerType.setSelection("Trouvé".equals(type) ? 1 : 0);
                photo = cursor.getBlob(cursor.getColumnIndexOrThrow(AnnonceDbHelper.COL_PHOTO));
                afficherPhoto();
            }
        }
    }

    private void afficherPhoto() {
        if (photo != null && photo.length > 0) {
            previewPhoto.setImageBitmap(BitmapFactory.decodeByteArray(photo, 0, photo.length));
            previewPhoto.setVisibility(ImageView.VISIBLE);
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle state) {
        super.onSaveInstanceState(state);
        if (photo != null) state.putByteArray("photo", photo);
    }

    private void ouvrirCamera() {
        Intent camera = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        if (camera.resolveActivity(getPackageManager()) != null) {
            startActivityForResult(camera, 42);
        } else {
            Toast.makeText(this, "Aucune application caméra disponible", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 42 && resultCode == RESULT_OK && data != null && data.getExtras() != null) {
            Object image = data.getExtras().get("data");
            if (image instanceof android.graphics.Bitmap) {
                ByteArrayOutputStream sortie = new ByteArrayOutputStream();
                ((Bitmap) image).compress(Bitmap.CompressFormat.JPEG, 85, sortie);
                photo = sortie.toByteArray();
                afficherPhoto();
            }
        }
    }

    private void enregistrerAnnonce() {
        String titre = editTitre.getText().toString().trim();
        String description = editDescription.getText().toString().trim();
        String lieu = editLieu.getText().toString().trim();
        if (titre.isEmpty() || description.isEmpty() || lieu.isEmpty()) {
            Toast.makeText(this, "Remplis tous les champs", Toast.LENGTH_SHORT).show();
            return;
        }

        String type = spinnerType.getSelectedItem().toString();
        long resultat = annonceId == -1
                ? base.ajouter(type, titre, description, lieu, photo)
                : base.modifier(annonceId, type, titre, description, lieu, photo);

        if (resultat != -1 && resultat != 0) {
            Intent notification = new Intent(AnnonceReceiver.ACTION_ANNONCE_MODIFIEE);
            notification.setPackage(getPackageName());
            sendBroadcast(notification);
            Toast.makeText(this, annonceId == -1 ? "Annonce enregistrée" : "Annonce modifiée",
                    Toast.LENGTH_SHORT).show();
            setResult(RESULT_OK);
            finish();
        } else {
            Toast.makeText(this, "Erreur lors de l'enregistrement", Toast.LENGTH_SHORT).show();
        }
    }
}
