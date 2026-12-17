package fr.comptagecaisse.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.res.Configuration;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.util.Locale;

public class MainActivity extends Activity {
    private static final int BLACK = Color.BLACK;
    private static final int PANEL = 0xff171717;
    private static final int SELECTED = 0xff202f43;
    private static final int BLUE = 0xff65adff;
    private static final int GREEN = 0xff16864d;
    private static final int RED = 0xffbd3434;
    private static final int MUTED = 0xffb7b7b7;

    private final String[] noteNames = {"50 €", "20 €", "10 €", "5 €"};
    private final int[] noteCents = {5000, 2000, 1000, 500};
    private final String[] coinNames = {"2 €", "1 €", "0,50 €", "0,20 €", "0,10 €", "0,05 €", "0,02 €", "0,01 €"};
    private final int[] coinCents = {200, 100, 50, 20, 10, 5, 2, 1};

    private int tab = 0, selected = 0;
    private long[] noteQty = new long[4], coinQty = new long[8];
    private String currentInput = "";
    private TextView notesTab, coinsTab, inputDisplay, sumDisplay;
    private GridLayout denominations;
    private SharedPreferences savedCounts;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        savedCounts = getSharedPreferences("comptage_caisse", MODE_PRIVATE);
        Window window = getWindow();
        window.setStatusBarColor(BLACK);
        window.setNavigationBarColor(BLACK);
        window.getDecorView().setSystemUiVisibility(0);
        if (Build.VERSION.SDK_INT >= 30) window.setDecorFitsSystemWindows(true);

        if (state != null) {
            tab = state.getInt("tab", 0);
            selected = state.getInt("selected", 0);
            currentInput = state.getString("input", "");
            long[] n = state.getLongArray("notes");
            long[] c = state.getLongArray("coins");
            if (n != null && n.length == 4) noteQty = n;
            if (c != null && c.length == 8) coinQty = c;
        } else {
            tab = savedCounts.getInt("tab", 0);
            selected = savedCounts.getInt("selected", 0);
            currentInput = savedCounts.getString("input", "");
            for (int i = 0; i < noteQty.length; i++) noteQty[i] = savedCounts.getLong("note_" + i, 0);
            for (int i = 0; i < coinQty.length; i++) coinQty[i] = savedCounts.getLong("coin_" + i, 0);
        }
        buildUi();
        render();
    }

    @Override protected void onSaveInstanceState(Bundle out) {
        out.putInt("tab", tab);
        out.putInt("selected", selected);
        out.putString("input", currentInput);
        out.putLongArray("notes", noteQty);
        out.putLongArray("coins", coinQty);
        super.onSaveInstanceState(out);
    }

    private void buildUi() {
        boolean landscape = getResources().getConfiguration().orientation == Configuration.ORIENTATION_LANDSCAPE;
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(landscape ? LinearLayout.HORIZONTAL : LinearLayout.VERTICAL);
        root.setPadding(dp(10), dp(7), dp(10), dp(7));
        root.setBackgroundColor(BLACK);
        root.setGravity(Gravity.CENTER);
        setContentView(root);

        LinearLayout left = new LinearLayout(this);
        left.setOrientation(LinearLayout.VERTICAL);
        LinearLayout right = new LinearLayout(this);
        right.setOrientation(LinearLayout.VERTICAL);

        if (landscape) {
            root.addView(left, new LinearLayout.LayoutParams(0, -1, 1.25f));
            LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(0, -1, 0.85f);
            rp.leftMargin = dp(10);
            root.addView(right, rp);
        } else {
            root.addView(left, new LinearLayout.LayoutParams(-1, 0, 1f));
            root.addView(right, new LinearLayout.LayoutParams(-1, -2));
        }

        LinearLayout tabs = new LinearLayout(this);
        tabs.setOrientation(LinearLayout.HORIZONTAL);
        tabs.setPadding(dp(3), dp(3), dp(3), dp(3));
        tabs.setBackground(round(PANEL, 12));
        left.addView(tabs, new LinearLayout.LayoutParams(-1, dp(44)));
        notesTab = tabButton("BILLETS", 0);
        coinsTab = tabButton("PIÈCES", 1);
        tabs.addView(notesTab, new LinearLayout.LayoutParams(0, -1, 1));
        tabs.addView(coinsTab, new LinearLayout.LayoutParams(0, -1, 1));

        sumDisplay = new TextView(this);
        sumDisplay.setTextColor(BLUE);
        sumDisplay.setTextSize(landscape ? 19 : 21);
        sumDisplay.setTypeface(null, Typeface.BOLD);
        sumDisplay.setGravity(Gravity.CENTER);
        sumDisplay.setBackground(round(0xff101d2b, 10));
        LinearLayout.LayoutParams sumLp = new LinearLayout.LayoutParams(-1, dp(landscape ? 42 : 46));
        sumLp.topMargin = dp(6);
        left.addView(sumDisplay, sumLp);

        denominations = new GridLayout(this);
        denominations.setColumnCount(2);
        denominations.setUseDefaultMargins(false);
        LinearLayout.LayoutParams gridLp = new LinearLayout.LayoutParams(-1, 0, 1);
        gridLp.topMargin = dp(7);
        left.addView(denominations, gridLp);

        inputDisplay = new TextView(this);
        inputDisplay.setTextColor(BLUE);
        inputDisplay.setTextSize(18);
        inputDisplay.setTypeface(null, Typeface.BOLD);
        inputDisplay.setGravity(Gravity.CENTER);
        inputDisplay.setBackground(round(PANEL, 9));
        right.addView(inputDisplay, new LinearLayout.LayoutParams(-1, dp(38)));

        String[][] keys = {{"7","8","9"},{"4","5","6"},{"1","2","3"},{"⌫","0","✓"}};
        for (String[] row : keys) {
            LinearLayout line = new LinearLayout(this);
            line.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams lineLp = new LinearLayout.LayoutParams(-1, dp(landscape ? 0 : 42));
            if (landscape) lineLp.height = 0;
            lineLp.topMargin = dp(4);
            if (landscape) lineLp.weight = 1;
            right.addView(line, lineLp);
            for (String key : row) {
                Button b = keyButton(key);
                LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(0, -1, 1);
                bp.setMargins(dp(2), 0, dp(2), 0);
                line.addView(b, bp);
            }
        }

        Button viewCount = new Button(this);
        viewCount.setText("VOIR COMPTAGE");
        viewCount.setTextColor(Color.WHITE);
        viewCount.setTextSize(13);
        viewCount.setTypeface(null, Typeface.BOLD);
        viewCount.setAllCaps(false);
        viewCount.setBackground(round(0xff24517a, 9));
        LinearLayout.LayoutParams viewLp = new LinearLayout.LayoutParams(-1, dp(landscape ? 36 : 38));
        viewLp.topMargin = dp(5);
        right.addView(viewCount, viewLp);
        viewCount.setOnClickListener(v -> showCountDialog());

        Button clearAll = new Button(this);
        clearAll.setText("EFFACER TOUT");
        clearAll.setTextColor(Color.WHITE);
        clearAll.setTextSize(13);
        clearAll.setTypeface(null, Typeface.BOLD);
        clearAll.setAllCaps(false);
        clearAll.setBackground(round(0xff454545, 9));
        LinearLayout.LayoutParams clearLp = new LinearLayout.LayoutParams(-1, dp(landscape ? 38 : 36));
        clearLp.topMargin = dp(5);
        right.addView(clearAll, clearLp);
        clearAll.setOnClickListener(v -> new AlertDialog.Builder(this)
            .setTitle("Effacer le comptage ?")
            .setMessage("Toutes les quantités seront remises à zéro.")
            .setNegativeButton("ANNULER", (d,w) -> {})
            .setPositiveButton("EFFACER", (d,w) -> {
                noteQty = new long[4];
                coinQty = new long[8];
                currentInput = "";
                selected = 0;
                saveCounts();
                render();
            }).show());
    }

    private TextView tabButton(String label, int which) {
        TextView t = new TextView(this);
        t.setText(label);
        t.setTextSize(14);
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
        b.setTextSize(key.equals("✓") ? 21 : 18);
        b.setTypeface(null, Typeface.BOLD);
        b.setTextColor(Color.WHITE);
        b.setPadding(0, 0, 0, 0);
        b.setAllCaps(false);
        b.setBackground(round(key.equals("✓") ? GREEN : key.equals("⌫") ? RED : PANEL, 9));
        b.setOnClickListener(v -> {
            if (key.equals("✓")) validateEntry();
            else if (key.equals("⌫")) {
                if (!currentInput.isEmpty()) currentInput = currentInput.substring(0, currentInput.length() - 1);
                saveCounts();
                render();
            } else {
                if (currentInput.length() < 7) currentInput = currentInput.equals("0") ? key : currentInput + key;
                saveCounts();
                render();
            }
        });
        return b;
    }

    private void render() {
        notesTab.setBackground(round(tab == 0 ? SELECTED : PANEL, 9));
        coinsTab.setBackground(round(tab == 1 ? SELECTED : PANEL, 9));
        String[] names = tab == 0 ? noteNames : coinNames;
        int[] cents = tab == 0 ? noteCents : coinCents;
        long[] quantities = tab == 0 ? noteQty : coinQty;
        if (selected >= names.length) selected = 0;
        denominations.removeAllViews();
        denominations.setRowCount(names.length / 2);
        for (int i = 0; i < names.length; i++) addDenomination(i, names, cents, quantities);
        inputDisplay.setText((currentInput.isEmpty() ? "0" : currentInput) + "     " + names[selected]);
        sumDisplay.setText("TOTAL GÉNÉRAL   " + money(totalCents()));
    }

    private void addDenomination(int index, String[] names, int[] cents, long[] quantities) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER);
        card.setPadding(dp(3), dp(3), dp(3), dp(3));
        card.setBackground(round(index == selected ? SELECTED : PANEL, 9));
        GridLayout.LayoutParams lp = new GridLayout.LayoutParams(
            GridLayout.spec(index / 2, 1, 1f), GridLayout.spec(index % 2, 1, 1f));
        lp.width = 0;
        lp.height = 0;
        lp.setMargins(dp(3), dp(3), dp(3), dp(3));
        denominations.addView(card, lp);

        TextView value = new TextView(this);
        value.setText(names[index]);
        value.setTextColor(Color.WHITE);
        value.setTextSize(18);
        value.setTypeface(null, Typeface.BOLD);
        value.setGravity(Gravity.CENTER);
        card.addView(value);

        long qty = quantities[index];
        if (index == selected && !currentInput.isEmpty()) {
            try { qty = Long.parseLong(currentInput); } catch (Exception ignored) {}
        }
        TextView detail = new TextView(this);
        detail.setText("× " + qty + "   " + money(qty * cents[index]));
        detail.setTextColor(index == selected ? BLUE : MUTED);
        detail.setTextSize(12);
        detail.setGravity(Gravity.CENTER);
        card.addView(detail);
        card.setOnClickListener(v -> {
            commitCurrent();
            selected = index;
            render();
        });
    }

    private void showCountDialog() {
        // Inclure la saisie non encore validée dans le récapitulatif.
        commitCurrent();
        render();

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(16), dp(8), dp(16), dp(8));
        content.setBackgroundColor(0xff101010);

        addSummarySection(content, "BILLETS", noteNames, noteCents, noteQty);
        addSummarySection(content, "PIÈCES", coinNames, coinCents, coinQty);

        TextView total = new TextView(this);
        total.setText("TOTAL GÉNÉRAL     " + money(totalCents()));
        total.setTextColor(BLUE);
        total.setTextSize(19);
        total.setTypeface(null, Typeface.BOLD);
        total.setGravity(Gravity.CENTER);
        total.setPadding(0, dp(14), 0, dp(10));
        content.addView(total, new LinearLayout.LayoutParams(-1, -2));

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.addView(content);
        new AlertDialog.Builder(this)
            .setTitle("Détail du comptage")
            .setView(scroll)
            .setPositiveButton("FERMER", (dialog, which) -> {})
            .show();
    }

    private void addSummarySection(LinearLayout parent, String title, String[] names, int[] cents, long[] quantities) {
        TextView heading = new TextView(this);
        heading.setText(title);
        heading.setTextColor(BLUE);
        heading.setTextSize(16);
        heading.setTypeface(null, Typeface.BOLD);
        heading.setPadding(0, dp(12), 0, dp(7));
        parent.addView(heading);

        for (int i = 0; i < names.length; i++) {
            LinearLayout line = new LinearLayout(this);
            line.setOrientation(LinearLayout.HORIZONTAL);
            line.setGravity(Gravity.CENTER_VERTICAL);
            line.setPadding(dp(10), dp(8), dp(10), dp(8));
            line.setBackground(round(PANEL, 7));
            LinearLayout.LayoutParams lineLp = new LinearLayout.LayoutParams(-1, -2);
            lineLp.bottomMargin = dp(4);
            parent.addView(line, lineLp);

            TextView denomination = new TextView(this);
            denomination.setText(names[i]);
            denomination.setTextColor(Color.WHITE);
            denomination.setTextSize(16);
            denomination.setTypeface(null, Typeface.BOLD);
            line.addView(denomination, new LinearLayout.LayoutParams(0, -2, 1));

            TextView quantity = new TextView(this);
            quantity.setText("× " + quantities[i]);
            quantity.setTextColor(MUTED);
            quantity.setTextSize(15);
            quantity.setGravity(Gravity.CENTER);
            line.addView(quantity, new LinearLayout.LayoutParams(dp(75), -2));

            TextView amount = new TextView(this);
            amount.setText(money(quantities[i] * cents[i]));
            amount.setTextColor(BLUE);
            amount.setTextSize(15);
            amount.setGravity(Gravity.RIGHT | Gravity.CENTER_VERTICAL);
            line.addView(amount, new LinearLayout.LayoutParams(dp(105), -2));
        }
    }

    private void commitCurrent() {
        if (currentInput.isEmpty()) return;
        long value = 0;
        try { value = Long.parseLong(currentInput); } catch (Exception ignored) {}
        if (tab == 0) noteQty[selected] = value;
        else coinQty[selected] = value;
        currentInput = "";
        saveCounts();
    }

    @Override protected void onPause() {
        saveCounts();
        super.onPause();
    }

    private void saveCounts() {
        if (savedCounts == null) return;
        SharedPreferences.Editor editor = savedCounts.edit();
        editor.putInt("tab", tab);
        editor.putInt("selected", selected);
        editor.putString("input", currentInput);
        for (int i = 0; i < noteQty.length; i++) editor.putLong("note_" + i, noteQty[i]);
        for (int i = 0; i < coinQty.length; i++) editor.putLong("coin_" + i, coinQty[i]);
        editor.apply();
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
            long live = 0;
            try { live = Long.parseLong(currentInput); } catch (Exception ignored) {}
            if (tab == 0) total += (live - noteQty[selected]) * noteCents[selected];
            else total += (live - coinQty[selected]) * coinCents[selected];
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
