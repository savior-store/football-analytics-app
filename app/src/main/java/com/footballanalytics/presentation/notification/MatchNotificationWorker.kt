package com.footballanalytics.presentation.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.footballanalytics.BuildConfig
import com.footballanalytics.R
import com.footballanalytics.data.api.FootballDataApiService
import com.footballanalytics.data.model.footballdata.Match
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import retrofit2.converter.moshi.MoshiConverterFactory

class MatchNotificationWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    companion object {
        const val CHANNEL_ID = "match_notifications"
        const val WORK_NAME = "MatchNotificationWorker"
    }

    override suspend fun doWork(): Result {
        return try {
            val token = BuildConfig.FOOTBALL_DATA_API_KEY
            if (token.isBlank()) return Result.success()

            val api = Retrofit.Builder()
                .baseUrl(FootballDataApiService.BASE_URL)
                .client(OkHttpClient.Builder().build())
                .addConverterFactory(
                    MoshiConverterFactory.create(
                        Moshi.Builder().add(KotlinJsonAdapterFactory()).build()
                    )
                )
                .build()
                .create(FootballDataApiService::class.java)

            val response = api.getMatches(token, status = "LIVE", limit = 50)
            if (response.isSuccessful) {
                response.body()?.matches
                    ?.filter { it.status == "LIVE" || it.status == "IN_PLAY" }
                    ?.forEach { checkAndNotifyMatchEvents(it) }
            }
            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }

    private fun checkAndNotifyMatchEvents(match: Match) {
        val manager = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        createNotificationChannel(manager)

        val home = match.score.fullTime.home ?: 0
        val away = match.score.fullTime.away ?: 0

        val notification = NotificationCompat.Builder(applicationContext, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("مباراة مباشرة: ${match.homeTeam.name} ضد ${match.awayTeam.name}")
            .setContentText("النتيجة: $home - $away")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_EVENT)
            .setAutoCancel(true)
            .build()

        manager.notify(match.id, notification)
    }

    private fun createNotificationChannel(manager: NotificationManager) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "تنبيهات المباريات",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "إشعارات للأهداف والبطاقات وأحداث المباريات"
                enableVibration(true)
            }
            manager.createNotificationChannel(channel)
        }
    }
}
