package com.footballanalytics.presentation.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.footballanalytics.R
import com.footballanalytics.data.api.FootballDataApiService
import com.footballanalytics.data.model.footballdata.Match
import com.footballanalytics.domain.model.MatchStatus
import kotlinx.coroutines.flow.collect
import javax.inject.Inject
import dagger.hilt.android.HiltWorker
import dagger.hilt.android.qualifiers.ApplicationContext

@HiltWorker
class MatchNotificationWorker @Inject constructor(
    @ApplicationContext context: Context,
    params: WorkerParameters,
    private val apiService: FootballDataApiService,
    private val authToken: String
) : CoroutineWorker(context, params) {

    companion object {
        const val CHANNEL_ID = "match_notifications"
        const val WORK_NAME = "MatchNotificationWorker"
    }

    override suspend fun doWork(): Result {
        return try {
            // Check for live matches and send notifications for important events
            val response = apiService.getMatches(authToken, status = "LIVE", limit = 50)
            
            if (response.isSuccessful && response.body()?.matches != null) {
                val liveMatches = response.body()!!.matches
                    .filter { it.status == "LIVE" || it.status == "IN_PLAY" }
                
                for (match in liveMatches) {
                    checkAndNotifyMatchEvents(match)
                }
            }
            
            Result.success()
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun checkAndNotifyMatchEvents(match: Match) {
        // In a real implementation, you would:
        // 1. Compare with previous state (stored in DataStore/Room)
        // 2. Detect events: goals, cards, half-time, full-time
        // 3. Send appropriate notifications
        
        // For now, just notify about live matches starting
        val notificationManager = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        createNotificationChannel(notificationManager)
        
        val notification = NotificationCompat.Builder(applicationContext, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("مباراة مباشرة: ${match.homeTeam.name} vs ${match.awayTeam.name}")
            .setContentText("النتيجة: ${match.score.fullTime.home ?: 0} - ${match.score.fullTime.away ?: 0}")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_EVENT)
            .setAutoCancel(true)
            .build()
        
        notificationManager.notify(match.id, notification)
    }

    private fun createNotificationChannel(manager: NotificationManager) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "تنبيهات المباريات",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "إشعارات للأهداف والبطاقات وأحداث المباريات المهمة"
                enableVibration(true)
            }
            manager.createNotificationChannel(channel)
        }
    }
}