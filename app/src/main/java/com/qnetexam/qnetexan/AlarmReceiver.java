package com.qnetexam.qnetexan;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import androidx.core.app.NotificationCompat;

import com.qnetexam.qnetexan.data.DatabaseProvider;
import com.qnetexam.qnetexan.data.model.Question;
import com.qnetexam.qnetexan.notification.NotificationScheduler;
import com.qnetexam.qnetexan.notification.NotificationSettings;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AlarmReceiver extends BroadcastReceiver {
    private static final String CHANNEL_ID = "daily_questions";
    private static final int NOTIFICATION_ID = 1234;
    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor();

    @Override
    public void onReceive(Context context, Intent intent) {
        final PendingResult pendingResult = goAsync();
        EXECUTOR.execute(() -> {
            try {
                if (!NotificationSettings.isEnabled(context)) {
                    return;
                }

                NotificationManager notificationManager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
                Intent notificationIntent = new Intent(context, MainActivity.class);
                notificationIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);

                PendingIntent pendingIntent = PendingIntent.getActivity(
                        context,
                        0,
                        notificationIntent,
                        Build.VERSION.SDK_INT >= Build.VERSION_CODES.M
                                ? PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT
                                : PendingIntent.FLAG_UPDATE_CURRENT
                );

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && notificationManager != null) {
                    NotificationChannel channel = new NotificationChannel(
                            CHANNEL_ID,
                            "매일 문제 알림",
                            NotificationManager.IMPORTANCE_HIGH
                    );
                    channel.setDescription("설정한 시간에 문제 학습 알림을 보냅니다.");
                    notificationManager.createNotificationChannel(channel);
                }

                String mode = NotificationSettings.getMode(context);
                String subjectScope = NotificationSettings.getSubjectScope(context);
                String categoryScope = NotificationSettings.getCategoryScope(context);
                Question selectedQuestion = pickQuestion(context, mode, subjectScope, categoryScope);

                String contentText = buildContentText(mode, selectedQuestion);
                NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                        .setSmallIcon(R.mipmap.qnet_icon)
                        .setAutoCancel(true)
                        .setDefaults(NotificationCompat.DEFAULT_ALL)
                        .setWhen(System.currentTimeMillis())
                        .setPriority(NotificationCompat.PRIORITY_HIGH)
                        .setContentTitle("오늘의 학습 알림")
                        .setContentText(contentText)
                        .setStyle(new NotificationCompat.BigTextStyle().bigText(contentText))
                        .setContentIntent(pendingIntent);

                if (notificationManager != null) {
                    notificationManager.notify(NOTIFICATION_ID, builder.build());
                    NotificationScheduler.scheduleNext(context);
                }
            } finally {
                pendingResult.finish();
            }
        });
    }

    private Question pickQuestion(Context context, String mode, String subjectScope, String categoryScope) {
        var dao = DatabaseProvider.INSTANCE.getDatabase(context).questionDao();
        if (NotificationSettings.MODE_FAVORITES_ONLY.equals(mode)) {
            return dao.getRandomFavoriteQuestionForNotification(subjectScope, categoryScope);
        }
        if (NotificationSettings.MODE_RANDOM_ALL.equals(mode)) {
            return dao.getRandomQuestionForNotification(subjectScope, categoryScope);
        }
        Question favoriteQuestion = dao.getRandomFavoriteQuestionForNotification(subjectScope, categoryScope);
        return favoriteQuestion != null ? favoriteQuestion : dao.getRandomQuestionForNotification(subjectScope, categoryScope);
    }

    private String buildContentText(String mode, Question question) {
        if (question != null) {
            return trimLine(question.getQuestion(), 80);
        }
        if (NotificationSettings.MODE_FAVORITES_ONLY.equals(mode)) {
            return "즐겨찾기 문제가 없습니다. 문제를 즐겨찾기에 추가해 보세요.";
        }
        if (NotificationSettings.MODE_RANDOM_ALL.equals(mode)) {
            return "전체 문제에서 랜덤으로 복습해 보세요.";
        }
        return "즐겨찾기 우선 모드입니다. 오늘의 문제를 확인해 보세요.";
    }

    private String trimLine(String text, int maxLength) {
        if (text == null || text.isEmpty()) {
            return "오늘의 문제를 확인해 보세요.";
        }
        String normalized = text.replace('\n', ' ').trim();
        if (normalized.length() <= maxLength) {
            return normalized;
        }
        return normalized.substring(0, maxLength - 1) + "…";
    }
}
