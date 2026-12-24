package com.laki.keyboard.receiver;

import android.app.NotificationManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import androidx.core.app.RemoteInput;

import com.laki.keyboard.ui.activity.NotificationTestActivity;
import com.laki.keyboard.utils.helpers.LakiLogger;

public class NotificationReplyReceiver extends BroadcastReceiver {

    public static final String KEY_TEXT_REPLY = "key_text_reply";
    public static final String ACTION_REPLY = "com.laki.keyboard.ACTION_NOTIFICATION_REPLY";

    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent == null) return;

        Bundle remoteInput = RemoteInput.getResultsFromIntent(intent);
        if (remoteInput != null) {
            CharSequence replyText = remoteInput.getCharSequence(KEY_TEXT_REPLY);
            if (replyText != null && replyText.length() > 0) {
                LakiLogger.i("Notification reply received: " + replyText);

                // Broadcast local intent to NotificationTestActivity
                Intent broadcast = new Intent(ACTION_REPLY);
                broadcast.setPackage(context.getPackageName());
                broadcast.putExtra("reply_text", replyText.toString());
                context.sendBroadcast(broadcast);

                // Also notify static handler if activity is active
                NotificationTestActivity.addReplyMessage(replyText.toString());

                // Dismiss or update notification
                NotificationManager nm = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
                if (nm != null) {
                    nm.cancel(NotificationTestActivity.NOTIFICATION_ID);
                }
            }
        }
    }
}
