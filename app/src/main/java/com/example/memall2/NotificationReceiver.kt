package com.example.memall2

import android.Manifest
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.memall2.MainActivity.Companion.CHANNEL_ID //CHANNEL_ID dalla tua MainActivity

class NotificationReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        //estrae i dati del film dall'Intent
        val filmTitle = intent.getStringExtra("filmTitle") ?: "Film Sconosciuto"
        val doveVederlo = intent.getStringExtra("doveVederlo") ?: "Sede Sconosciuta"
        val messaggio = intent.getStringExtra("messaggio") ?: "Il film è disponibile!"
        val notificationId = intent.getIntExtra("notificationId", 0) //recupera l'ID univoco

        //controlla il permesso POST_NOTIFICATIONS prima di mostrare la notifica
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ActivityCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                //errore
                return
            }
        }

        //prepara l'Intent per quando l'utente clicca sulla notifica
        val mainActivityIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent: PendingIntent = PendingIntent.getActivity(
            context,
            notificationId, //usa l'ID
            mainActivityIntent,
            PendingIntent.FLAG_IMMUTABLE
        )

        //costruisce la notifica
        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("Film disponibile!")
            .setContentText("$filmTitle è disponibile in: $doveVederlo. Messaggio: $messaggio")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent) //collega l'azione al click
            .setAutoCancel(true) //rimuove la notifica quando viene toccata

        //mostra la notifica
        with(NotificationManagerCompat.from(context)) {
            notify(notificationId, builder.build())
        }
    }
}