package de.lokal.arbeitszeit;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ContentValues;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;

public class MainActivity extends Activity {
    Store store;
    LinearLayout root;
    YearMonth month = YearMonth.now();
    LocalDate selected = LocalDate.now();
    Handler handler = new Handler();
    TextView running;

    static final int GREEN = 0xff8deeee;
    static final int GREEN_DARK = 0xff8deeee;
    static final int RED = 0xfff3dada;
    static final int BG_LIGHT = 0xfff4fafa;
    static final int CARD_LIGHT = 0xffffffff;
    static final int TEXT_LIGHT = 0xff2f4f4f;
    static final int MUTED_LIGHT = 0xff456e6e;
    static final int CAL_FREE = 0xffeef4f4;
    static final int CAL_GOOD = 0xffc5eeee;
    static final int CAL_LOW = 0xfffff1d6;
    static final int CAL_SELECTED = 0xff79cdcd;
    static final int TILE_BG = 0xffddf5f5;
    static final int BG_DARK = 0xff18231f;
    static final int CARD_DARK = 0xff22302b;
    static final int TEXT_DARK = 0xffeef5f2;
    static final int MUTED_DARK = 0xffb7c7c2;

    static final DateTimeFormatter DT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
    static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    static LocalDateTime local(long t) {
        return LocalDateTime.ofInstant(Instant.ofEpochMilli(t), ZoneId.systemDefault());
    }

    static long epoch(String s) {
        return LocalDateTime.parse(s, DT).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
    }

    static String hm(long ms) {
        long m = Math.abs(ms) / 60000;
        return (ms < 0 ? "−" : "") + String.format(Locale.GERMANY, "%d:%02d", m / 60, m % 60);
    }

    @Override
    public void onCreate(Bundle b) {
        super.onCreate(b);
        store = new Store(this);
        if (!getPreferences(0).contains("accountStart")) {
            getPreferences(0).edit().putString("accountStart", LocalDate.now().withDayOfMonth(1).toString()).apply();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        render();
        handler.removeCallbacks(tick);
        handler.post(tick);
    }

    @Override
    protected void onPause() {
        handler.removeCallbacks(tick);
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        store.close();
        super.onDestroy();
    }

    Runnable tick = new Runnable() {
        public void run() {
            Store.Entry e = store.running();
            if (running != null) {
                running.setText(e == null ? "Keine laufende Arbeitszeit" : "Laufend seit " + local(e.a).format(DT) + " · " + hm(System.currentTimeMillis() - e.a) + " h");
            }
            handler.postDelayed(this, 1000);
        }
    };

    boolean dark() {
        return false; // App uses its own fixed light appearance.
    }

    int dp(int n) {
        return (int) (n * getResources().getDisplayMetrics().density + .5f);
    }

    int bgColor() { return dark() ? BG_DARK : BG_LIGHT; }
    int cardColor() { return dark() ? CARD_DARK : CARD_LIGHT; }
    int textColor() { return dark() ? TEXT_DARK : TEXT_LIGHT; }
    int mutedColor() { return dark() ? MUTED_DARK : MUTED_LIGHT; }
    int tileColor() { return dark() ? 0xff29423d : TILE_BG; }

    GradientDrawable rounded(int fill) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(fill);
        d.setCornerRadius(dp(18));
        return d;
    }

    GradientDrawable rounded(int fill, int stroke) {
        GradientDrawable d = rounded(fill);
        d.setStroke(dp(1), stroke);
        return d;
    }

    LinearLayout col() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }

    LinearLayout row() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.HORIZONTAL);
        return l;
    }

    LinearLayout card(LinearLayout parent) {
        LinearLayout l = col();
        l.setBackground(rounded(cardColor(), dark() ? 0xff334640 : 0xffd4e7e7));
        l.setPadding(dp(14), dp(14), dp(14), dp(14));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.setMargins(0, 0, 0, dp(12));
        parent.addView(l, lp);
        return l;
    }

    TextView text(LinearLayout p, String s, int size) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextColor(textColor());
        t.setTextSize(size);
        t.setPadding(dp(2), dp(2), dp(2), dp(2));
        p.addView(t);
        return t;
    }

    TextView muted(LinearLayout p, String s, int size) {
        TextView t = text(p, s, size);
        t.setTextColor(mutedColor());
        return t;
    }

    Button button(LinearLayout p, String s, Runnable r, boolean weight, int color) {
        Button b = new Button(this);
        b.setText(s);
        b.setAllCaps(false);
        b.setTextSize(16);
        b.setTypeface(Typeface.DEFAULT_BOLD);
        b.setOnClickListener(v -> r.run());
        b.setTextColor(color == RED ? 0xff733e3e : TEXT_LIGHT);
        if (color == GREEN_DARK || color == RED) {
            b.setBackgroundTintList(null);
            android.content.res.ColorStateList ripple = android.content.res.ColorStateList.valueOf(0x22000000);
            b.setBackground(new android.graphics.drawable.RippleDrawable(ripple, rounded(color), rounded(Color.WHITE)));
            b.setStateListAnimator(null);
        } else {
            b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(color != 0 ? color : 0xffddf5f5));
        }
        LinearLayout.LayoutParams lp = weight ? new LinearLayout.LayoutParams(0, dp(56), 1) : new LinearLayout.LayoutParams(-1, -2);
        if (!weight) lp.setMargins(0, 0, 0, dp(8));
        p.addView(b, lp);
        return b;
    }

    Button tile(LinearLayout p, String title, String subtitle, Runnable r) {
        Button b = new Button(this);
        b.setAllCaps(false);
        b.setText(title + "\n" + subtitle);
        b.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
        b.setMinHeight(dp(88));
        b.setTextSize(15);
        b.setTypeface(Typeface.DEFAULT_BOLD);
        b.setTextColor(textColor());
        b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(tileColor()));
        b.setPadding(dp(14), dp(10), dp(14), dp(10));
        b.setOnClickListener(v -> r.run());
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -2, 1);
        lp.setMargins(dp(4), dp(4), dp(4), dp(4));
        p.addView(b, lp);
        return b;
    }

    void statCard(LinearLayout parent, String label, String value) {
        LinearLayout c = col();
        c.setBackground(rounded(dark() ? 0xff273631 : 0xffffffff, dark() ? 0xff334640 : 0xffd4e7e7));
        c.setPadding(dp(12), dp(12), dp(12), dp(12));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -2, 1);
        lp.setMargins(dp(4), 0, dp(4), 0);
        parent.addView(c, lp);
        muted(c, label, 12);
        TextView big = text(c, value + " h", 22);
        big.setTypeface(Typeface.DEFAULT_BOLD);
    }

    void toast(String s) {
        Toast.makeText(this, s, Toast.LENGTH_LONG).show();
    }

    void stamp(boolean start) {
        try {
            toast(store.stamp(start));
            ClockWidget.refresh(this);
            render();
        } catch (Exception ex) {
            toast(ex.getMessage());
        }
    }

    long total(List<Store.Entry> es, LocalDate d) {
        int manual = getPreferences(0).getInt("total" + d, -1);
        if (manual >= 0) return manual * 60000L;
        long gross = 0, actualPause = 0, gaps = 0, last = 0, now = System.currentTimeMillis();
        for (Store.Entry e : es) {
            if (e.a <= 0) continue;
            long end = e.b == 0 ? now : e.b;
            long a = Math.max(e.a, Store.midnight(d)), b = Math.min(end, Store.midnight(d.plusDays(1)));
            if (b <= a) continue;
            long part = b - a;
            gross += part;
            actualPause += Math.round(part * Math.min(1.0, e.pause * 60000.0 / Math.max(1, (end - e.a))));
            if (last > 0) gaps += Math.max(0, a - last);
            last = b;
        }
        return PauseRules.net(gross, actualPause, gaps);
    }

    int target(LocalDate d) {
        if (holiday(d)) return 0;
        return getPreferences(0).getInt("target" + d.getDayOfWeek().getValue(), d.getDayOfWeek().getValue() <= 5 ? 492 : 0);
    }

    String kind(LocalDate d) {
        return getPreferences(0).getString("kind" + d, "");
    }

    long credit(LocalDate d) {
        return kind(d).isEmpty() ? 0 : Math.max(0, target(d) * 60000L - total(store.all(), d));
    }

    static boolean holiday(LocalDate d) {
        int y = d.getYear(), a = y % 19, b = y / 100, c = y % 100, h = (19 * a + b - b / 4 - (b - (b + 8) / 25 + 1) / 3 + 15) % 30, l = (32 + 2 * (b % 4) + 2 * (c / 4) - h - c % 4) % 7, m = (a + 11 * h + 22 * l) / 451, v = h + l - 7 * m + 114;
        LocalDate e = LocalDate.of(y, v / 31, v % 31 + 1);
        String k = d.toString().substring(5);
        return Arrays.asList("01-01", "05-01", "10-03", "10-31", "12-25", "12-26").contains(k) || d.equals(e.minusDays(2)) || d.equals(e.plusDays(1)) || d.equals(e.plusDays(39)) || d.equals(e.plusDays(50));
    }

    void daily() {
        LinearLayout l = col();
        EditText f = field(l, "Nettozeit (HH:MM)", "8:12", false);
        new AlertDialog.Builder(this)
                .setTitle("Tagesgesamtzeit · " + selected.format(DAY))
                .setMessage("Gesamtzeit ersetzt für die Auswertung alle Einzelzeiten des Tages. Kein Pausenabzug.")
                .setView(l)
                .setNegativeButton("Abbrechen", null)
                .setNeutralButton("Gesamtzeit entfernen", (x, y) -> {
                    getPreferences(0).edit().remove("total" + selected).apply();
                    render();
                })
                .setPositiveButton("Speichern", (x, y) -> {
                    try {
                        String[] a = f.getText().toString().split(":");
                        int h = Integer.parseInt(a[0]), m = Integer.parseInt(a[1]);
                        if (h < 0 || m < 0 || m > 59 || h * 60 + m > 1440) throw new Exception();
                        getPreferences(0).edit().putInt("total" + selected, h * 60 + m).apply();
                        render();
                    } catch (Exception e) {
                        toast("Ungültige Gesamtzeit");
                    }
                }).show();
    }

    long balance(List<Store.Entry> es) {
        LocalDate d = LocalDate.parse(getPreferences(0).getString("accountStart", LocalDate.now().withDayOfMonth(1).toString()));
        long n = getPreferences(0).getInt("opening", 0) * 60000L;
        for (; !d.isAfter(LocalDate.now()); d = d.plusDays(1)) n += total(es, d) + credit(d) - target(d) * 60000L;
        return n;
    }

    void account() {
        LinearLayout l = col();
        EditText d = field(l, "Kontobeginn (JJJJ-MM-TT)", getPreferences(0).getString("accountStart", LocalDate.now().withDayOfMonth(1).toString()), false),
                o = field(l, "Anfangssaldo in Minuten (+/-)", "" + getPreferences(0).getInt("opening", 0), true);
        new AlertDialog.Builder(this).setTitle("Arbeitszeitkonto").setView(l).setNegativeButton("Abbrechen", null).setPositiveButton("Speichern", (x, y) -> {
            try {
                LocalDate start = LocalDate.parse(d.getText().toString());
                if (start.isBefore(LocalDate.of(2000, 1, 1)) || start.isAfter(LocalDate.now())) throw new Exception();
                getPreferences(0).edit().putString("accountStart", start.toString()).putInt("opening", Integer.parseInt(o.getText().toString())).apply();
                render();
            } catch (Exception e) {
                toast("Ungültige Eingabe");
            }
        }).show();
    }

    void render() {
        ScrollView sv = new ScrollView(this);
        root = col();
        root.setPadding(dp(14), dp(22), dp(14), dp(18));
        root.setBackgroundColor(bgColor());
        sv.addView(root);
        setContentView(sv);

        TextView title = text(root, "Meine Arbeitszeit", 28);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        muted(root, "Lokale Speicherung · Version 1.5", 13);

        LinearLayout status = card(root);
        running = text(status, "", 16);
        running.setTypeface(Typeface.DEFAULT_BOLD);
        Store.Entry active = store.running();
        running.setText(active == null ? "Keine laufende Arbeitszeit" : "Seit " + local(active.a).format(DT));
        muted(status, "Schneller Start direkt auf dieser Seite oder über das kleine Widget", 12);
        LinearLayout actions = row();
        actions.setPadding(0, dp(8), 0, 0);
        status.addView(actions);
        button(actions, "▶ Beginn", () -> stamp(true), true, GREEN_DARK);
        button(actions, "■ Ende", () -> stamp(false), true, RED);

        List<Store.Entry> es = store.all();
        long sum = 0, goal = 0, credits = 0, actualToDate = 0;
        for (int i = 1; i <= month.lengthOfMonth(); i++) {
            LocalDate d = month.atDay(i);
            sum += total(es, d);
            if (!d.isAfter(LocalDate.now())) {
                goal += target(d) * 60000L;
                credits += credit(d);
                actualToDate += total(es, d);
            }
        }

        LinearLayout stats = row();
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(-1, -2);
        slp.setMargins(0, 0, 0, dp(12));
        root.addView(stats, slp);
        statCard(stats, "Heute", hm(total(es, LocalDate.now())));
        statCard(stats, "Monat", hm(sum));
        statCard(stats, "Konto", hm(balance(es)));

        LinearLayout calCard = card(root);
        LinearLayout nav = row();
        calCard.addView(nav);
        button(nav, "‹", () -> {
            month = month.minusMonths(1);
            selected = month.atDay(1);
            render();
        }, true, 0);
        TextView monthTitle = text(nav, month.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.GERMANY)), 20);
        monthTitle.setTypeface(Typeface.DEFAULT_BOLD);
        monthTitle.setGravity(Gravity.CENTER);
        monthTitle.setLayoutParams(new LinearLayout.LayoutParams(0, dp(56), 3));
        button(nav, "›", () -> {
            month = month.plusMonths(1);
            selected = month.atDay(1);
            render();
        }, true, 0);

        LinearLayout overview = row();
        overview.setPadding(0, dp(8), 0, dp(6));
        calCard.addView(overview);
        muted(overview, "Monatssaldo bis heute: " + hm(actualToDate + credits - goal) + " h", 13);

        LinearLayout head = row();
        calCard.addView(head);
        for (String s : new String[]{"Mo", "Di", "Mi", "Do", "Fr", "Sa", "So"}) cell(head, s, 0, null);
        int offset = month.atDay(1).getDayOfWeek().getValue() - 1;
        for (int w = 0; w < (offset + month.lengthOfMonth() + 6) / 7; w++) {
            LinearLayout week = row();
            calCard.addView(week);
            for (int j = 0; j < 7; j++) {
                int day = w * 7 + j - offset + 1;
                if (day < 1 || day > month.lengthOfMonth()) {
                    cell(week, "", 0, null);
                    continue;
                }
                LocalDate d = month.atDay(day);
                long v = total(es, d);
                String k = kind(d);
                String sub = v > 0 ? hm(v) : k.isEmpty() ? "" : k.substring(0, 1);
                int color = d.equals(selected) ? CAL_SELECTED : (v > 0 ? (v >= target(d) * 60000L ? CAL_GOOD : CAL_LOW) : CAL_FREE);
                cell(week, day + "\n" + sub, color, () -> {
                    selected = d;
                    render();
                });
            }
        }

        LinearLayout selectedCard = card(root);
        TextView dayTitle = text(selectedCard, selected.format(DAY) + " · " + hm(total(es, selected)) + " h", 20);
        dayTitle.setTypeface(Typeface.DEFAULT_BOLD);
        if (!kind(selected).isEmpty()) muted(selectedCard, "Abwesenheit: " + kind(selected), 14);
        boolean hasEntry = false;
        for (Store.Entry e : es) {
            if (e.a == 0 && (e.b < Store.midnight(selected) || e.b >= Store.midnight(selected.plusDays(1)))) continue;
            if (e.a >= Store.midnight(selected.plusDays(1)) || (e.b != 0 && e.b <= Store.midnight(selected))) continue;
            String label = (e.a == 0 ? "Beginn fehlt" : local(e.a).format(DT)) + " – " + (e.b == 0 ? "läuft" : local(e.b).format(DT)) + "\nPause: " + e.pause + " min  ·  " + e.note;
            button(selectedCard, label, () -> edit(e), false, 0);
            hasEntry = true;
        }
        if (!hasEntry) muted(selectedCard, "Für diesen Tag sind noch keine Einzelzeiten erfasst.", 14);
        if (getPreferences(0).contains("total" + selected)) muted(selectedCard, "Manuelle Tagesgesamtzeit aktiv", 13);

        LinearLayout manualCard = card(root);
        TextView manualTitle = text(manualCard, "Manuelle Zeiteinstellungen", 20);
        manualTitle.setTypeface(Typeface.DEFAULT_BOLD);
        muted(manualCard, "Als Kacheln für eine schnellere Bedienung", 13);
        LinearLayout tileRow1 = row();
        LinearLayout tileRow2 = row();
        LinearLayout tileRow3 = row();
        manualCard.addView(tileRow1);
        manualCard.addView(tileRow2);
        manualCard.addView(tileRow3);
        tile(tileRow1, "Arbeitszeit", "Beginn / Ende / Pause nachtragen", () -> edit(null));
        tile(tileRow1, "Tagesgesamtzeit", "Nettozeit direkt eingeben", this::daily);
        tile(tileRow2, "Abwesenheit", "Urlaub, Krankheit, Feiertag", this::absence);
        tile(tileRow2, "Sollzeiten", "41-Stunden-Woche anpassen", this::settings);
        tile(tileRow3, "Arbeitszeitkonto", "Kontobeginn und Anfangssaldo", this::account);
        tile(tileRow3, "Sicherung", "Export und Wiederherstellung", this::backupDialog);

        LinearLayout exportCard = card(root);
        TextView exportTitle = text(exportCard, "Export und Datensicherung", 18);
        exportTitle.setTypeface(Typeface.DEFAULT_BOLD);
        button(exportCard, "CSV exportieren (alle Zeiten)", () -> create(1, "text/csv", "Arbeitszeiten.csv"), false, GREEN_DARK);
        button(exportCard, "Datensicherung exportieren", () -> create(2, "application/json", "Arbeitszeit-Backup.json"), false, 0);
        button(exportCard, "Datensicherung importieren", () -> {
            Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT).setType("application/json").addCategory(Intent.CATEGORY_OPENABLE);
            startActivityForResult(i, 3);
        }, false, 0);
        muted(root, "Daten nur lokal auf dem Handy", 12);
    }

    void backupDialog() {
        String[] opts = {"CSV exportieren", "Datensicherung exportieren", "Datensicherung importieren"};
        new AlertDialog.Builder(this).setTitle("Sicherung und Export").setItems(opts, (d, i) -> {
            if (i == 0) create(1, "text/csv", "Arbeitszeiten.csv");
            else if (i == 1) create(2, "application/json", "Arbeitszeit-Backup.json");
            else {
                Intent in = new Intent(Intent.ACTION_OPEN_DOCUMENT).setType("application/json").addCategory(Intent.CATEGORY_OPENABLE);
                startActivityForResult(in, 3);
            }
        }).show();
    }

    void cell(LinearLayout p, String s, int color, Runnable r) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setGravity(Gravity.CENTER);
        t.setTextSize(15);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setTextColor(textColor());
        t.setBackground(rounded(color == 0 ? Color.TRANSPARENT : color));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(68), 1);
        lp.setMargins(dp(2), dp(2), dp(2), dp(2));
        p.addView(t, lp);
        if (r != null) t.setOnClickListener(v -> r.run());
    }

    EditText field(LinearLayout l, String label, String value, boolean num) {
        TextView lbl = text(l, label, 14);
        lbl.setTypeface(Typeface.DEFAULT_BOLD);
        EditText e = new EditText(this);
        e.setSingleLine();
        e.setText(value);
        e.setTextColor(textColor());
        e.setHintTextColor(mutedColor());
        e.setBackground(rounded(dark() ? 0xff263833 : 0xffffffff, dark() ? 0xff3b4e48 : 0xffc8dddd));
        e.setPadding(dp(12), dp(10), dp(12), dp(10));
        if (num) e.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_SIGNED);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.setMargins(0, 0, 0, dp(10));
        l.addView(e, lp);
        return e;
    }

    void edit(Store.Entry e) {
        LinearLayout l = col();
        l.setPadding(dp(16), 0, dp(16), 0);
        EditText a = field(l, "Beginn (TT.MM.JJJJ HH:MM)", e == null ? selected.format(DAY) + " 08:00" : e.a == 0 ? "" : local(e.a).format(DT), false),
                b = field(l, "Ende", e == null ? "" : e.b == 0 ? "" : local(e.b).format(DT), false),
                p = field(l, "Pause in Minuten", e == null ? "0" : "" + e.pause, true),
                n = field(l, "Notiz", e == null ? "" : e.note, false);
        AlertDialog.Builder builder = new AlertDialog.Builder(this).setTitle("Arbeitszeit bearbeiten").setView(l).setNegativeButton("Abbrechen", null).setPositiveButton("Speichern", null);
        if (e != null) builder.setNeutralButton("Löschen", (d, w) -> new AlertDialog.Builder(this).setMessage("Eintrag wirklich löschen?").setNegativeButton("Nein", null).setPositiveButton("Ja", (x, y) -> {
            store.delete(e.id);
            ClockWidget.refresh(this);
            render();
        }).show());
        AlertDialog dialog = builder.create();
        dialog.setOnShowListener(v -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(x -> {
            try {
                store.save(e == null ? 0 : e.id,
                        a.getText().toString().trim().isEmpty() ? 0 : epoch(a.getText().toString()),
                        b.getText().toString().trim().isEmpty() ? 0 : epoch(b.getText().toString()),
                        Integer.parseInt(p.getText().toString()),
                        n.getText().toString());
                dialog.dismiss();
                ClockWidget.refresh(this);
                render();
            } catch (Exception ex) {
                toast("Ungültige Eingabe: " + ex.getMessage());
            }
        }));
        dialog.show();
    }

    void absence() {
        String[] k = {"Keine", "Urlaub", "Krankheit", "Feiertag", "Dienstbefreiung"};
        new AlertDialog.Builder(this).setTitle(selected.format(DAY)).setItems(k, (d, i) -> {
            getPreferences(0).edit().putString("kind" + selected, i == 0 ? "" : k[i]).apply();
            render();
        }).show();
    }

    void settings() {
        LinearLayout l = col();
        EditText[] fs = new EditText[7];
        String[] days = {"Montag", "Dienstag", "Mittwoch", "Donnerstag", "Freitag", "Samstag", "Sonntag"};
        for (int i = 0; i < 7; i++) fs[i] = field(l, days[i] + " (Minuten)", "" + getPreferences(0).getInt("target" + (i + 1), i < 5 ? 492 : 0), true);
        ScrollView sc = new ScrollView(this);
        sc.addView(l);
        new AlertDialog.Builder(this).setTitle("Tägliche Sollzeit").setView(sc).setNegativeButton("Abbrechen", null).setPositiveButton("Speichern", (d, w) -> {
            try {
                int[] vals = new int[7];
                for (int i = 0; i < 7; i++) {
                    vals[i] = Integer.parseInt(fs[i].getText().toString());
                    if (vals[i] < 0 || vals[i] > 1440) throw new Exception();
                }
                android.content.SharedPreferences.Editor ed = getPreferences(0).edit();
                for (int i = 0; i < 7; i++) ed.putInt("target" + (i + 1), vals[i]);
                ed.apply();
                render();
            } catch (Exception ex) {
                toast("Sollzeit muss zwischen 0 und 1440 Minuten liegen");
            }
        }).show();
    }

    void create(int req, String mime, String name) {
        Intent i = new Intent(Intent.ACTION_CREATE_DOCUMENT).setType(mime).addCategory(Intent.CATEGORY_OPENABLE).putExtra(Intent.EXTRA_TITLE, name);
        startActivityForResult(i, req);
    }

    String q(String s) {
        return "\"" + s.replace("\"", "\"\"") + "\"";
    }

    @Override
    protected void onActivityResult(int req, int result, Intent data) {
        super.onActivityResult(req, result, data);
        if (result != RESULT_OK || data == null || data.getData() == null) return;
        try {
            if (req == 1 || req == 2) {
                try (OutputStream out = getContentResolver().openOutputStream(data.getData())) {
                    String payload;
                    if (req == 1) {
                        StringBuilder s = new StringBuilder("\ufeffBeginn;Ende;Pause (Minuten);Netto vor automatischem Tagesabzug (Minuten);Notiz\r\n");
                        for (Store.Entry e : store.all()) {
                            s.append(q(e.a == 0 ? "" : local(e.a).format(DT))).append(';')
                                    .append(e.b == 0 ? "" : q(local(e.b).format(DT))).append(';')
                                    .append(e.pause).append(';')
                                    .append(e.b == 0 || e.a == 0 ? "" : Math.max(0, (e.b - e.a) / 60000 - e.pause)).append(';')
                                    .append(q((e.note.matches("^[=+@\\-].*") ? "'" : "") + e.note)).append("\r\n");
                        }
                        s.append("\r\nDatum;Ist (Minuten);Soll (Minuten);Gutschrift (Minuten);Saldo (Minuten)\r\n");
                        List<Store.Entry> all = store.all();
                        LocalDate start = LocalDate.parse(getPreferences(0).getString("accountStart", LocalDate.now().withDayOfMonth(1).toString()));
                        for (LocalDate day = start; !day.isAfter(LocalDate.now()); day = day.plusDays(1)) {
                            long a = total(all, day) / 60000, c = credit(day) / 60000;
                            int t = target(day);
                            s.append(day).append(';').append(a).append(';').append(t).append(';').append(c).append(';').append(a + c - t).append("\r\n");
                        }
                        payload = s.toString();
                    } else {
                        JSONObject obj = new JSONObject();
                        obj.put("version", 1);
                        JSONArray arr = new JSONArray();
                        for (Store.Entry e : store.all()) {
                            JSONObject j = new JSONObject();
                            j.put("a", e.a);
                            j.put("b", e.b);
                            j.put("pause", e.pause);
                            j.put("note", e.note);
                            arr.put(j);
                        }
                        obj.put("entries", arr);
                        obj.put("settings", new JSONObject(getPreferences(0).getAll()));
                        payload = obj.toString(2);
                    }
                    out.write(payload.getBytes(java.nio.charset.StandardCharsets.UTF_8));
                }
                toast("Export gespeichert");
            } else if (req == 3) {
                String raw;
                try (InputStream in = getContentResolver().openInputStream(data.getData())) {
                    ByteArrayOutputStream buf = new ByteArrayOutputStream();
                    byte[] bytes = new byte[8192];
                    int n;
                    while ((n = in.read(bytes)) != -1) {
                        buf.write(bytes, 0, n);
                        if (buf.size() > 20000000) throw new IOException("Datei zu groß");
                    }
                    raw = buf.toString("UTF-8");
                }
                JSONObject obj = new JSONObject(raw);
                new AlertDialog.Builder(this).setTitle("Datensicherung wiederherstellen?").setMessage("Alle bisherigen Arbeitszeiten und Einstellungen werden ersetzt.").setNegativeButton("Abbrechen", null).setPositiveButton("Ersetzen", (d, w) -> restore(obj)).show();
            }
        } catch (Exception ex) {
            toast("Fehler: " + ex.getMessage());
        }
    }

    void restore(JSONObject obj) {
        try {
            if (obj.getInt("version") != 1) throw new Exception("Unbekanntes Format");
            JSONArray arr = obj.getJSONArray("entries");
            List<Store.Entry> entries = new ArrayList<>();
            for (int i = 0; i < arr.length(); i++) {
                JSONObject j = arr.getJSONObject(i);
                long a = j.getLong("a"), b = j.getLong("b");
                int p = j.getInt("pause");
                if (a < 0 || b < 0 || (a == 0 && b == 0) || p < 0 || (b == 0 || a == 0 ? p != 0 : b <= a || p * 60000L > b - a)) throw new Exception("Ungültige Zeiten");
                entries.add(new Store.Entry(0, a, b, p, j.getString("note")));
            }
            entries.sort(Comparator.comparingLong(e -> e.a));
            long last = 0;
            for (Store.Entry e : entries) {
                if (e.a == 0) continue;
                if (e.a < last) throw new Exception("Überschneidungen");
                last = e.b == 0 ? Long.MAX_VALUE : e.b;
            }
            JSONObject settings = obj.getJSONObject("settings");
            android.content.SharedPreferences.Editor ed = getPreferences(0).edit().clear();
            Iterator<String> keys = settings.keys();
            while (keys.hasNext()) {
                String k = keys.next();
                if (k.matches("target[1-7]")) {
                    int v = settings.getInt(k);
                    if (v < 0 || v > 1440) throw new Exception("Ungültige Sollzeit");
                    ed.putInt(k, v);
                } else if (k.startsWith("kind") || k.equals("accountStart")) ed.putString(k, settings.getString(k));
                else if (k.startsWith("total") || k.equals("opening")) ed.putInt(k, settings.getInt(k));
            }
            android.database.sqlite.SQLiteDatabase db = store.getWritableDatabase();
            db.beginTransaction();
            try {
                db.delete("times", null, null);
                for (Store.Entry e : entries) {
                    ContentValues v = new ContentValues();
                    v.put("a", e.a);
                    if (e.b != 0) v.put("b", e.b);
                    v.put("pause", e.pause);
                    v.put("note", e.note);
                    db.insertOrThrow("times", null, v);
                }
                db.setTransactionSuccessful();
            } finally {
                db.endTransaction();
            }
            ed.apply();
            ClockWidget.refresh(this);
            render();
            toast("Sicherung wiederhergestellt");
        } catch (Exception ex) {
            toast("Import abgelehnt: " + ex.getMessage());
        }
    }
}
