package com.laki.keyboard.ui.activity;

import static com.laki.keyboard.ui.components.LakiLayout.MATCH;
import static com.laki.keyboard.ui.components.LakiLayout.WRAP;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.app.RemoteInput;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.laki.keyboard.R;
import com.laki.keyboard.receiver.NotificationReplyReceiver;
import com.laki.keyboard.ui.components.LakiButton;
import com.laki.keyboard.ui.components.LakiIcon;
import com.laki.keyboard.ui.components.LakiLayout;
import com.laki.keyboard.ui.components.LakiParams;
import com.laki.keyboard.ui.components.LakiText;
import com.laki.keyboard.utils.Method;
import com.laki.keyboard.utils.Variables;
import com.laki.keyboard.utils.helpers.LakiLogger;
import com.laki.keyboard.utils.ui.icon.IconType;
import com.laki.keyboard.utils.ui.icon.IconView;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;

public class NotificationTestActivity extends BaseActivity {

    public static final String CHANNEL_ID = "laki_keyboard_test_channel";
    public static final int NOTIFICATION_ID = 1001;

    private static WeakReference<NotificationTestActivity> instanceRef;
    private ArrayAdapter<String> adapter;
    private final List<String> chatMessages = new ArrayList<>();
    private BroadcastReceiver replyReceiver;
    private ListView listView;
    private EditText etMessage;

    public static void addReplyMessage(String message) {
        if (instanceRef != null) {
            NotificationTestActivity activity = instanceRef.get();
            if (activity != null) {
                activity.runOnUiThread(() -> activity.onNewChatMessage(message));
            }
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        instanceRef = new WeakReference<>(this);

        createNotificationChannel();

        LinearLayout mainContainer = LakiLayout.vertical(this, MATCH, MATCH);
        mainContainer.setBackgroundColor(0xFF0F1015);
        mainContainer.setPadding(Method.dpToPx(this, 12), Method.dpToPx(this, 12), Method.dpToPx(this, 12), Method.dpToPx(this, 12));

        // Instructions Header
        TextView tvDesc = LakiText.body(this, "Test keyboard typing directly from Notification Panel Quick Reply or the WhatsApp-style bottom message bar below.", 0xCCFFFFFF);
        tvDesc.setTextSize(13);
        LakiParams.margin(tvDesc, 0, 0, 0, 10);
        mainContainer.addView(tvDesc);

        // Action Button
        Button btnSendNotification = LakiButton.primary(this, "POST TEST NOTIFICATION");
        btnSendNotification.setOnClickListener(v -> checkPermissionAndSendNotification());
        LakiParams.margin(btnSendNotification, 0, 0, 0, 12);
        mainContainer.addView(btnSendNotification, new LinearLayout.LayoutParams(MATCH, Method.dpToPx(this, 46)));

        // Chat List Title
        TextView tvListTitle = LakiText.header(this, "LIVE CHAT FEED");
        tvListTitle.setTextSize(13);
        LakiParams.margin(tvListTitle, 0, 4, 0, 6);
        mainContainer.addView(tvListTitle);

        // ListView for Chatting
        listView = new ListView(this);
        listView.setDivider(null);
        listView.setSelector(android.R.color.transparent);

        adapter = new ArrayAdapter<String>(this, 0, chatMessages) {
            @NonNull
            @Override
            public View getView(int position, View convertView, @NonNull ViewGroup parent) {
                View rowView = convertView;
                if (rowView == null) {
                    LinearLayout bubble = LakiLayout.vertical(NotificationTestActivity.this, WRAP, WRAP);
                    bubble.setPadding(Method.dpToPx(getContext(), 14), Method.dpToPx(getContext(), 10), Method.dpToPx(getContext(), 14), Method.dpToPx(getContext(), 10));

                    TextView tvMsg = new TextView(getContext());
                    tvMsg.setTextColor(Color.WHITE);
                    tvMsg.setTextSize(15);
                    tvMsg.setId(android.R.id.text1);
                    bubble.addView(tvMsg);

                    LinearLayout row = LakiLayout.horizontal(NotificationTestActivity.this, MATCH, WRAP);
                    row.setPadding(0, Method.dpToPx(getContext(), 4), 0, Method.dpToPx(getContext(), 4));
                    row.addView(bubble);
                    rowView = row;
                }

                String msg = getItem(position);
                boolean isSent = msg != null && msg.startsWith("👤");

                LinearLayout row = (LinearLayout) rowView;
                LinearLayout bubble = (LinearLayout) row.getChildAt(0);
                TextView tvMsg = row.findViewById(android.R.id.text1);

                if (isSent) {
                    row.setGravity(Gravity.END);
                    Method.applyRoundedBg(bubble, Variables.COLOR_ACCENT, 16);
                } else {
                    row.setGravity(Gravity.START);
                    Method.applyRoundedBg(bubble, 0xFF1E2638, 16);
                }

                if (tvMsg != null && msg != null) {
                    tvMsg.setText(msg);
                }
                return rowView;
            }
        };
        listView.setAdapter(adapter);
        mainContainer.addView(listView, new LinearLayout.LayoutParams(MATCH, 0, 1.0f));

        // Bottom WhatsApp-style Chat Input Bar Container
        LinearLayout bottomBar = LakiLayout.horizontal(this, MATCH, WRAP);
        bottomBar.setGravity(Gravity.CENTER_VERTICAL);
        LakiParams.margin(bottomBar, 0, 8, 0, 0);

        // 1. WhatsApp Capsule Pill Container
        LinearLayout inputCapsule = LakiLayout.horizontal(this, 0, WRAP);
        Method.applyRoundedBg(inputCapsule, 0xFF1F222B, 24);
        inputCapsule.setGravity(Gravity.CENTER_VERTICAL);
        inputCapsule.setPadding(
                Method.dpToPx(this, 6),
                Method.dpToPx(this, 4),
                Method.dpToPx(this, 6),
                Method.dpToPx(this, 4)
        );

        LinearLayout.LayoutParams lpCapsule = new LinearLayout.LayoutParams(0, WRAP, 1.0f);
        lpCapsule.setMargins(0, 0, Method.dpToPx(this, 8), 0);

        int iconBtnSize = Method.dpToPx(this, 36);

        // Emoji Button (Left of Capsule)
        FrameLayout btnEmoji = new FrameLayout(this);
        IconView ivEmoji = LakiIcon.custom(this, IconType.EMOJI, 22, 0xFF8696A0);
        FrameLayout.LayoutParams lpEmoji = new FrameLayout.LayoutParams(WRAP, WRAP, Gravity.CENTER);
        btnEmoji.addView(ivEmoji, lpEmoji);
        btnEmoji.setOnClickListener(v -> {
            if (etMessage != null) {
                etMessage.requestFocus();
            }
            Toast.makeText(this, "Emoji panel requested", Toast.LENGTH_SHORT).show();
        });
        inputCapsule.addView(btnEmoji, new LinearLayout.LayoutParams(iconBtnSize, iconBtnSize));

        // Message EditText (Center of Capsule)
        etMessage = new EditText(this);
        etMessage.setHint("Message");
        etMessage.setHintTextColor(0x80FFFFFF);
        etMessage.setTextColor(Color.WHITE);
        etMessage.setBackground(null);
        etMessage.setTextSize(15);
        etMessage.setPadding(Method.dpToPx(this, 6), Method.dpToPx(this, 8), Method.dpToPx(this, 6), Method.dpToPx(this, 8));

        LinearLayout.LayoutParams lpInput = new LinearLayout.LayoutParams(0, WRAP, 1.0f);
        inputCapsule.addView(etMessage, lpInput);

        // Attachment Button (Right of Capsule)
        FrameLayout btnAttach = new FrameLayout(this);
        IconView ivAttach = LakiIcon.custom(this, IconType.CLIPBOARD, 20, 0xFF8696A0);
        FrameLayout.LayoutParams lpAttach = new FrameLayout.LayoutParams(WRAP, WRAP, Gravity.CENTER);
        btnAttach.addView(ivAttach, lpAttach);
        btnAttach.setOnClickListener(v -> Toast.makeText(this, "Attachment menu clicked", Toast.LENGTH_SHORT).show());
        inputCapsule.addView(btnAttach, new LinearLayout.LayoutParams(iconBtnSize, iconBtnSize));

        // Gallery/Camera Button (Right of Capsule)
        FrameLayout btnGallery = new FrameLayout(this);
        IconView ivGallery = LakiIcon.custom(this, IconType.GALLERY, 20, 0xFF8696A0);
        FrameLayout.LayoutParams lpGallery = new FrameLayout.LayoutParams(WRAP, WRAP, Gravity.CENTER);
        btnGallery.addView(ivGallery, lpGallery);
        btnGallery.setOnClickListener(v -> Toast.makeText(this, "Camera/Gallery clicked", Toast.LENGTH_SHORT).show());
        inputCapsule.addView(btnGallery, new LinearLayout.LayoutParams(iconBtnSize, iconBtnSize));

        bottomBar.addView(inputCapsule, lpCapsule);

        // 2. WhatsApp Circular Action Button (Mic / Send)
        FrameLayout btnAction = new FrameLayout(this);
        Method.applyRoundedBg(btnAction, Variables.COLOR_ACCENT, 24);

        IconView ivMic = LakiIcon.custom(this, IconType.VOICE, 22, Color.WHITE);
        IconView ivSend = LakiIcon.custom(this, IconType.ENTER, 22, Color.WHITE);
        ivSend.setVisibility(View.GONE);

        FrameLayout.LayoutParams lpActionIcon = new FrameLayout.LayoutParams(WRAP, WRAP, Gravity.CENTER);
        btnAction.addView(ivMic, lpActionIcon);
        btnAction.addView(ivSend, lpActionIcon);

        etMessage.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                boolean hasText = s != null && !s.toString().trim().isEmpty();
                ivMic.setVisibility(hasText ? View.GONE : View.VISIBLE);
                ivSend.setVisibility(hasText ? View.VISIBLE : View.GONE);
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        etMessage.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) {
                scrollToBottom();
            }
        });

        btnAction.setOnClickListener(v -> {
            String text = etMessage.getText().toString().trim();
            if (!text.isEmpty()) {
                onSendUserMessage(text);
                etMessage.setText("");
            } else {
                Toast.makeText(this, "Voice Note: Hold to record...", Toast.LENGTH_SHORT).show();
            }
        });

        int actionSize = Method.dpToPx(this, 46);
        bottomBar.addView(btnAction, new LinearLayout.LayoutParams(actionSize, actionSize));
        mainContainer.addView(bottomBar);

        setLakiContentView(
            mainContainer,
            "Notification Panel Tester",
            "Test typing from notification quick reply",
            true,
            null,
            null
        );

        registerReplyReceiver();
    }

    @Override
    protected void applyEdgeToEdgeInsets() {
        View root = findViewById(android.R.id.content);
        if (root != null) {
            ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
                Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
                Insets ime = insets.getInsets(WindowInsetsCompat.Type.ime());

                if (toolbarView != null) {
                    toolbarView.setPadding(
                            toolbarView.getPaddingLeft(),
                            systemBars.top,
                            toolbarView.getPaddingRight(),
                            toolbarView.getPaddingBottom()
                    );
                }

                if (contentView != null) {
                    int bottomInset = Math.max(systemBars.bottom, ime.bottom);
                    contentView.setPadding(
                            contentView.getPaddingLeft(),
                            contentView.getPaddingTop(),
                            contentView.getPaddingRight(),
                            bottomInset
                    );
                }

                return insets;
            });
        }
    }

    private void registerReplyReceiver() {
        replyReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                if (intent != null && intent.hasExtra("reply_text")) {
                    String text = intent.getStringExtra("reply_text");
                    onNewChatMessage(text);
                }
            }
        };
        IntentFilter filter = new IntentFilter(NotificationReplyReceiver.ACTION_REPLY);
        ContextCompat.registerReceiver(this, replyReceiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED);
    }

    private void scrollToBottom() {
        if (listView != null && adapter != null && adapter.getCount() > 0) {
            listView.post(() -> listView.setSelection(adapter.getCount() - 1));
        }
    }

    public void onNewChatMessage(String text) {
        if (text == null || text.trim().isEmpty()) return;
        chatMessages.add("💬 " + text);
        if (adapter != null) {
            adapter.notifyDataSetChanged();
            scrollToBottom();
        }
    }

    public void onSendUserMessage(String text) {
        if (text == null || text.trim().isEmpty()) return;
        chatMessages.add("👤 " + text);
        if (adapter != null) {
            adapter.notifyDataSetChanged();
            scrollToBottom();
        }
    }

    private void checkPermissionAndSendNotification() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.POST_NOTIFICATIONS}, 101);
                return;
            }
        }
        sendTestNotification();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 101) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                sendTestNotification();
            } else {
                Toast.makeText(this, "Notification permission required to test!", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            CharSequence name = "Keyboard Test Channel";
            String description = "Channel for testing Laki Keyboard in notification panel";
            int importance = NotificationManager.IMPORTANCE_HIGH;
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID, name, importance);
            channel.setDescription(description);

            NotificationManager nm = getSystemService(NotificationManager.class);
            if (nm != null) {
                nm.createNotificationChannel(channel);
            }
        }
    }

    @SuppressLint("MissingPermission")
    private void sendTestNotification() {
        try {
            // Build RemoteInput for Quick Reply
            RemoteInput remoteInput = new RemoteInput.Builder(NotificationReplyReceiver.KEY_TEXT_REPLY)
                    .setLabel("Type a reply using Laki Keyboard...")
                    .build();

            // Intent for Broadcast Receiver
            Intent intent = new Intent(this, NotificationReplyReceiver.class);
            intent.setAction(NotificationReplyReceiver.ACTION_REPLY);

            int pendingIntentFlags = PendingIntent.FLAG_UPDATE_CURRENT;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                pendingIntentFlags |= PendingIntent.FLAG_MUTABLE;
            }

            PendingIntent replyPendingIntent = PendingIntent.getBroadcast(
                    this, 0, intent, pendingIntentFlags
            );

            // Notification Action
            NotificationCompat.Action replyAction = new NotificationCompat.Action.Builder(
                    R.drawable.system_home_screen_light,
                    "Reply",
                    replyPendingIntent
            ).addRemoteInput(remoteInput).build();

            // Build Notification
            NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                    .setSmallIcon(R.mipmap.ic_launcher)
                    .setContentTitle("Laki Keyboard Test")
                    .setContentText("Tap 'Reply' to test typing from notification panel.")
                    .setPriority(NotificationCompat.PRIORITY_HIGH)
                    .setAutoCancel(true)
                    .addAction(replyAction);

            NotificationManagerCompat nm = NotificationManagerCompat.from(this);
            nm.notify(NOTIFICATION_ID, builder.build());

            Toast.makeText(this, "Test Notification Posted! Pull down notification bar to reply.", Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            LakiLogger.e("Error posting test notification", e);
            Toast.makeText(this, "Error sending notification: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (instanceRef != null && instanceRef.get() == this) {
            instanceRef.clear();
        }
        if (replyReceiver != null) {
            try {
                unregisterReceiver(replyReceiver);
            } catch (Exception ignored) {}
        }
    }
}
