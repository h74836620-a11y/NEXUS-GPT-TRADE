package com.nexus.gpttrade;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.content.res.ColorStateList;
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
import java.util.Locale;

public class MainActivity extends Activity {

    private final int BG = Color.rgb(10, 14, 20);
    private final int PANEL = Color.rgb(20, 27, 37);
    private final int PANEL2 = Color.rgb(27, 36, 47);
    private final int GREEN = Color.rgb(0, 210, 145);
    private final int RED = Color.rgb(245, 83, 100);
    private final int BLUE = Color.rgb(65, 145, 255);
    private final int MUTED = Color.rgb(145, 158, 174);
    private final int WHITE = Color.WHITE;

    private TextView status;
    private TextView priceText;
    private TextView changeText;
    private TextView signalText;
    private TextView signalStrength;
    private TextView ema50Text;
    private TextView ema200Text;
    private TextView rsiText;
    private TextView macdText;
    private TextView scoreText;
    private TextView reasonsText;
    private TextView dataTimeText;

    private EditText apiKeyInput;
    private Button analyzeButton;
    private Spinner assetSpinner;
    private Spinner timeframeSpinner;
    private MarketChart chart;

    private boolean otc = false;
    private String asset = "EUR/USD";
    private String timeframe = "1min";

    @Override
    public void onCreate(Bundle state) {
        super.onCreate(state);

        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);

        buildDashboard();
    }

    private void buildDashboard() {

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(BG);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16), dp(15), dp(16), dp(30));
        scroll.addView(root);

        // HEADER
        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setOrientation(LinearLayout.HORIZONTAL);

        LinearLayout brand = new LinearLayout(this);
        brand.setOrientation(LinearLayout.VERTICAL);

        TextView logo = text("NEXUS", 25, GREEN, true);
        TextView subtitle = text(
            "GPT TRADE  •  MARKET INTELLIGENCE",
            10, MUTED, true
        );

        brand.addView(logo);
        brand.addView(subtitle);

        header.addView(brand,
            new LinearLayout.LayoutParams(0, -2, 1));

        TextView liveBadge = text("● LIVE DATA", 11, GREEN, true);
        liveBadge.setPadding(dp(10), dp(8), dp(10), dp(8));
        liveBadge.setBackground(background(PANEL2, 30));

        header.addView(liveBadge);
        root.addView(header);

        space(root, 22);

        // MARKET TITLE
        root.addView(sectionTitle("MARKET OVERVIEW"));
        space(root, 9);

        LinearLayout selectors = new LinearLayout(this);
        selectors.setOrientation(LinearLayout.HORIZONTAL);

        assetSpinner = spinner(new String[]{
            "EUR/USD", "GBP/USD", "USD/JPY",
            "AUD/USD", "BTC/USD", "ETH/USD"
        });

        timeframeSpinner = spinner(new String[]{
            "1min", "5min", "15min"
        });

        selectors.addView(assetSpinner,
            new LinearLayout.LayoutParams(0, dp(48), 1));

        View divider = new View(this);
        selectors.addView(divider,
            new LinearLayout.LayoutParams(dp(9), 1));

        selectors.addView(timeframeSpinner,
            new LinearLayout.LayoutParams(0, dp(48), 1));

        root.addView(selectors);

        assetSpinner.setOnItemSelectedListener(
            new android.widget.AdapterView.OnItemSelectedListener() {
                public void onNothingSelected(
                    android.widget.AdapterView<?> p) {}

                public void onItemSelected(
                    android.widget.AdapterView<?> p,
                    View v, int pos, long id) {
                    asset = (String) assetSpinner.getSelectedItem();
                }
            }
        );

        timeframeSpinner.setOnItemSelectedListener(
            new android.widget.AdapterView.OnItemSelectedListener() {
                public void onNothingSelected(
                    android.widget.AdapterView<?> p) {}

                public void onItemSelected(
                    android.widget.AdapterView<?> p,
                    View v, int pos, long id) {
                    timeframe =
                        (String) timeframeSpinner.getSelectedItem();
                }
            }
        );

        space(root, 15);

        // PRICE CARD
        LinearLayout priceCard = card();
        priceCard.setPadding(dp(17), dp(17), dp(17), dp(17));

        TextView priceCaption = text(
            "SELECTED MARKET PRICE", 10, MUTED, true
        );
        priceCard.addView(priceCaption);

        priceText = text("--", 31, WHITE, true);
        priceCard.addView(priceText);

        LinearLayout priceInfo = new LinearLayout(this);
        priceInfo.setGravity(Gravity.CENTER_VERTICAL);

        changeText = text(
            "Waiting for market data", 12, MUTED, true
        );

        priceInfo.addView(changeText);
        priceCard.addView(priceInfo);

        space(priceCard, 14);

        TextView source = text(
            "DATA PROVIDER     TWELVE DATA",
            10, GREEN, true
        );
        priceCard.addView(source);

        root.addView(priceCard);

        space(root, 18);

        // CHART
        root.addView(sectionTitle("PRICE CHART"));
        space(root, 9);

        LinearLayout chartCard = card();
        chartCard.setPadding(dp(8), dp(12), dp(8), dp(12));

        LinearLayout chartHeader = new LinearLayout(this);
        chartHeader.setPadding(dp(7), 0, dp(7), dp(8));
        chartHeader.setGravity(Gravity.CENTER_VERTICAL);

        chartHeader.addView(
            text("MARKET MOVEMENT", 11, WHITE, true),
            new LinearLayout.LayoutParams(0, -2, 1)
        );

        chartHeader.addView(
            text("LIVE CANDLES", 9, GREEN, true)
        );

        chartCard.addView(chartHeader);

        chart = new MarketChart();
        chartCard.addView(chart,
            new LinearLayout.LayoutParams(-1, dp(175)));

        root.addView(chartCard);

        space(root, 18);

        // SIGNAL CARD
        root.addView(sectionTitle("NEXUS SIGNAL ENGINE"));
        space(root, 9);

        LinearLayout signalCard = card();
        signalCard.setPadding(dp(17), dp(17), dp(17), dp(17));

        signalCard.addView(
            text("TECHNICAL MARKET BIAS", 10, MUTED, true)
        );

        space(signalCard, 8);

        signalText = text(
            "WAITING FOR DATA", 24, WHITE, true
        );
        signalCard.addView(signalText);

        signalStrength = text(
            "Confluence strength: --", 12, MUTED, false
        );
        signalCard.addView(signalStrength);

        space(signalCard, 12);

        View signalLine = new View(this);
        signalLine.setBackgroundColor(PANEL2);
        signalCard.addView(signalLine,
            new LinearLayout.LayoutParams(-1, dp(1)));

        space(signalCard, 12);

        scoreText = text(
            "INDICATOR SCORE: --", 12, WHITE, true
        );
        signalCard.addView(scoreText);

        reasonsText = text(
            "Run an analysis to view indicator explanations.",
            12, MUTED, false
        );
        reasonsText.setPadding(0, dp(9), 0, 0);
        signalCard.addView(reasonsText);

        root.addView(signalCard);

        space(root, 18);

        // INDICATORS
        root.addView(sectionTitle("TECHNICAL INDICATORS"));
        space(root, 9);

        LinearLayout row1 = new LinearLayout(this);
        row1.setOrientation(LinearLayout.HORIZONTAL);

        ema50Text = metricCard(row1, "EMA 50", "--", BLUE);
        ema200Text = metricCard(row1, "EMA 200", "--", BLUE);

        root.addView(row1);

        space(root, 8);

        LinearLayout row2 = new LinearLayout(this);
        row2.setOrientation(LinearLayout.HORIZONTAL);

        rsiText = metricCard(row2, "RSI 14", "--", GREEN);
        macdText = metricCard(row2, "MACD", "--", GREEN);

        root.addView(row2);

        space(root, 18);

        // API SETTINGS
        root.addView(sectionTitle("DATA CONNECTION"));
        space(root, 9);

        LinearLayout keyCard = card();
        keyCard.setPadding(dp(12), dp(10), dp(12), dp(10));

        TextView keyLabel = text(
            "TWELVE DATA API KEY", 10, MUTED, true
        );
        keyCard.addView(keyLabel);

        apiKeyInput = new EditText(this);
        apiKeyInput.setSingleLine(true);
        apiKeyInput.setTextColor(WHITE);
        apiKeyInput.setHintTextColor(MUTED);
        apiKeyInput.setHint("Enter your API key");
        apiKeyInput.setTextSize(13);
        apiKeyInput.setInputType(
            InputType.TYPE_CLASS_TEXT |
            InputType.TYPE_TEXT_VARIATION_PASSWORD
        );
        apiKeyInput.setBackgroundColor(Color.TRANSPARENT);

        keyCard.addView(apiKeyInput);
        root.addView(keyCard);

        space(root, 15);

        // ANALYZE BUTTON
        analyzeButton = new Button(this);
        analyzeButton.setText("  ANALYZE MARKET  ");
        analyzeButton.setTextColor(BG);
        analyzeButton.setTextSize(14);
        analyzeButton.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        analyzeButton.setAllCaps(false);
        analyzeButton.setBackground(background(GREEN, 12));

        root.addView(analyzeButton,
            new LinearLayout.LayoutParams(-1, dp(54)));

        analyzeButton.setOnClickListener(v -> startAnalysis());

        space(root, 12);

        status = text(
            "●  READY  |  Waiting for verified market data",
            11, MUTED, false
        );
        status.setPadding(dp(5), dp(8), dp(5), dp(8));
        root.addView(status);

        space(root, 18);

        // MARKET SESSIONS
        root.addView(sectionTitle("GLOBAL MARKET SESSIONS"));
        space(root, 9);

        LinearLayout sessionCard = card();
        sessionCard.setPadding(dp(14), dp(14), dp(14), dp(14));

        TextView sessions = text(
            MarketSessionEngine.getReport(),
            12, WHITE, false
        );

        sessionCard.addView(sessions);
        root.addView(sessionCard);

        space(root, 18);

        // FOOTER
        LinearLayout footer = card();
        footer.setPadding(dp(13), dp(13), dp(13), dp(13));

        footer.addView(text(
            "NEXUS GPT TRADE",
            12, GREEN, true
        ));

        footer.addView(text(
            "Analytical assistance only. Indicator agreement is not " +
            "a probability of profit. Market data may be delayed. " +
            "No guaranteed results.",
            10, MUTED, false
        ));

        root.addView(footer);

        setContentView(scroll);
    }

    private void startAnalysis() {

        if (otc) {
            status.setText("OTC DATA SOURCE IS NOT CONNECTED.");
            return;
        }

        final String key =
            apiKeyInput.getText().toString().trim();

        if (key.isEmpty()) {
            status.setText("Please enter your Twelve Data API key.");
            return;
        }

        final String selectedAsset = asset;
        final String selectedTimeframe = timeframe;

        analyzeButton.setEnabled(false);
        analyzeButton.setText("DOWNLOADING MARKET DATA...");
        status.setText("Connecting to Twelve Data...");

        new Thread(() -> {
            HttpURLConnection connection = null;

            try {
                String address =
                    "https://api.twelvedata.com/time_series" +
                    "?symbol=" +
                    URLEncoder.encode(selectedAsset, "UTF-8") +
                    "&interval=" +
                    URLEncoder.encode(selectedTimeframe, "UTF-8") +
                    "&outputsize=250&apikey=" +
                    URLEncoder.encode(key, "UTF-8");

                connection = (HttpURLConnection)
                    new URL(address).openConnection();

                connection.setRequestMethod("GET");
                connection.setConnectTimeout(15000);
                connection.setReadTimeout(20000);

                int code = connection.getResponseCode();

                InputStream stream = code >= 200 && code < 300
                    ? connection.getInputStream()
                    : connection.getErrorStream();

                if (stream == null) {
                    throw new Exception("No response from provider.");
                }

                BufferedReader reader = new BufferedReader(
                    new InputStreamReader(stream)
                );

                StringBuilder body = new StringBuilder();
                String line;

                while ((line = reader.readLine()) != null) {
                    body.append(line);
                }

                reader.close();

                JSONObject json = new JSONObject(body.toString());

                if (json.has("status") &&
                    "error".equalsIgnoreCase(
                        json.optString("status"))) {
                    throw new Exception(
                        json.optString("message", "API error")
                    );
                }

                if (!json.has("values")) {
                    throw new Exception(
                        json.optString("message", "No candle data")
                    );
                }

                JSONArray values = json.getJSONArray("values");
                ArrayList<Double> closes = new ArrayList<>();

                for (int i = values.length() - 1; i >= 0; i--) {
                    JSONObject candle = values.getJSONObject(i);
                    double close = candle.getDouble("close");

                    if (Double.isFinite(close) && close > 0) {
                        closes.add(close);
                    }
                }

                if (closes.size() < 210) {
                    throw new Exception(
                        "Not enough candles for EMA200. Received: " +
                        closes.size()
                    );
                }

                double[] prices = new double[closes.size()];

                for (int i = 0; i < prices.length; i++) {
                    prices[i] = closes.get(i);
                }

                double[] ema50Series = emaSeries(prices, 50);
                double[] ema200Series = emaSeries(prices, 200);
                double[] ema12Series = emaSeries(prices, 12);
                double[] ema26Series = emaSeries(prices, 26);

                double[] macdSeries = new double[prices.length];

                for (int i = 0; i < prices.length; i++) {
                    macdSeries[i] =
                        ema12Series[i] - ema26Series[i];
                }

                double[] signalSeries = emaSeries(macdSeries, 9);

                int last = prices.length - 1;

                double price = prices[last];
                double ema50 = ema50Series[last];
                double ema200 = ema200Series[last];
                double rsi = calculateRsi(prices, 14);
                double macd = macdSeries[last];
                double macdSignal = signalSeries[last];

                int score = 0;
                StringBuilder reasons = new StringBuilder();

                if (ema50 > ema200) {
                    score += 2;
                    reasons.append("+ EMA50 above EMA200\n");
                } else if (ema50 < ema200) {
                    score -= 2;
                    reasons.append("- EMA50 below EMA200\n");
                }

                if (price > ema50) {
                    score++;
                    reasons.append("+ Price above EMA50\n");
                } else if (price < ema50) {
                    score--;
                    reasons.append("- Price below EMA50\n");
                }

                if (rsi >= 55) {
                    score++;
                    reasons.append("+ RSI bullish momentum\n");
                } else if (rsi <= 45) {
                    score--;
                    reasons.append("- RSI bearish momentum\n");
                } else {
                    reasons.append("= RSI neutral\n");
                }

                if (macd > macdSignal) {
                    score += 2;
                    reasons.append("+ MACD above signal\n");
                } else if (macd < macdSignal) {
                    score -= 2;
                    reasons.append("- MACD below signal\n");
                }

                final int finalScore = score;
                final int strength = Math.abs(score) * 100 / 6;

                final String bias =
                    score >= 4 ? "BUY BIAS" :
                    score <= -4 ? "SELL BIAS" :
                    "WAIT";

                final double finalPrice = price;
                final double finalEma50 = ema50;
                final double finalEma200 = ema200;
                final double finalRsi = rsi;
                final double finalMacd = macd;
                final double finalSignal = macdSignal;
                final double[] chartPrices = prices.clone();
                final String explanation = reasons.toString();

                runOnUiThread(() -> {
                    priceText.setText(
                        String.format(Locale.US, "%.5f", finalPrice)
                    );

                    changeText.setText(
                        selectedAsset + "  •  " +
                        selectedTimeframe + "  •  " +
                        prices.length + " candles"
                    );

                    signalText.setText(bias);
                    signalText.setTextColor(
                        bias.startsWith("BUY") ? GREEN :
                        bias.startsWith("SELL") ? RED : WHITE
                    );

                    signalStrength.setText(
                        "Confluence strength: " + strength + "/100"
                    );

                    scoreText.setText(
                        "INDICATOR SCORE: " + finalScore + "/6"
                    );

                    reasonsText.setText(explanation);

                    ema50Text.setText(
                        String.format(Locale.US, "%.5f", finalEma50)
                    );

                    ema200Text.setText(
                        String.format(Locale.US, "%.5f", finalEma200)
                    );

                    rsiText.setText(
                        String.format(Locale.US, "%.2f", finalRsi)
                    );

                    macdText.setText(
                        String.format(Locale.US, "%.6f", finalMacd)
                    );

                    chart.setPrices(chartPrices);

                    dataTimeText = null;

                    status.setText(
                        "● DATA RECEIVED  |  " + selectedAsset
                    );
                    status.setTextColor(GREEN);

                    analyzeButton.setEnabled(true);
                    analyzeButton.setText("ANALYZE MARKET");
                });

            } catch (Exception e) {
                String message = e.getMessage();

                if (message == null) {
                    message = "Unknown connection error.";
                }

                final String error = message;

                runOnUiThread(() -> {
                    status.setText("DATA REQUEST FAILED\n" + error);
                    status.setTextColor(RED);
                    analyzeButton.setEnabled(true);
                    analyzeButton.setText("ANALYZE MARKET");
                });

            } finally {
                if (connection != null) {
                    connection.disconnect();
                }
            }
        }).start();
    }

    private double[] emaSeries(double[] data, int period) {
        double[] result = new double[data.length];

        if (data.length == 0) return result;

        double alpha = 2.0 / (period + 1.0);
        result[0] = data[0];

        for (int i = 1; i < data.length; i++) {
            result[i] = alpha * data[i] +
                (1.0 - alpha) * result[i - 1];
        }

        return result;
    }

    private double calculateRsi(double[] data, int period) {
        if (data.length <= period) return 50.0;

        double gain = 0;
        double loss = 0;
        int start = data.length - period;

        for (int i = start; i < data.length; i++) {
            double change = data[i] - data[i - 1];

            if (change > 0) gain += change;
            else loss -= change;
        }

        double avgGain = gain / period;
        double avgLoss = loss / period;

        if (avgLoss == 0) {
            return avgGain == 0 ? 50 : 100;
        }

        double rs = avgGain / avgLoss;
        return 100 - (100 / (1 + rs));
    }

    private TextView metricCard(
        LinearLayout parent,
        String title,
        String initial,
        int accent
    ) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(12), dp(13), dp(12), dp(13));
        box.setBackground(background(PANEL, 13));

        TextView label = text(title, 10, MUTED, true);
        TextView value = text(initial, 17, accent, true);

        box.addView(label);
        space(box, 7);
        box.addView(value);

        LinearLayout.LayoutParams params =
            new LinearLayout.LayoutParams(0, dp(77), 1);

        params.setMargins(dp(3), 0, dp(3), 0);
        parent.addView(box, params);

        return value;
    }

    private Spinner spinner(String[] items) {
        Spinner s = new Spinner(this);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
            this,
            android.R.layout.simple_spinner_item,
            items
        );

        adapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        );

        s.setAdapter(adapter);
        s.setBackgroundTintList(ColorStateList.valueOf(GREEN));

        return s;
    }

    private LinearLayout card() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setBackground(background(PANEL, 16));
        return box;
    }

    private TextView sectionTitle(String value) {
        return text(value, 11, GREEN, true);
    }

    private TextView text(
        String value, int size, int color, boolean bold
    ) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);

        if (bold) {
            t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        }

        t.setGravity(Gravity.CENTER_VERTICAL);
        return t;
    }

    private GradientDrawable background(int color, int radius) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(color);
        shape.setCornerRadius(dp(radius));
        return shape;
    }

    private void space(LinearLayout parent, int height) {
        View v = new View(this);
        parent.addView(v,
            new LinearLayout.LayoutParams(1, dp(height)));
    }

    private int dp(int value) {
        return (int) (
            value * getResources().getDisplayMetrics().density + 0.5f
        );
    }

    // Draws the actual downloaded closing prices.
    private class MarketChart extends View {

        private double[] values = new double[0];
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

        MarketChart() {
            super(MainActivity.this);
        }

        void setPrices(double[] prices) {
            int count = Math.min(60, prices.length);
            values = new double[count];

            System.arraycopy(
                prices, prices.length - count,
                values, 0, count
            );

            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);

            float w = getWidth();
            float h = getHeight();

            paint.setColor(Color.rgb(43, 54, 67));
            paint.setStrokeWidth(dp(1));
            paint.setStyle(Paint.Style.STROKE);

            for (int i = 1; i <= 3; i++) {
                float y = h * i / 4f;
                canvas.drawLine(0, y, w, y, paint);
            }

            if (values.length < 2) {
                paint.setColor(MUTED);
                paint.setTextSize(dp(12));
                paint.setStyle(Paint.Style.FILL);
                canvas.drawText(
                    "Waiting for downloaded price candles",
                    dp(10), h / 2, paint
                );
                return;
            }

            double min = values[0];
            double max = values[0];

            for (double value : values) {
                min = Math.min(min, value);
                max = Math.max(max, value);
            }

            double range = max - min;
            if (range == 0) range = Math.abs(max) * 0.001 + 0.000001;

            float left = dp(5);
            float right = w - dp(5);
            float top = dp(8);
            float bottom = h - dp(10);

            Path path = new Path();

            for (int i = 0; i < values.length; i++) {
                float x = left +
                    (right - left) * i / (values.length - 1);

                float y = bottom -
                    (float) ((values[i] - min) / range) *
                    (bottom - top);

                if (i == 0) path.moveTo(x, y);
                else path.lineTo(x, y);
            }

            paint.setColor(
                values[values.length - 1] >= values[0]
                    ? GREEN : RED
            );

            paint.setStrokeWidth(dp(2));
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeJoin(Paint.Join.ROUND);
            paint.setStrokeCap(Paint.Cap.ROUND);

            canvas.drawPath(path, paint);
        }
    }
}
