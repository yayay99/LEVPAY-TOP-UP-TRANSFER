package com.levpay.app;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.*;

public class MainActivity extends Activity {
    private final int purple = Color.rgb(105,  fifty(), 190);
    private final int deepPurple = Color.rgb(78, 42, 150);
    private final int pale = Color.rgb(246, 242, 255);
    private final int ink = Color.rgb(42, 31, 62);
    private LinearLayout root, body, nav;
    private String current = "Home";

    private int fifty() { return 50; }

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(pale);
        getWindow().setNavigationBarColor(Color.WHITE);
        getWindow().getDecorView().setSystemUiVisibility(
            View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
        );

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(pale);
        setContentView(root);

        body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(dp(20), dp(18), dp(20), dp(12));
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.addView(body);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));

        nav = new LinearLayout(this);
        nav.setGravity(Gravity.CENTER);
        nav.setBackgroundColor(Color.WHITE);
        nav.setElevation(dp(8));
        root.addView(nav, new LinearLayout.LayoutParams(-1, dp(66)));

        showPage("Home");
    }

    private int dp(int v) { return (int)(v * getResources().getDisplayMetrics().density + 0.5f); }

    private GradientDrawable shape(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        return d;
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }

    private void gap(int h) {
        Space s = new Space(this);
        body.addView(s, new LinearLayout.LayoutParams(1, dp(h)));
    }

    private TextView button(String label, int bg, int fg) {
        TextView t = text(label, 14, fg, true);
        t.setGravity(Gravity.CENTER);
        t.setPadding(dp(14), dp(13), dp(14), dp(13));
        t.setBackground(shape(bg, 14));
        return t;
    }

    private void card(View v) {
        v.setPadding(dp(16), dp(15), dp(16), dp(15));
        v.setBackground(shape(Color.WHITE, 18));
        body.addView(v, new LinearLayout.LayoutParams(-1, -2));
    }

    private void showPage(String page) {
        current = page;
        body.removeAllViews();
        nav.removeAllViews();

        TextView brand = text("LEVPAY", 23, deepPurple, true);
        TextView subtitle = text("TOP UP & TRANSFER", 10, purple, true);
        body.addView(brand);
        body.addView(subtitle);
        gap(22);

        if (page.equals("Home")) home();
        else if (page.equals("Riwayat")) history();
        else if (page.equals("QR")) qr();
        else if (page.equals("Voucher")) voucher();
        else profile();

        String[] tabs = {"Home", "Riwayat", "QR", "Voucher", "Profil"};
        for (String tab : tabs) {
            TextView item = text(tab.equals(page) ? "●\n" + tab : tab, 11,
                tab.equals(page) ? purple : Color.GRAY, tab.equals(page));
            item.setGravity(Gravity.CENTER);
            item.setPadding(dp(7), dp(8), dp(7), dp(8));
            nav.addView(item, new LinearLayout.LayoutParams(0, -1, 1));
            item.setOnClickListener(v -> showPage(tab));
        }
    }

    private void home() {
        body.addView(text("Halo, selamat datang!", 19, ink, true));
        gap(14);

        LinearLayout balance = new LinearLayout(this);
        balance.setOrientation(LinearLayout.VERTICAL);
        balance.setBackground(shape(deepPurple, 20));
        balance.setPadding(dp(18), dp(18), dp(18), dp(18));
        balance.addView(text("TOTAL SALDO", 12, Color.WHITE, false));
        TextView hidden = text("Saldo akan tampil setelah akun terverifikasi", 14, Color.WHITE, true);
        hidden.setPadding(0, dp(12), 0, 0);
        balance.addView(hidden);
        cardWithView(balance);

        gap(18);
        body.addView(text("Menu Utama", 17, ink, true));
        gap(10);
        String[][] menus = {{"Top Up", "Transfer"}, {"Tarik Saldo", "QRIS"}, {"Pulsa", "Paket Data"}, {"PLN", "E-Wallet"}, {"Top Up Game", "Lainnya"}};
        for (String[] pair : menus) {
            LinearLayout row = new LinearLayout(this);
            row.setGravity(Gravity.CENTER);
            for (String name : pair) {
                TextView m = button(name, Color.WHITE, deepPurple);
                LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, dp(54), 1);
                p.setMargins(dp(3), dp(3), dp(3), dp(3));
                row.addView(m, p);
            }
            body.addView(row);
        }
        gap(18);
        body.addView(text("Aktivitas Terbaru", 17, ink, true));
        gap(8);
        TextView empty = text("Belum ada aktivitas", 13, Color.GRAY, false);
        card(empty);
    }

    private void cardWithView(View v) {
        body.addView(v, new LinearLayout.LayoutParams(-1, -2));
    }

    private void history() {
        body.addView(text("Riwayat Transaksi", 21, ink, true));
        gap(16);
        LinearLayout row = new LinearLayout(this);
        for (String s : new String[]{"Semua", "Berhasil", "Gagal"}) {
            TextView b = button(s, Color.WHITE, deepPurple);
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, dp(44), 1);
            p.setMargins(dp(3), 0, dp(3), 0);
            row.addView(b, p);
        }
        body.addView(row);
        gap(14);
        EditText search = new EditText(this);
        search.setSingleLine(true);
        search.setHint("Cari transaksi");
        search.setPadding(dp(14), 0, dp(14), 0);
        search.setBackground(shape(Color.WHITE, 14));
        body.addView(search, new LinearLayout.LayoutParams(-1, dp(50)));
        gap(20);
        TextView empty = text("Riwayat transaksi akan muncul di sini.", 14, Color.GRAY, false);
        card(empty);
    }

    private void qr() {
        body.addView(text("QR Pembayaran", 21, ink, true));
        gap(16);
        TextView info = text("Pindai QR untuk pembayaran setelah LEVPAY terhubung dengan penyedia QRIS resmi.", 14, ink, false);
        card(info);
        gap(16);
        TextView scan = button("PINDAI QR", deepPurple, Color.WHITE);
        body.addView(scan, new LinearLayout.LayoutParams(-1, dp(52)));
        gap(10);
        TextView myQr = button("QR SAYA", Color.WHITE, deepPurple);
        body.addView(myQr, new LinearLayout.LayoutParams(-1, dp(52)));
    }

    private void voucher() {
        body.addView(text("Voucher Saya", 21, ink, true));
        gap(16);
        LinearLayout row = new LinearLayout(this);
        for (String s : new String[]{"Semua", "Aktif", "Kedaluwarsa"}) {
            TextView b = button(s, Color.WHITE, deepPurple);
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, dp(44), 1);
            p.setMargins(dp(2), 0, dp(2), 0);
            row.addView(b, p);
        }
        body.addView(row);
        gap(24);
        TextView empty = text("Belum ada voucher. Promo akan ditampilkan di sini.", 14, Color.GRAY, false);
        card(empty);
    }

    private void profile() {
        body.addView(text("Profil & Pengaturan", 21, ink, true));
        gap(16);
        String[] items = {"Edit Profil", "Keamanan & PIN", "Bahasa", "Pusat Bantuan", "Tentang LEVPAY", "Keluar"};
        for (String s : items) {
            TextView item = text(s + "     ›", 15, ink, true);
            card(item);
            gap(9);
        }
    }
}
