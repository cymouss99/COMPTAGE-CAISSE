package fr.comptagecaisse.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.util.Locale;

public class MainActivity extends Activity {
    private final int navy = Color.rgb(20, 32, 48);
    private final int blue = Color.rgb(35, 112, 220);
    private final int green = Color.rgb(35, 160, 90);
    private final int red = Color.rgb(210, 55, 55);
    private final String[] noteNames = {"50 €", "20 €", "10 €", "5 €"};
    private final int[] noteCents = {5000, 2000, 1000, 500};
    private final int[] noteColors = {0xffe6a23c, 0xff4b9bd5, 0xffd96b5f, 0xffaeb7c2};
    private final String[] coinNames = {"2 €", "1 €", "0,50 €", "0,20 €", "0,10 €", "0,05 €", "0,02 €", "0,01 €"};
    private final int[] coinCents = {200, 100, 50, 20, 10, 5, 2, 1};
    private final int[] coinColors = {0xffffd45c, 0xffd9dce1, 0xffffd45c, 0xffd9dce1, 0xffffd45c, 0xffd9dce1, 0xffffd45c, 0xffd9dce1};

    private int tab = 0;
    private int selected = 0;
    private long[] noteQty = new long[4];
    private long[] coinQty = new long[8];
    private String currentInput = "";
    private LinearLayout root, tabs, rows;
    private TextView notesTab, coinsTab, noteTotal, coinTotal, grandTotal, inputDisplay;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(navy);
        getWindow().setNavigationBarColor(navy);
        buildUi();
        render();
    }

    private void buildUi() {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(14), dp(12), dp(14), dp(10));
        root.setBackgroundColor(0xfff3f5f8);
        setContentView(root);

        tabs = new LinearLayout(this);
        tabs.setOrientation(LinearLayout.HORIZONTAL);
        tabs.setBackground(round(0xffe1e6ed, 14));
        tabs.setPadding(dp(4), dp(4), dp(4), dp(4));
        root.addView(tabs, new LinearLayout.LayoutParams(-1, dp(52)));
        notesTab = tabButton("💶  BILLETS");
        coinsTab = tabButton("🪙  PIÈCES");
        tabs.addView(notesTab, new LinearLayout.LayoutParams(0, -1, 1));
        tabs.addView(coinsTab, new LinearLayout.LayoutParams(0, -1, 1));

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(false);
        LinearLayout.LayoutParams scrollLp = new LinearLayout.LayoutParams(-1, 0, 1);
        scrollLp.topMargin = dp(10);
        root.addView(scroll, scrollLp);
        rows = new LinearLayout(this);
        rows.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(rows);

        LinearLayout totals = new LinearLayout(this);
        totals.setOrientation(LinearLayout.VERTICAL);
        totals.setPadding(dp(12), dp(8), dp(12), dp(8));
        totals.setBackground(round(Color.WHITE, 14));
        LinearLayout.LayoutParams totalLp = new LinearLayout.LayoutParams(-1, -2);
        totalLp.topMargin = dp(8);
        root.addView(totals, totalLp);
        noteTotal = totalLine("Total billets : 0,00 €", false);
        coinTotal = totalLine("Total pièces : 0,00 €", false);
        grandTotal = totalLine("SOMME : 0,00 €", true);
        totals.addView(noteTotal);
        totals.addView(coinTotal);
        totals.addView(grandTotal);

        inputDisplay = new TextView(this);
        inputDisplay.setText("Quantité : 0");
        inputDisplay.setTextColor(navy);
        inputDisplay.setTextSize(18);
        inputDisplay.setTypeface(null, Typeface.BOLD);
        inputDisplay.setGravity(Gravity.CENTER);
        inputDisplay.setBackground(round(Color.WHITE, 12));
        LinearLayout.LayoutParams displayLp = new LinearLayout.LayoutParams(-1, dp(42));
        displayLp.topMargin = dp(8);
        root.addView(inputDisplay, displayLp);

        String[][] keys = {{"7","8","9"},{"4","5","6"},{"1","2","3"},{"❌","0","✓"}};
        for (int r = 0; r < keys.length; r++) {
            LinearLayout line = new LinearLayout(this);
            line.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams lineLp = new LinearLayout.LayoutParams(-1, dp(48));
            lineLp.topMargin = dp(5);
            root.addView(line, lineLp);
            for (String key : keys[r]) {
                Button b = keyButton(key);
                LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, -1, 1);
                p.setMargins(dp(3), 0, dp(3), 0);
                line.addView(b, p);
            }
        }
        Button clearAll = new Button(this);
        clearAll.setText("EFFACER TOUT");
        clearAll.setTextColor(Color.WHITE);
        clearAll.setTextSize(14);
        clearAll.setTypeface(null, Typeface.BOLD);
        clearAll.setBackground(round(red, 12));
        LinearLayout.LayoutParams clearLp = new LinearLayout.LayoutParams(-1, dp(42));
        clearLp.topMargin = dp(6);
        root.addView(clearAll, clearLp);
        clearAll.setOnClickListener(v -> new AlertDialog.Builder(this)
            .setTitle("Effacer le comptage ?")
            .setMessage("Toutes les quantités et tous les totaux seront remis à zéro.")
            .setNegativeButton("ANNULER", (d,w) -> {})
            .setPositiveButton("EFFACER", (d,w) -> {
                noteQty = new long[4]; coinQty = new long[8]; currentInput = ""; selected = 0; render();
            }).show());
    }

    private TextView tabButton(String label) {
        TextView t = new TextView(this);
        t.setText(label); t.setTextSize(15); t.setTypeface(null, Typeface.BOLD);
        t.setGravity(Gravity.CENTER); t.setTextColor(navy);
        t.setOnClickListener(v -> { commitCurrent(); tab = (t == notesTab ? 0 : 1); selected = 0; currentInput = ""; render(); });
        return t;
    }

    private TextView totalLine(String text, boolean strong) {
        TextView t = new TextView(this);
        t.setText(text); t.setTextColor(strong ? blue : 0xff526071);
        t.setTextSize(strong ? 21 : 15);
        t.setTypeface(null, strong ? Typeface.BOLD : Typeface.NORMAL);
        t.setPadding(0, dp(3), 0, dp(3));
        return t;
    }

    private Button keyButton(String key) {
        Button b = new Button(this);
        b.setText(key); b.setTextSize(key.equals("✓") ? 23 : 20);
        b.setTypeface(null, Typeface.BOLD);
        int color = key.equals("✓") ? green : key.equals("❌") ? red : Color.WHITE;
        b.setTextColor(key.equals("✓") || key.equals("❌") ? Color.WHITE : navy);
        b.setBackground(round(color, 12));
        b.setPadding(0, 0, 0, 0);
        b.setOnClickListener(v -> {
            if (key.equals("✓")) validateEntry();
            else if (key.equals("❌")) {
                currentInput = "";
                render();
            } else {
                if (currentInput.length() < 7) currentInput = currentInput.equals("0") ? key : currentInput + key;
                render();
            }
        });
        return b;
    }

    private void render() {
        notesTab.setBackground(round(tab == 0 ? Color.WHITE : 0x00ffffff, 11));
        coinsTab.setBackground(round(tab == 1 ? Color.WHITE : 0x00ffffff, 11));
        String[] names = tab == 0 ? noteNames : coinNames;
        int[] cents = tab == 0 ? noteCents : coinCents;
        int[] colors = tab == 0 ? noteColors : coinColors;
        long[] quantities = tab == 0 ? noteQty : coinQty;
        if (selected >= names.length) selected = 0;
        rows.removeAllViews();
        for (int i = 0; i < names.length; i++) {
            final int index = i;
            LinearLayout row = new LinearLayout(this);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(9), dp(7), dp(9), dp(7));
            row.setBackground(round(i == selected ? 0xffe7f0ff : Color.WHITE, 12));
            LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(-1, dp(62));
            rowLp.bottomMargin = dp(6);
            rows.addView(row, rowLp);

            TextView illustration = new TextView(this);
            illustration.setText(tab == 0 ? "€" : "●");
            illustration.setTextSize(tab == 0 ? 21 : 24);
            illustration.setTypeface(null, Typeface.BOLD);
            illustration.setTextColor(tab == 0 ? Color.WHITE : 0xff8a6b22);
            illustration.setGravity(Gravity.CENTER);
            illustration.setBackground(round(colors[i], 9));
            row.addView(illustration, new LinearLayout.LayoutParams(dp(42), dp(42)));

            TextView denomination = new TextView(this);
            denomination.setText(names[i]);
            denomination.setTextSize(18);
            denomination.setTypeface(null, Typeface.BOLD);
            denomination.setTextColor(navy);
            denomination.setPadding(dp(12), 0, 0, 0);
            row.addView(denomination, new LinearLayout.LayoutParams(0, -2, 1));

            long qty = quantities[i];
            if (i == selected && !currentInput.isEmpty()) {
                try { qty = Long.parseLong(currentInput); } catch (Exception ignored) {}
            }
            TextView count = new TextView(this);
            count.setText("× " + qty);
            count.setTextSize(15);
            count.setTextColor(0xff526071);
            count.setGravity(Gravity.CENTER);
            row.addView(count, new LinearLayout.LayoutParams(dp(62), -2));

            TextView subtotal = new TextView(this);
            subtotal.setText(money(qty * cents[i]));
            subtotal.setTextSize(15);
            subtotal.setTypeface(null, Typeface.BOLD);
            subtotal.setTextColor(blue);
            subtotal.setGravity(Gravity.RIGHT | Gravity.CENTER_VERTICAL);
            row.addView(subtotal, new LinearLayout.LayoutParams(dp(92), -2));
            row.setOnClickListener(v -> { commitCurrent(); selected = index; currentInput = ""; render(); });
        }

        long notes = total(noteQty, noteCents);
        long coins = total(coinQty, coinCents);
        long preview = 0;
        if (!currentInput.isEmpty()) {
            try { preview = Long.parseLong(currentInput) * cents[selected]; } catch (Exception ignored) {}
        }
        if (tab == 0) notes += preview; else coins += preview;
        noteTotal.setText("Total billets : " + money(notes));
        coinTotal.setText("Total pièces : " + money(coins));
        grandTotal.setText("SOMME : " + money(notes + coins));
        inputDisplay.setText("Quantité : " + (currentInput.isEmpty() ? "0" : currentInput) + "     " + names[selected]);
    }

    private void commitCurrent() {
        if (currentInput.isEmpty()) return;
        long value = 0;
        try { value = Long.parseLong(currentInput); } catch (Exception ignored) {}
        if (tab == 0) noteQty[selected] = value; else coinQty[selected] = value;
        currentInput = "";
    }

    private void validateEntry() {
        commitCurrent();
        int max = tab == 0 ? noteNames.length : coinNames.length;
        if (selected < max - 1) selected++;
        render();
    }

    private long total(long[] quantities, int[] cents) {
        long sum = 0;
        for (int i = 0; i < quantities.length; i++) sum += quantities[i] * cents[i];
        return sum;
    }

    private String money(long cents) {
        return String.format(Locale.FRANCE, "%,.2f €", cents / 100.0).replace('\u00a0', ' ');
    }

    private GradientDrawable round(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color); d.setCornerRadius(dp(radius));
        return d;
    }

    private int dp(int value) { return (int)(value * getResources().getDisplayMetrics().density + 0.5f); }
}
