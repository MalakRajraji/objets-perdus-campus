package ma.emsi.objetsperduscampus;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Button btnVoirAnnonces = findViewById(R.id.btnVoirAnnonces);
        Button btnDeclarerObjet = findViewById(R.id.btnDeclarerObjet);

        btnVoirAnnonces.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AnnoncesActivity.class);
            startActivity(intent);
        });

        btnDeclarerObjet.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, FormulaireActivity.class);
            startActivity(intent);
        });
    }
}