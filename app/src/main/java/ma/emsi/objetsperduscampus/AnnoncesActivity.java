package ma.emsi.objetsperduscampus;

import android.content.DialogInterface;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.ArrayList;

public class AnnoncesActivity extends AppCompatActivity {
    private AnnonceDbHelper base;
    private ListView liste;
    private ProgressBar progress;
    private TextView texteEtat;
    private ArrayAdapter<String> adaptateur;
    private final ArrayList<String> lignes = new ArrayList<>();
    private final ArrayList<Long> ids = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_annonces);
        base = new AnnonceDbHelper(this);
        liste = findViewById(R.id.listeAnnonces);
        progress = findViewById(R.id.progressChargement);
        texteEtat = findViewById(R.id.texteEtat);
        Button btnAjouter = findViewById(R.id.btnNouvelleAnnonce);
        Button btnApi = findViewById(R.id.btnApi);
        Button btnMenu = findViewById(R.id.btnMenu);

        adaptateur = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, lignes);
        liste.setAdapter(adaptateur);
        btnAjouter.setOnClickListener(v -> startActivity(
                new Intent(this, FormulaireActivity.class)));
        btnApi.setOnClickListener(v -> demanderLieu());
        btnMenu.setOnClickListener(this::afficherMenu);
        liste.setOnItemClickListener((parent, view, position, rowId) -> afficherActions(position));
        rechargerAnnonces();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (liste != null) rechargerAnnonces();
    }

    private void rechargerAnnonces() {
        lignes.clear();
        ids.clear();
        try (Cursor cursor = base.toutesLesAnnonces()) {
            while (cursor.moveToNext()) {
                long id = cursor.getLong(cursor.getColumnIndexOrThrow(AnnonceDbHelper.COL_ID));
                String type = cursor.getString(cursor.getColumnIndexOrThrow(AnnonceDbHelper.COL_TYPE));
                String titre = cursor.getString(cursor.getColumnIndexOrThrow(AnnonceDbHelper.COL_TITRE));
                String description = cursor.getString(cursor.getColumnIndexOrThrow(AnnonceDbHelper.COL_DESCRIPTION));
                String lieu = cursor.getString(cursor.getColumnIndexOrThrow(AnnonceDbHelper.COL_LIEU));
                ids.add(id);
                lignes.add(type.toUpperCase() + " — " + titre + "\n" + description + "\nLieu : " + lieu);
            }
        }
        if (adaptateur != null) adaptateur.notifyDataSetChanged();
        texteEtat.setText(lignes.isEmpty()
                ? "Aucune annonce pour le moment. Appuie sur Ajouter pour en publier une."
                : "Appuie sur une annonce pour la modifier, la supprimer ou la partager.");
    }

    private void afficherActions(int position) {
        long id = ids.get(position);
        String[] options = id == -1
                ? new String[]{"Voir"}
                : new String[]{"Voir", "Modifier", "Supprimer", "Partager"};
        new AlertDialog.Builder(this)
                .setTitle("Annonce")
                .setItems(options, (dialog, which) -> {
                    String action = options[which];
                    if ("Modifier".equals(action)) {
                        Intent intent = new Intent(this, FormulaireActivity.class);
                        intent.putExtra("annonce_id", id);
                        startActivity(intent);
                    } else if ("Supprimer".equals(action)) {
                        confirmerSuppression(id);
                    } else if ("Partager".equals(action)) {
                        partager(lignes.get(position));
                    } else {
                        voirAnnonce(id, lignes.get(position));
                    }
                }).show();
    }

    private void voirAnnonce(long id, String texte) {
        AlertDialog.Builder dialogue = new AlertDialog.Builder(this)
                .setTitle("Détail de l’annonce").setMessage(texte)
                .setPositiveButton("Fermer", null);
        if (id > 0) {
            try (Cursor cursor = base.obtenir(id)) {
                if (cursor.moveToFirst()) {
                    byte[] photo = cursor.getBlob(cursor.getColumnIndexOrThrow(AnnonceDbHelper.COL_PHOTO));
                    if (photo != null && photo.length > 0) {
                        ImageView image = new ImageView(this);
                        image.setAdjustViewBounds(true);
                        image.setImageBitmap(BitmapFactory.decodeByteArray(photo, 0, photo.length));
                        image.setContentDescription("Photo de l’objet");
                        dialogue.setView(image);
                    }
                }
            }
        }
        dialogue.show();
    }

    private void confirmerSuppression(long id) {
        new AlertDialog.Builder(this)
                .setTitle("Supprimer l’annonce ?")
                .setMessage("Cette action est définitive.")
                .setNegativeButton("Annuler", null)
                .setPositiveButton("Supprimer", (dialog, which) -> {
                    base.supprimer(id);
                    rechargerAnnonces();
                    Toast.makeText(this, "Annonce supprimée", Toast.LENGTH_SHORT).show();
                }).show();
    }

    private void partager(String texte) {
        Intent partage = new Intent(Intent.ACTION_SEND);
        partage.setType("text/plain");
        partage.putExtra(Intent.EXTRA_TEXT, texte);
        startActivity(Intent.createChooser(partage, "Partager l’annonce"));
    }

    private void afficherMenu(View ancre) {
        PopupMenu menu = new PopupMenu(this, ancre);
        menu.getMenu().add("Actualiser");
        menu.getMenu().add("Partager l’application");
        menu.getMenu().add("À propos");
        menu.setOnMenuItemClickListener(item -> {
            CharSequence titre = item.getTitle();
            if ("Actualiser".contentEquals(titre)) {
                rechargerAnnonces();
            } else if ("Partager l’application".contentEquals(titre)) {
                partager("Application Campus — objets perdus et trouvés");
            } else if ("À propos".contentEquals(titre)) {
                new AlertDialog.Builder(this).setTitle("Campus objets")
                        .setMessage("Application de gestion des objets perdus et trouvés sur le campus.")
                        .setPositiveButton("OK", null).show();
            }
            return true;
        });
        menu.show();
    }

    private void demanderLieu() {
        EditText saisie = new EditText(this);
        saisie.setSingleLine(true);
        saisie.setHint("Ex. bibliothèque Casablanca");
        new AlertDialog.Builder(this).setTitle("Chercher un lieu")
                .setMessage("Recherche dans OpenStreetMap. Indique une ville pour préciser.")
                .setView(saisie).setNegativeButton("Annuler", null)
                .setPositiveButton("Chercher", (dialog, which) -> {
                    String recherche = saisie.getText().toString().trim();
                    if (!recherche.isEmpty()) chargerDepuisApi(recherche);
                }).show();
    }

    private void chargerDepuisApi(String recherche) {
        progress.setVisibility(ProgressBar.VISIBLE);
        new Thread(() -> {
            HttpURLConnection connexion = null;
            try {
                URL url = new URL("https://nominatim.openstreetmap.org/search?format=jsonv2&limit=5&q="
                        + URLEncoder.encode(recherche, "UTF-8"));
                connexion = (HttpURLConnection) url.openConnection();
                connexion.setRequestMethod("GET");
                connexion.setRequestProperty("User-Agent", "ObjetsPerdusCampus/1.0 (Android; student project)");
                connexion.setConnectTimeout(10000);
                connexion.setReadTimeout(10000);
                if (connexion.getResponseCode() != HttpURLConnection.HTTP_OK) {
                    throw new Exception("Réponse HTTP " + connexion.getResponseCode());
                }
                StringBuilder json = new StringBuilder();
                try (BufferedReader reader = new BufferedReader(
                        new InputStreamReader(connexion.getInputStream()))) {
                    String ligne;
                    while ((ligne = reader.readLine()) != null) json.append(ligne);
                }
                JSONArray tableau = new JSONArray(json.toString());
                ArrayList<String> distant = new ArrayList<>();
                for (int i = 0; i < tableau.length(); i++) {
                    JSONObject objet = tableau.getJSONObject(i);
                    distant.add(objet.optString("display_name"));
                }
                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) return;
                    progress.setVisibility(ProgressBar.GONE);
                    if (distant.isEmpty()) {
                        Toast.makeText(this, "Aucun lieu trouvé", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    new AlertDialog.Builder(this).setTitle("Lieux · © OpenStreetMap contributors")
                            .setItems(distant.toArray(new String[0]), (dialog, which) -> {
                                Intent intent = new Intent(this, FormulaireActivity.class);
                                intent.putExtra("lieu_suggere", distant.get(which));
                                startActivity(intent);
                            }).setNegativeButton("Fermer", null).show();
                });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    progress.setVisibility(ProgressBar.GONE);
                    if (!isFinishing() && !isDestroyed())
                        Toast.makeText(this, "Recherche indisponible. Vérifie la connexion.", Toast.LENGTH_LONG).show();
                });
            } finally {
                if (connexion != null) connexion.disconnect();
            }
        }).start();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        menu.add("Actualiser").setShowAsAction(MenuItem.SHOW_AS_ACTION_NEVER);
        menu.add("Partager l’application").setShowAsAction(MenuItem.SHOW_AS_ACTION_NEVER);
        menu.add("À propos").setShowAsAction(MenuItem.SHOW_AS_ACTION_NEVER);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if ("Actualiser".contentEquals(item.getTitle())) {
            rechargerAnnonces();
            return true;
        }
        if ("Partager l’application".contentEquals(item.getTitle())) {
            partager("Application Campus — objets perdus et trouvés");
            return true;
        }
        if ("À propos".contentEquals(item.getTitle())) {
            new AlertDialog.Builder(this).setTitle("Campus objets")
                    .setMessage("Application de gestion des objets perdus et trouvés sur le campus.")
                    .setPositiveButton("OK", null).show();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
