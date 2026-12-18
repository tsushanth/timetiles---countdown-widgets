package com.factory.timetilescountdownwidgets.notification

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.factory.timetilescountdownwidgets.util.arrivedOccurrenceToNotify
import com.factory.timetilescountdownwidgets.util.countdownRepository

class ReminderWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val repository = applicationContext.countdownRepository()
        val now = System.currentTimeMillis()

        repository.getAllOnce().forEach { event ->
            val occurrence = arrivedOccurrenceToNotify(event, now) ?: return@forEach
            NotificationHelper.showArrivedNotification(applicationContext, event)
            repository.update(event.copy(lastNotifiedInstant = occurrence))
        }

        return Result.success()
    }
}
