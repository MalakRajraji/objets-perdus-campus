package ma.emsi.objetsperduscampus;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.widget.Toast;

public class AnnonceReceiver extends BroadcastReceiver {
    public static final String ACTION_ANNONCE_MODIFIEE =
            "ma.emsi.objetsperduscampus.ACTION_ANNONCE_MODIFIEE";

    @Override
    public void onReceive(Context context, Intent intent) {
        Toast.makeText(context, "La liste des annonces a été mise à jour", Toast.LENGTH_SHORT).show();
    }
}
