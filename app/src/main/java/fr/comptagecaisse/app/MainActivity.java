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
import android.widget.TextView;
import java.util.Locale;

public class MainActivity extends Activity {
    private final int bg = 0xff101318;
    private final int panel = 0xff1b222c;
    private final int selectedBg = 0xff263b55;
    private final int blue = 0xff55a5ff;
    private final int green = 0xff239b62;
    private final int red = 0xffc94343;
    private final int muted = 0xffaeb8c5;
    private final String[] noteNames = {"50 €", "20 €", "10 €", "5 €"};
    private final int[] noteCents = {5000, 2000, 1000, 500};
    private final int[] noteColors = {0xffe6a23c, 0xff4b9bd5, 0xffd96b5f, 0xffaeb7c2};
    private final String[] coinNames = {"2 €", "1 €", "0,50 €", "0,20 €", "0,10 €", "0,05 €", "0,02 €", "0,01 €"};
    private final int[] coinCents = {200, 100, 50, 20, 10, 5, 2, 1};

    private int tab = 0, selected = 0;
    private long[] noteQty = new long[4], coinQty = new long[8];
    private String currentInput = "";
    private LinearLayout root, tabs, rows;
    private TextView notesTab, coinsTab, inputDisplay, sumDisplay;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(bg);
        getWindow().setNavigationBarColor(bg);
        getWindow().getDecorView().setSystemUiVisibility(0);
        buildUi();
        render();
    }

    private void buildUi() {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setPadding(dp(12), dp(8), dp(12), dp(8));
        root.setBackgroundColor(bg);
        setContentView(root);

        tabs = new LinearLayout(this);
        tabs.setOrientation(LinearLayout.HORIZONTAL);
        tabs.setBackground(round(panel, 13));
        tabs.setPadding(dp(4), dp(4), dp(4), dp(4));
        root.addView(tabs, new LinearLayout.LayoutParams(-1, dp(48)));
        notesTab = tabButton("BILLETS", 0);
        coinsTab = tabButton("PIÈCES", 1);
        tabs.addView(notesTab, new LinearLayout.LayoutParams(0, -1, 1));
        tabs.addView(coinsTab, new LinearLayout.LayoutParams(0, -1, 1));

        sumDisplay = new TextView(this);
        sumDisplay.setTextColor(blue);
        sumDisplay.setTextSize(20);
        sumDisplay.setTypeface(null, Typeface.BOLD);
        sumDisplay.setGravity(Gravity.CENTER);
        sumDisplay.setBackground(round(0xff263b55, 10));
        LinearLayout.LayoutParams sumLp = new LinearLayout.LayoutParams(-1, dp(44));
        sumLp.topMargin = dp(7);
        root.addView(sumDisplay, sumLp);

        rows = new LinearLayout(this);
        rows.setOrientation(LinearLayout.VERTICAL);
        rows.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams rowsLp = new LinearLayout.LayoutParams(-1, 0, 1);
        rowsLp.topMargin = dp(8);
        rowsLp.bottomMargin = dp(8);
        root.addView(rows, rowsLp);

        inputDisplay = new TextView(this);
        inputDisplay.setTextColor(blue);
        inputDisplay.setTextSize(19);
        inputDisplay.setTypeface(null, Typeface.BOLD);
        inputDisplay.setGravity(Gravity.CENTER);
        inputDisplay.setBackground(round(panel, 10));
        root.addView(inputDisplay, new LinearLayout.LayoutParams(-1, dp(38)));

        String[][] keys = {{"7","8","9"},{"4","5","6"},{"1","2","3"},{"⌫","0","✓"}};
        for (int r = 0; r < keys.length; r++) {
            LinearLayout line = new LinearLayout(this);
            line.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams lineLp = new LinearLayout.LayoutParams(-1, dp(43));
            lineLp.topMargin = dp(4);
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
        clearAll.setTextColor(0xffe1e6ed);
        clearAll.setTextSize(13);
        clearAll.setTypeface(null, Typeface.BOLD);
        clearAll.setAllCaps(false);
        clearAll.setBackground(round(0xff454c56, 10));
        LinearLayout.LayoutParams clearLp = new LinearLayout.LayoutParams(-1, dp(38));
        clearLp.topMargin = dp(5);
        root.addView(clearAll, clearLp);
        clearAll.setOnClickListener(v -> new AlertDialog.Builder(this)
            .setTitle("Effacer le comptage ?")
            .setMessage("Toutes les quantités seront remises à zéro.")
            .setNegativeButton("ANNULER", (d,w) -> {})
            .setPositiveButton("EFFACER", (d,w) -> {
                noteQty = new long[4];
                coinQty = new long[8];
                currentInput = "";
                selected = 0;
                render();
            }).show());
    }

    private TextView tabButton(String label, int which) {
        TextView t = new TextView(this);
        t.setText(label);
        t.setTextSize(15);
        t.setTypeface(null, Typeface.BOLD);
        t.setGravity(Gravity.CENTER);
        t.setTextColor(Color.WHITE);
        t.setOnClickListener(v -> {
            commitCurrent();
            tab = which;
            selected = 0;
            currentInput = "";
            render();
        });
        return t;
    }

    private Button keyButton(String key) {
        Button b = new Button(this);
        b.setText(key);
        b.setTextSize(key.equals("✓") ? 22 : 19);
        b.setTypeface(null, Typeface.BOLD);
        b.setTextColor(Color.WHITE);
        b.setPadding(0, 0, 0, 0);
        b.setAllCaps(false);
        b.setBackground(round(key.equals("✓") ? green : key.equals("⌫") ? red : panel, 10));
        b.setOnClickListener(v -> {
            if (key.equals("✓")) validateEntry();
            else if (key.equals("⌫")) {
                if (!currentInput.isEmpty()) currentInput = currentInput.substring(0, currentInput.length() - 1);
                render();
            } else {
                if (currentInput.length() < 7) currentInput = currentInput.equals("0") ? key : currentInput + key;
                render();
            }
        });
        return b;
    }

    private void render() {
        notesTab.setBackground(round(tab == 0 ? 0xff34465d : panel, 10));
        coinsTab.setBackground(round(tab == 1 ? 0xff34465d : panel, 10));
        String[] names = tab == 0 ? noteNames : coinNames;
        int[] cents = tab == 0 ? noteCents : coinCents;
        long[] quantities = tab == 0 ? noteQty : coinQty;
        if (selected >= names.length) selected = 0;
        rows.removeAllViews();

        if (tab == 0) {
            for (int i = 0; i < names.length; i++) addDenomination(rows, i, names, cents, quantities, true);
        } else {
            for (int i = 0; i < names.length; i++) {
                addDenomination(rows, i, names, cents, quantities, true);
            }
        }

        inputDisplay.setText((currentInput.isEmpty() ? "0" : currentInput) + "     " + names[selected]);
        sumDisplay.setText("SOMME : " + money(totalCents()));
    }

    private void addDenomination(LinearLayout parent, int index, String[] names, int[] cents, long[] quantities, boolean fullWidth) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER);
        card.setPadding(dp(5), dp(4), dp(5), dp(4));
        card.setBackground(round(index == selected ? selectedBg : panel, 10));
        LinearLayout.LayoutParams lp = fullWidth
            ? new LinearLayout.LayoutParams(-1, 0, 1)
            : new LinearLayout.LayoutParams(0, -1, 1);
        if (fullWidth) lp.bottomMargin = dp(5);
        else lp.setMargins(dp(3), 0, dp(3), 0);
        parent.addView(card, lp);

        TextView denomination = new TextView(this);
        denomination.setText(names[index]);
        denomination.setTextColor(Color.WHITE);
        denomination.setTextSize(fullWidth ? 18 : 16);
        denomination.setTypeface(null, Typeface.BOLD);
        denomination.setGravity(Gravity.CENTER);
        card.addView(denomination);

        long qty = quantities[index];
        if (index == selected && !currentInput.isEmpty()) {
            try { qty = Long.parseLong(currentInput); } catch (Exception ignored) {}
        }
        TextView detail = new TextView(this);
        detail.setText("× " + qty + "     " + money(qty * cents[index]));
        detail.setTextColor(index == selected ? blue : muted);
        detail.setTextSize(fullWidth ? 13 : 11);
        detail.setGravity(Gravity.CENTER);
        card.addView(detail);

        card.setOnClickListener(v -> {
            commitCurrent();
            selected = index;
            render();
        });
    }

    private void commitCurrent() {
        if (currentInput.isEmpty()) return;
        long value = 0;
        try { value = Long.parseLong(currentInput); } catch (Exception ignored) {}
        if (tab == 0) noteQty[selected] = value;
        else coinQty[selected] = value;
        currentInput = "";
    }

    private void validateEntry() {
        commitCurrent();
        int max = tab == 0 ? noteNames.length : coinNames.length;
        if (selected < max - 1) selected++;
        render();
    }

    private long totalCents() {
        long total = 0;
        for (int i = 0; i < noteQty.length; i++) total += noteQty[i] * noteCents[i];
        for (int i = 0; i < coinQty.length; i++) total += coinQty[i] * coinCents[i];
        if (!currentInput.isEmpty()) {
            long liveQty = 0;
            try { liveQty = Long.parseLong(currentInput); } catch (Exception ignored) {}
            if (tab == 0) total += (liveQty - noteQty[selected]) * noteCents[selected];
            else total += (liveQty - coinQty[selected]) * coinCents[selected];
        }
        return total;
    }

    private String money(long cents) {
        return String.format(Locale.FRANCE, "%,.2f €", cents / 100.0).replace('\u00a0', ' ');
    }

    private GradientDrawable round(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        return d;
    }

    private int dp(int value) {
        return (int)(value * getResources().getDisplayMetrics().density + 0.5f);
    }
}
