package ma.emsi.objetsperduscampus;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class AnnoncesActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_annonces);

        ListView listeAnnonces = findViewById(R.id.listeAnnonces);

        ArrayList<String> annonces = new ArrayList<>();
        annonces.add("PERDU — Clés avec porte-clés bleu\nTrouvées près de la bibliothèque — 04/12");
        annonces.add("TROUVÉ — Carte étudiante\nTrouvée dans le bâtiment A — 03/12");
        annonces.add("PERDU — Écouteurs blancs\nVus à la cafétéria — 02/12");

        ArrayAdapter<String> adaptateur = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                annonces
        );

        listeAnnonces.setAdapter(adaptateur);
    }
}