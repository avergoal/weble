package club.weble.app;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends Activity {
    private static final String BACKEND_SOCKET_IO_URL = "https://weble.club:7005/socket.io/";
    private static final String APP_VERSION = "0.1.0-internal";

    private static final int COLOR_BG = Color.rgb(246, 248, 255);
    private static final int COLOR_CARD = Color.WHITE;
    private static final int COLOR_BLUE = Color.rgb(44, 143, 198);
    private static final int COLOR_TEXT = Color.rgb(20, 33, 61);
    private static final int COLOR_MUTED = Color.rgb(102, 112, 133);
    private static final int COLOR_BORDER = Color.rgb(230, 238, 242);
    private static final int COLOR_SUCCESS = Color.rgb(2, 122, 72);
    private static final int COLOR_ERROR = Color.rgb(180, 35, 24);

    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    private TextView connectionStatus;
    private TextView authStatus;
    private TextView lastError;
    private TextView lastChecked;
    private TextView responsePreview;
    private Button checkButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(buildContentView());
        setInitialState();
    }

    @Override
    protected void onDestroy() {
        executor.shutdownNow();
        super.onDestroy();
    }

    private View buildContentView() {
        ScrollView scrollView = new ScrollView(this);
        scrollView.setFillViewport(true);
        scrollView.setBackgroundColor(COLOR_BG);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(20), dp(20), dp(20));
        root.setGravity(Gravity.CENTER_HORIZONTAL);

        scrollView.addView(root, new ScrollView.LayoutParams(
                ScrollView.LayoutParams.MATCH_PARENT,
                ScrollView.LayoutParams.WRAP_CONTENT
        ));

        root.addView(brandHeader());
        root.addView(accountCard());
        root.addView(mainSectionsCard());
        root.addView(diagnosticCard());

        return scrollView;
    }

    private View brandHeader() {
        LinearLayout card = cardLayout();
        card.setGravity(Gravity.CENTER_HORIZONTAL);
        card.setPadding(dp(22), dp(24), dp(22), dp(24));

        ImageView logo = new ImageView(this);
        logo.setImageResource(getResources().getIdentifier("weble_logo", "drawable", getPackageName()));
        logo.setContentDescription("Weble logo");
        logo.setAdjustViewBounds(true);

        LinearLayout.LayoutParams logoParams = new LinearLayout.LayoutParams(dp(112), dp(112));
        logoParams.setMargins(0, 0, 0, dp(14));
        card.addView(logo, logoParams);

        TextView title = text("Weble", 34, COLOR_TEXT, true);
        title.setGravity(Gravity.CENTER);
        card.addView(title);

        TextView subtitle = text("Current Weble mobile shell", 16, COLOR_MUTED, false);
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setPadding(0, dp(6), 0, 0);
        card.addView(subtitle);

        TextView note = text("Branding, icons and navigation structure are kept first; auth comes next.", 14, COLOR_MUTED, false);
        note.setGravity(Gravity.CENTER);
        note.setPadding(0, dp(14), 0, 0);
        card.addView(note);

        return card;
    }

    private View accountCard() {
        LinearLayout card = cardLayout();
        card.setPadding(dp(18), dp(18), dp(18), dp(18));

        card.addView(text("Account", 18, COLOR_TEXT, true));

        TextView subtitle = text("Login UI placeholder for the next implementation step.", 14, COLOR_MUTED, false);
        subtitle.setPadding(0, dp(4), 0, dp(14));
        card.addView(subtitle);

        Button login = actionButton("Log in", true);
        login.setOnClickListener(v -> authStatus.setText("Login screen is the next step"));
        card.addView(login);

        Button create = actionButton("Create account", false);
        create.setOnClickListener(v -> authStatus.setText("Registration screen is planned after login"));

        LinearLayout.LayoutParams createParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        createParams.setMargins(0, dp(10), 0, 0);
        card.addView(create, createParams);

        authStatus = valueText("Unauthenticated (users.login not wired yet)");
        card.addView(section("Auth state", authStatus));

        return card;
    }

    private View mainSectionsCard() {
        LinearLayout card = cardLayout();
        card.setPadding(dp(18), dp(18), dp(18), dp(18));

        card.addView(text("Main sections", 18, COLOR_TEXT, true));

        TextView subtitle = text("Keeping the familiar Weble app structure before backend screens are connected.", 14, COLOR_MUTED, false);
        subtitle.setPadding(0, dp(4), 0, dp(12));
        card.addView(subtitle);

        card.addView(navRow("Home", "Popular and main feed"));
        card.addView(navRow("Search", "Channels, tags and people"));
        card.addView(navRow("Create", "New posts and channels"));
        card.addView(navRow("Messages", "Dialogs and group chats"));
        card.addView(navRow("Profile", "User data and settings"));

        return card;
    }

    private View diagnosticCard() {
        LinearLayout card = cardLayout();
        card.setPadding(dp(18), dp(18), dp(18), dp(18));

        card.addView(text("Developer diagnostic", 18, COLOR_TEXT, true));

        TextView subtitle = text("Temporary internal testing block. It will move behind a debug entry after auth is implemented.", 14, COLOR_MUTED, false);
        subtitle.setPadding(0, dp(4), 0, dp(12));
        card.addView(subtitle);

        card.addView(section("App version", APP_VERSION));
        card.addView(section("Package", getPackageName()));
        card.addView(section("Backend", BACKEND_SOCKET_IO_URL));

        connectionStatus = valueText("Not checked");
        card.addView(section("Socket.IO status", connectionStatus));

        lastChecked = valueText("Never");
        card.addView(section("Last check", lastChecked));

        lastError = valueText("None");
        card.addView(section("Last error", lastError));

        responsePreview = valueText("No response yet");
        responsePreview.setMaxLines(8);
        responsePreview.setEllipsize(TextUtils.TruncateAt.END);
        card.addView(section("Response preview", responsePreview));

        checkButton = actionButton("Check backend connection", true);
        checkButton.setOnClickListener(v -> runBackendSmokeCheck());

        LinearLayout.LayoutParams buttonParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        buttonParams.setMargins(0, dp(18), 0, 0);
        card.addView(checkButton, buttonParams);

        return card;
    }

    private void setInitialState() {
        connectionStatus.setText("Not checked");
        authStatus.setText("Unauthenticated (users.login not wired yet)");
        lastError.setText("None");
        lastChecked.setText("Never");
        responsePreview.setText("No response yet");
    }

    private void runBackendSmokeCheck() {
        checkButton.setEnabled(false);
        connectionStatus.setText("Checking...");
        connectionStatus.setTextColor(COLOR_TEXT);
        lastError.setText("None");
        responsePreview.setText("Waiting for backend response...");

        executor.execute(() -> {
            SmokeResult result = checkEngineIo("4");
            if (!result.success) {
                SmokeResult fallback = checkEngineIo("3");
                if (fallback.success) {
                    result = fallback;
                } else {
                    result = result.combine(fallback);
                }
            }

            SmokeResult finalResult = result;
            mainHandler.post(() -> applySmokeResult(finalResult));
        });
    }

    private SmokeResult checkEngineIo(String engineIoVersion) {
        HttpURLConnection connection = null;
        String target = BACKEND_SOCKET_IO_URL + "?EIO=" + engineIoVersion + "&transport=polling&t=" + System.currentTimeMillis();

        try {
            URL url = new URL(target);
            connection = (HttpURLConnection) url.openConnection();
            connection.setConnectTimeout(7000);
            connection.setReadTimeout(7000);
            connection.setRequestMethod("GET");
            connection.setRequestProperty("Accept", "text/plain, */*");

            int statusCode = connection.getResponseCode();
            InputStream stream = statusCode >= 200 && statusCode < 400
                    ? connection.getInputStream()
                    : connection.getErrorStream();

            String body = readBody(stream);
            boolean ok = statusCode >= 200 && statusCode < 300 && body != null && body.length() > 0;

            return new SmokeResult(ok, engineIoVersion, statusCode, body, null, target);
        } catch (Exception error) {
            return new SmokeResult(false, engineIoVersion, -1, null, error.getClass().getSimpleName() + ": " + error.getMessage(), target);
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    private void applySmokeResult(SmokeResult result) {
        checkButton.setEnabled(true);
        lastChecked.setText(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(new Date()));

        if (result.success) {
            connectionStatus.setText("Reachable via Engine.IO " + result.engineIoVersion + " (HTTP " + result.statusCode + ")");
            connectionStatus.setTextColor(COLOR_SUCCESS);
            lastError.setText("None");
            responsePreview.setText(limit(result.responseBody));
        } else {
            connectionStatus.setText("Connection failed");
            connectionStatus.setTextColor(COLOR_ERROR);
            lastError.setText(result.errorMessage == null ? "HTTP " + result.statusCode : result.errorMessage);
            responsePreview.setText(limit("URL: " + result.url + "\n" + (result.responseBody == null ? "No response body" : result.responseBody)));
        }
    }

    private LinearLayout section(String label, String value) {
        return section(label, valueText(value));
    }

    private LinearLayout section(String label, TextView valueView) {
        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(0, dp(10), 0, dp(10));

        TextView labelView = text(label, 13, COLOR_MUTED, true);
        container.addView(labelView);
        container.addView(valueView);

        return container;
    }

    private TextView valueText(String value) {
        TextView textView = text(value, 16, COLOR_TEXT, false);
        textView.setPadding(0, dp(4), 0, 0);
        return textView;
    }

    private LinearLayout navRow(String title, String subtitle) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, dp(10), 0, dp(10));

        TextView badge = text(title.substring(0, 1), 16, Color.WHITE, true);
        badge.setGravity(Gravity.CENTER);
        badge.setBackground(rounded(COLOR_BLUE, 18, 0));
        row.addView(badge, new LinearLayout.LayoutParams(dp(36), dp(36)));

        LinearLayout copy = new LinearLayout(this);
        copy.setOrientation(LinearLayout.VERTICAL);
        copy.setPadding(dp(12), 0, 0, 0);
        copy.addView(text(title, 16, COLOR_TEXT, true));
        copy.addView(text(subtitle, 13, COLOR_MUTED, false));

        row.addView(copy, new LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1
        ));

        return row;
    }

    private Button actionButton(String label, boolean primary) {
        Button button = new Button(this);
        button.setText(label);
        button.setAllCaps(false);
        button.setTextSize(15);
        button.setTypeface(button.getTypeface(), Typeface.BOLD);
        button.setTextColor(primary ? Color.WHITE : COLOR_BLUE);
        button.setBackground(rounded(primary ? COLOR_BLUE : Color.WHITE, 12, primary ? 0 : COLOR_BLUE));
        return button;
    }

    private LinearLayout cardLayout() {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(rounded(COLOR_CARD, 22, COLOR_BORDER));

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(0, 0, 0, dp(16));
        card.setLayoutParams(params);

        return card;
    }

    private GradientDrawable rounded(int color, int radiusDp, int strokeColor) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(dp(radiusDp));

        if (strokeColor != 0) {
            drawable.setStroke(dp(1), strokeColor);
        }

        return drawable;
    }

    private TextView text(String value, int sp, int color, boolean bold) {
        TextView textView = new TextView(this);
        textView.setText(value);
        textView.setTextSize(sp);
        textView.setTextColor(color);

        if (bold) {
            textView.setTypeface(textView.getTypeface(), Typeface.BOLD);
        }

        return textView;
    }

    private String readBody(InputStream stream) throws Exception {
        if (stream == null) {
            return "";
        }

        StringBuilder builder = new StringBuilder();

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(stream))) {
            String line;
            while ((line = reader.readLine()) != null) {
                builder.append(line).append('\n');
            }
        }

        return builder.toString().trim();
    }

    private String limit(String value) {
        if (value == null || value.length() <= 700) {
            return value == null ? "" : value;
        }

        return value.substring(0, 700) + "...";
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private static class SmokeResult {
        final boolean success;
        final String engineIoVersion;
        final int statusCode;
        final String responseBody;
        final String errorMessage;
        final String url;

        SmokeResult(boolean success, String engineIoVersion, int statusCode, String responseBody, String errorMessage, String url) {
            this.success = success;
            this.engineIoVersion = engineIoVersion;
            this.statusCode = statusCode;
            this.responseBody = responseBody;
            this.errorMessage = errorMessage;
            this.url = url;
        }

        SmokeResult combine(SmokeResult other) {
            String combinedError = "EIO " + engineIoVersion + ": " + describe() + "\nEIO " + other.engineIoVersion + ": " + other.describe();
            String combinedBody = "First URL: " + url + "\n" + safe(responseBody) + "\n\nFallback URL: " + other.url + "\n" + safe(other.responseBody);
            return new SmokeResult(false, engineIoVersion + "/" + other.engineIoVersion, statusCode, combinedBody, combinedError, url);
        }

        private String describe() {
            return errorMessage != null ? errorMessage : "HTTP " + statusCode;
        }

        private static String safe(String value) {
            return value == null || value.length() == 0 ? "No response body" : value;
        }
    }
}
