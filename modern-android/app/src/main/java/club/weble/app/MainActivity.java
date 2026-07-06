package club.weble.app;

import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.widget.Button;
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
    private static final String BACKEND_URL = "https://weble.club:7005/socket.io/";
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private TextView status;
    private TextView lastCheck;
    private TextView response;
    private Button button;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(buildView());
    }

    @Override
    protected void onDestroy() {
        executor.shutdownNow();
        super.onDestroy();
    }

    private ScrollView buildView() {
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(Color.rgb(246, 248, 255));

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        int p = dp(20);
        root.setPadding(p, p, p, p);
        scroll.addView(root);

        TextView title = text("Weble", 32, Color.rgb(20, 33, 61));
        root.addView(title);

        root.addView(text("Modern Android diagnostic shell", 16, Color.rgb(102, 112, 133)));
        root.addView(text("Package: club.weble.app", 16, Color.rgb(20, 33, 61)));
        root.addView(text("Backend: " + BACKEND_URL, 16, Color.rgb(20, 33, 61)));

        status = text("Socket.IO status: not checked", 16, Color.rgb(20, 33, 61));
        root.addView(status);

        lastCheck = text("Last check: never", 16, Color.rgb(20, 33, 61));
        root.addView(lastCheck);

        response = text("Response: none", 14, Color.rgb(20, 33, 61));
        root.addView(response);

        button = new Button(this);
        button.setText("Check backend connection");
        button.setAllCaps(false);
        button.setOnClickListener(v -> checkBackend());
        root.addView(button);

        return scroll;
    }

    private TextView text(String value, int size, int color) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        view.setPadding(0, dp(8), 0, dp(8));
        return view;
    }

    private void checkBackend() {
        button.setEnabled(false);
        status.setText("Socket.IO status: checking...");
        response.setText("Response: waiting...");

        executor.execute(() -> {
            String result = request(BACKEND_URL + "?EIO=4&transport=polling&t=" + System.currentTimeMillis());
            mainHandler.post(() -> {
                button.setEnabled(true);
                lastCheck.setText("Last check: " + new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(new Date()));
                response.setText(result);
                status.setText(result.startsWith("HTTP 2") ? "Socket.IO status: reachable" : "Socket.IO status: failed");
            });
        });
    }

    private String request(String urlValue) {
        HttpURLConnection connection = null;
        try {
            URL url = new URL(urlValue);
            connection = (HttpURLConnection) url.openConnection();
            connection.setConnectTimeout(8000);
            connection.setReadTimeout(8000);
            connection.setRequestMethod("GET");
            int code = connection.getResponseCode();
            InputStream stream = code >= 200 && code < 400 ? connection.getInputStream() : connection.getErrorStream();
            String body = read(stream);
            return "HTTP " + code + "\n" + body;
        } catch (Exception e) {
            return "ERROR " + e.getClass().getSimpleName() + ": " + e.getMessage();
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    private String read(InputStream stream) throws Exception {
        if (stream == null) {
            return "";
        }
        BufferedReader reader = new BufferedReader(new InputStreamReader(stream));
        StringBuilder builder = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null && builder.length() < 500) {
            builder.append(line);
        }
        return builder.toString();
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
