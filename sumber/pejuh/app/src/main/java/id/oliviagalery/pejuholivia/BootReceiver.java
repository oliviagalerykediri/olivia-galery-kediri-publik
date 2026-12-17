package id.oliviagalery.pejuholivia;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.provider.Settings;

public class BootReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        boolean aktif = context.getSharedPreferences("pejuh", Context.MODE_PRIVATE)
                .getBoolean("aktif", false);
        if (aktif && Settings.canDrawOverlays(context)) {
            Intent i = new Intent(context, OverlayService.class);
            if (Build.VERSION.SDK_INT >= 26) context.startForegroundService(i);
            else context.startService(i);
        }
    }
}
