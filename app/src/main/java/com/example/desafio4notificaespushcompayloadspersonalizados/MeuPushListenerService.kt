package com.example.desafio4notificaespushcompayloadspersonalizados

import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import kotlin.random.Random

class MeuPushListenerService : FirebaseMessagingService() {

    // Invocado quando o FCM gera ou renova o Token único deste aparelho
    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.i("FCM_TOKEN", "Token exclusivo do dispositivo: $token")
        // Em produção, envie este token para a API do seu servidor backend
    }

    // Invocado quando uma mensagem Push chega ao dispositivo
    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)

        // 1. Verifica se há dados personalizados (Data Payload)
        if (remoteMessage.data.isNotEmpty()) {
            val pedidoId = remoteMessage.data["pedido_id"]
            val status = remoteMessage.data["status"]
            Log.d("FCM_PUSH", "Payload recebido -> Pedido: $pedidoId | Status: $status")
        }

        // 2. Extrai título e corpo
        val titulo = remoteMessage.notification?.title
            ?: remoteMessage.data["titulo"]
            ?: "Nova Atualização"
        val mensagem = remoteMessage.notification?.body
            ?: remoteMessage.data["mensagem"]
            ?: "Você recebeu uma mensagem."

        exibirNotificacaoVisual(titulo, mensagem)
    }

    private fun exibirNotificacaoVisual(titulo: String, corpo: String) {
        val channelId = "canal_alertas_push"
        val notificationManager = getSystemService(NotificationManager::class.java)

        // Criação obrigatória do Notification Channel (Android 8.0+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val canal = NotificationChannel(
                channelId,
                "Alertas e Atualizações Push",
                NotificationManager.IMPORTANCE_HIGH // Exibe banner suspenso (Heads up)
            )
            notificationManager.createNotificationChannel(canal)
        }

        // Construindo a notificação (Completando o que faltava na apostila)
        val builder = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_info) // Ícone padrão do Android
            .setContentTitle(titulo)
            .setContentText(corpo)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true) // Some quando o usuário clica

        // Exibe a notificação. O Random garante um ID único para cada notificação.
        notificationManager.notify(Random.nextInt(), builder.build())
    }
}