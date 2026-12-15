package com.nexus.gpttrade;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import android.text.InputType;

import org.json.JSONArray;
import org.json.JSONObject;

import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Collections;

public class MainActivity extends Activity {
    private final int BG = Color.rgb(9,14,19);
    private final int PANEL = Color.rgb(23,32,40);
    private final int GREEN = Color.rgb(53,214,160);
    private final int MUTED = Color.rgb(160,174,185);

    private TextView status, modeLabel, assetLabel;
    private EditText apiKeyInput;
    private Button analyzeButton;

    private boolean otc = false;
    private String asset = "EUR/USD";
    private String timeframe = "1min";

    @Override
    public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);
        buildUi();
    }

    private void buildUi() {
        ScrollView scroll = new ScrollView(this);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(18), dp(20), dp(18), dp(24));
        root.setBackgroundColor(BG);
        scroll.addView(root);

        root.addView(text("NEXUS GPT TRADE", 25, Color.WHITE, true));
        root.addView(text("LIVE MARKET ANALYZER", 12, GREEN, true));
        addGap(root, 18);

        LinearLayout modeRow = new LinearLayout(this);
        modeRow.setOrientation(LinearLayout.HORIZONTAL);

        Button live = button("LIVE MARKET");
        Button otcBtn = button("OTC MODE");

        modeRow.addView(live, new LinearLayout.LayoutParams(0, dp(48), 1));
        modeRow.addView(otcBtn, new LinearLayout.LayoutParams(0, dp(48), 1));
        root.addView(modeRow);

        modeLabel = text("MODE: LIVE MARKET", 13, GREEN, true);
        root.addView(modeLabel);

        live.setOnClickListener(v -> {
            otc = false;
            updateMode();
        });

        otcBtn.setOnClickListener(v -> {
            otc = true;
            updateMode();
        });

        addGap(root, 18);
        root.addView(section("MARKET"));

        Spinner assets = new Spinner(this);
        String[] choices = {
            "EUR/USD", "GBP/USD", "USD/JPY",
            "AUD/USD", "BTC/USD", "ETH/USD"
        };

        assets.setAdapter(new ArrayAdapter<String>(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            choices
        ));

        assets.setOnItemSelectedListener(
            new android.widget.AdapterView.OnItemSelectedListener() {
                public void onNothingSelected(android.widget.AdapterView<?> p) {}

                public void onItemSelected(
                    android.widget.AdapterView<?> p,
                    View v,
                    int pos,
                    long id
                ) {
                    asset = choices[pos];
                    assetLabel.setText("Selected: " + asset);
                }
            }
        );

        root.addView(card(assets));

        assetLabel = text("Selected: EUR/USD", 12, MUTED, false);
        root.addView(assetLabel);

        addGap(root, 14);
        root.addView(section("TIMEFRAME"));

        Spinner times = new Spinner(this);
        String[] periods = {"1min", "5min", "15min"};

        times.setAdapter(new ArrayAdapter<String>(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            periods
        ));

        times.setSelection(0);

        times.setOnItemSelectedListener(
            new android.widget.AdapterView.OnItemSelectedListener() {
                public void onNothingSelected(android.widget.AdapterView<?> p) {}

                public void onItemSelected(
                    android.widget.AdapterView<?> p,
                    View v,
                    int pos,
                    long id
                ) {
                    timeframe = periods[pos];
                }
            }
        );

        root.addView(card(times));

        addGap(root, 18);
        root.addView(section("TWELVE DATA API KEY"));

        apiKeyInput = new EditText(this);
        apiKeyInput.setSingleLine(true);
        apiKeyInput.setTextColor(Color.WHITE);
        apiKeyInput.setHintTextColor(MUTED);
        apiKeyInput.setHint("Paste your API key here");
        apiKeyInput.setInputType(
            InputType.TYPE_CLASS_TEXT |
            InputType.TYPE_TEXT_VARIATION_PASSWORD
        );
        apiKeyInput.setPadding(dp(12), dp(10), dp(12), dp(10));
        root.addView(card(apiKeyInput));

        root.addView(text(
            "Your key is used for this request only and is not saved by this app.",
            11, MUTED, false
        ));

        addGap(root, 18);
        root.addView(section("ANALYSIS ENGINE"));

        TextView indicators = text(
            "EMA 50 / EMA 200  •  RSI 14  •  MACD 12/26/9\n" +
            "Trend analysis using downloaded market candles.",
            14, Color.WHITE, false
        );

        indicators.setPadding(dp(14), dp(16), dp(14), dp(16));
        root.addView(card(indicators));

        addGap(root, 18);

        analyzeButton = button("ANALYZE LIVE MARKET");
        root.addView(analyzeButton,
            new LinearLayout.LayoutParams(-1, dp(54)));

        status = text(
            "Waiting for a verified price feed.",
            14, MUTED, false
        );
        status.setPadding(dp(4), dp(16), dp(4), dp(16));
        root.addView(status);

        analyzeButton.setOnClickListener(v -> startAnalysis());

        addGap(root, 12);

        TextView note = text(
            "OTC prices are platform-specific and are not provided " +
            "by this LIVE data connection. Market analysis is not " +
            "a guarantee of trading results.",
            12, MUTED, false
        );

        root.addView(card(note));
        setContentView(scroll);
    }

    private void startAnalysis() {
        if (otc) {
            status.setText(
                "OTC SOURCE NOT CONNECTED\n" +
                "Choose LIVE MARKET or connect an authorized " +
                "data source for your trading platform."
            );
            return;
        }

        String key = apiKeyInput.getText().toString().trim();

        if (key.isEmpty()) {
            status.setText("Please enter your Twelve Data API key.");
            return;
        }

        analyzeButton.setEnabled(false);
        analyzeButton.setText("DOWNLOADING DATA...");
        status.setText("Connecting to Twelve Data...");

        new Thread(() -> {
            try {
                String encodedKey = URLEncoder.encode(key, "UTF-8");
                String encodedAsset = URLEncoder.encode(asset, "UTF-8");

                String address =
                    "https://api.twelvedata.com/time_series" +
                    "?symbol=" + encodedAsset +
                    "&interval=" + timeframe +
                    "&outputsize=250" +
                    "&apikey=" + encodedKey;

                HttpURLConnection connection =
                    (HttpURLConnection) new URL(address).openConnection();

                connection.setRequestMethod("GET");
                connection.setConnectTimeout(15000);
                connection.setReadTimeout(20000);

                int responseCode = connection.getResponseCode();

                InputStream stream = responseCode >= 200 &&
                    responseCode < 300
                    ? connection.getInputStream()
                    : connection.getErrorStream();

                if (stream == null) {
                    throw new Exception("No response from data provider.");
                }

                BufferedReader reader = new BufferedReader(
                    new InputStreamReader(stream)
                );

                StringBuilder response = new StringBuilder();
                String line;

                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }

                reader.close();
                connection.disconnect();

                JSONObject json = new JSONObject(response.toString());

                if (json.has("status") &&
                    "error".equalsIgnoreCase(json.optString("status"))) {
                    throw new Exception(
                        json.optString("message", "API request failed.")
                    );
                }

                if (!json.has("values")) {
                    throw new Exception(
                        json.optString("message", "No candle data returned.")
                    );
                }

                JSONArray values = json.getJSONArray("values");
                ArrayList<Double> closes = new ArrayList<>();

                // Provider data is commonly newest-first.
                // Reverse it so indicators use chronological order.
                for (int i = values.length() - 1; i >= 0; i--) {
                    JSONObject candle = values.getJSONObject(i);
                    String closeText = candle.optString("close", "");

                    if (!closeText.isEmpty()) {
                        closes.add(Double.parseDouble(closeText));
                    }
                }

                if (closes.size() < 210) {
                    throw new Exception(
                        "Not enough candles for EMA200. Received: " +
                        closes.size()
                    );
                }

                double[] prices = new double[closes.size()];
                for (int i = 0; i < closes.size(); i++) {
                    prices[i] = closes.get(i);
                }

                double[] ema50Series = emaSeries(prices, 50);
                double[] ema200Series = emaSeries(prices, 200);
                double[] ema12Series = emaSeries(prices, 12);
                double[] ema26Series = emaSeries(prices, 26);

                double[] macdSeries = new double[prices.length];

                for (int i = 0; i < prices.length; i++) {
                    macdSeries[i] = ema12Series[i] - ema26Series[i];
                }

                double[] signalSeries = emaSeries(macdSeries, 9);

                int last = prices.length - 1;

                double price = prices[last];
                double ema50 = ema50Series[last];
                double ema200 = ema200Series[last];
                double rsi = calculateRsi(prices, 14);
                double macd = macdSeries[last];
                double signal = signalSeries[last];

                String bias;

                if (ema50 > ema200 && rsi >= 50 && macd > signal) {
                    bias = "BULLISH";
                } else if (ema50 < ema200 && rsi < 50 && macd < signal) {
                    bias = "BEARISH";
                } else {
                    bias = "NEUTRAL / MIXED";
                }

                String result =
                    "LIVE DATA RECEIVED\n\n" +
                    "Asset: " + asset + "\n" +
                    "Timeframe: " + timeframe + "\n" +
                    "Candles: " + prices.length + "\n" +
                    "Latest close: " + price + "\n\n" +
                    "EMA 50: " + ema50 + "\n" +
                    "EMA 200: " + ema200 + "\n" +
                    "RSI 14: " + rsi + "\n" +
                    "MACD: " + macd + "\n" +
                    "MACD Signal: " + signal + "\n\n" +
                    "MARKET BIAS: " + bias +
                    "\n\nAnalysis only — not a trade guarantee.";

                runOnUiThread(() -> status.setText(result));

            } catch (Exception e) {
                String message = e.getMessage();

                if (message == null) {
                    message = "Unknown connection error.";
                }

                final String error = message;

                runOnUiThread(() -> status.setText(
                    "DATA REQUEST FAILED\n" + error
                ));
            } finally {
                runOnUiThread(() -> {
                    analyzeButton.setEnabled(true);
                    analyzeButton.setText("ANALYZE LIVE MARKET");
                });
            }
        }).start();
    }

    private double[] emaSeries(double[] data, int period) {
        double[] result = new double[data.length];

        if (data.length == 0) {
            return result;
        }

        double alpha = 2.0 / (period + 1.0);
        result[0] = data[0];

        for (int i = 1; i < data.length; i++) {
            result[i] = alpha * data[i] +
                (1.0 - alpha) * result[i - 1];
        }

        return result;
    }

    private double calculateRsi(double[] data, int period) {
        if (data.length <= period) {
            return 50.0;
        }

        double gain = 0.0;
        double loss = 0.0;

        int start = data.length - period;

        for (int i = start; i < data.length; i++) {
            double change = data[i] - data[i - 1];

            if (change > 0) {
                gain += change;
            } else {
                loss -= change;
            }
        }

        double averageGain = gain / period;
        double averageLoss = loss / period;

        if (averageLoss == 0) {
            return averageGain == 0 ? 50.0 : 100.0;
        }

        double rs = averageGain / averageLoss;
        return 100.0 - (100.0 / (1.0 + rs));
    }

    private void updateMode() {
        modeLabel.setText(
            otc
                ? "MODE: OTC — separate platform feed required"
                : "MODE: LIVE MARKET — Twelve Data"
        );

        status.setText(
            otc
                ? "OTC data source is not connected."
                : "Ready to request LIVE market data."
        );
    }

    private TextView section(String s) {
        return text(s, 12, GREEN, true);
    }

    private TextView text(String s, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(size);
        t.setTextColor(color);

        if (bold) {
            t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        }

        t.setGravity(Gravity.CENTER_VERTICAL);
        return t;
    }

    private Button button(String s) {
        Button b = new Button(this);
        b.setText(s);
        b.setTextColor(Color.WHITE);
        b.setAllCaps(false);
        b.setBackgroundTintList(
            android.content.res.ColorStateList.valueOf(PANEL)
        );
        return b;
    }

    private View card(View v) {
        LinearLayout box = new LinearLayout(this);
        box.setPadding(dp(12), dp(8), dp(12), dp(8));
        box.setBackgroundColor(PANEL);
        box.addView(v, new LinearLayout.LayoutParams(-1, -2));
        return box;
    }

    private void addGap(LinearLayout root, int h) {
        View gap = new View(this);
        root.addView(gap, new LinearLayout.LayoutParams(1, dp(h)));
    }

    private int dp(int x) {
        return (int) (
            x * getResources().getDisplayMetrics().density + 0.5f
        );
    }
}
