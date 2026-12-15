package com.nexus.gpttrade;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.*;

public class MainActivity extends Activity {
    private final int BG = Color.rgb(9,14,19), PANEL = Color.rgb(23,32,40);
    private final int GREEN = Color.rgb(53,214,160), MUTED = Color.rgb(160,174,185);
    private TextView status, modeLabel, assetLabel, timeframeLabel;
    private boolean otc = false;
    private String asset = "EUR/USD";
    private String timeframe = "1m";

    @Override public void onCreate(Bundle state) {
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

        TextView brand = text("NEXUS  GPT TRADE", 24, Color.WHITE, true);
        root.addView(brand);
        TextView subtitle = text("MULTI-PLATFORM MARKET ANALYZER", 11, GREEN, true);
        root.addView(subtitle);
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
        live.setOnClickListener(v -> { otc = false; updateMode(); });
        otcBtn.setOnClickListener(v -> { otc = true; updateMode(); });

        addGap(root, 18);
        root.addView(section("MARKET"));
        Spinner assets = new Spinner(this);
        String[] choices = {"EUR/USD", "GBP/USD", "USD/JPY", "AUD/USD", "BTC/USD", "ETH/USD"};
        assets.setAdapter(new ArrayAdapter<String>(this, android.R.layout.simple_spinner_dropdown_item, choices));
        assets.setSelection(0);
        assets.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            public void onNothingSelected(android.widget.AdapterView<?> p) {}
            public void onItemSelected(android.widget.AdapterView<?> p, View v, int pos, long id) {
                asset = choices[pos]; assetLabel.setText("Selected: " + asset);
            }
        });
        root.addView(card(assets));
        assetLabel = text("Selected: EUR/USD", 12, MUTED, false);
        root.addView(assetLabel);

        addGap(root, 14);
        root.addView(section("TIMEFRAME"));
        Spinner times = new Spinner(this);
        String[] periods = {"5s", "15s", "30s", "1m", "5m", "15m"};
        times.setAdapter(new ArrayAdapter<String>(this, android.R.layout.simple_spinner_dropdown_item, periods));
        times.setSelection(3);
        times.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            public void onNothingSelected(android.widget.AdapterView<?> p) {}
            public void onItemSelected(android.widget.AdapterView<?> p, View v, int pos, long id) {
                timeframe = periods[pos];
            }
        });
        root.addView(card(times));

        addGap(root, 18);
        root.addView(section("ANALYSIS ENGINE"));
        TextView indicators = text("EMA 50 / EMA 200     •     RSI     •     MACD\nTrend     •     Momentum     •     Volatility", 14, Color.WHITE, false);
        indicators.setPadding(dp(14), dp(16), dp(14), dp(16));
        root.addView(card(indicators));

        addGap(root, 18);
        Button analyze = button("ANALYZE MARKET");
        root.addView(analyze, new LinearLayout.LayoutParams(-1, dp(54)));
        status = text("Waiting for a verified price feed. No signal generated.", 14, MUTED, false);
        status.setPadding(dp(4), dp(16), dp(4), dp(16));
        root.addView(status);
        analyze.setOnClickListener(v -> status.setText(
            "DATA SOURCE NOT CONNECTED\nConnect a legitimate live/OTC price feed before generating CALL or PUT. This build does not invent prices or signals."
        ));

        addGap(root, 12);
        TextView note = text("Important: OTC prices are platform-specific. A universal OTC feed is not assumed. Signals are analysis only, not guaranteed outcomes.", 12, MUTED, false);
        root.addView(card(note));

        setContentView(scroll);
    }

    private void updateMode() {
        modeLabel.setText(otc ? "MODE: OTC — platform feed required" : "MODE: LIVE MARKET — feed required");
    }
    private TextView section(String s) { return text(s, 12, GREEN, true); }
    private TextView text(String s, int size, int color, boolean bold) {
        TextView t = new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        t.setGravity(Gravity.CENTER_VERTICAL); return t;
    }
    private Button button(String s) {
        Button b = new Button(this); b.setText(s); b.setTextColor(Color.WHITE);
        b.setAllCaps(false); b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(PANEL));
        return b;
    }
    private View card(View v) {
        LinearLayout box = new LinearLayout(this); box.setPadding(dp(12), dp(8), dp(12), dp(8));
        box.setBackgroundColor(PANEL); box.addView(v, new LinearLayout.LayoutParams(-1, -2)); return box;
    }
    private void addGap(LinearLayout root, int h) {
        View gap = new View(this); root.addView(gap, new LinearLayout.LayoutParams(1, dp(h)));
    }
    private int dp(int x) { return (int)(x * getResources().getDisplayMetrics().density + 0.5f); }
}
