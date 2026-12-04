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
    private final int purple = Color.rgb(105, 50, 190);
    private final int deepPurple = Color.rgb(78, 42, 150);
    private final int pale = Color.rgb(246, 242, 255);
    private final int ink = Color.rgb(42, 31, 62);
    private final int muted = Color.rgb(126, 116, 143);
    private LinearLayout root, body, nav;
    private String current = "Home";
    private String historyFilter = "Semua";
    private String voucherFilter = "Semua";
    private EditText authName, authContact, authPassword, authConfirm;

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
        body.setPadding(dp(18), dp(18), dp(18), dp(16));
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.addView(body);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        nav = new LinearLayout(this);
        nav.setGravity(Gravity.CENTER);
        nav.setBackground(shape(Color.WHITE, 24));
        nav.setElevation(dp(10));
        nav.setPadding(dp(4), 0, dp(4), 0);
        nav.setClipChildren(false);
        nav.setClipToPadding(false);
        root.setClipChildren(false);
        root.setClipToPadding(false);
        root.addView(nav, new LinearLayout.LayoutParams(-1, dp(78)));
        showAuth(false);
    }

    private int dp(int v) { return (int)(v * getResources().getDisplayMetrics().density + 0.5f); }
    private GradientDrawable shape(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color); d.setCornerRadius(dp(radius)); return d;
    }
    private TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this); t.setText(value); t.setTextSize(size); t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }
    private void gap(int h) { Space s = new Space(this); body.addView(s, new LinearLayout.LayoutParams(1, dp(h))); }
    private TextView button(String label, int bg, int fg) {
        TextView t = text(label, 13, fg, true); t.setGravity(Gravity.CENTER);
        t.setPadding(dp(10), dp(12), dp(10), dp(12)); t.setBackground(shape(bg, 14)); return t;
    }
    private void card(View v) {
        v.setPadding(dp(16), dp(15), dp(16), dp(15)); v.setBackground(shape(Color.WHITE, 18));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.bottomMargin = dp(10); body.addView(v, p);
    }
    private void note(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
    private EditText authField(String hint, int inputType) {
        EditText e = new EditText(this);
        e.setSingleLine(true);
        e.setTextSize(14);
        e.setHint(hint);
        e.setInputType(inputType);
        e.setPadding(dp(14), 0, dp(14), 0);
        e.setBackground(shape(Color.WHITE, 14));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, dp(52));
        p.bottomMargin = dp(10);
        body.addView(e, p);
        return e;
    }

    // Tampilan autentikasi awal. Belum memproses atau menyimpan kredensial.
    private void showAuth(boolean register) {
        body.removeAllViews();
        nav.setVisibility(View.GONE);
        body.setPadding(dp(22), dp(34), dp(22), dp(22));
        TextView brand = text("LEVPAY", 30, deepPurple, true);
        body.addView(brand);
        TextView subtitle = text("TOP UP & TRANSFER", 11, purple, true);
        body.addView(subtitle);
        gap(34);
        TextView heading = text(register ? "Buat Akun" : "Selamat Datang", 25, ink, true);
        body.addView(heading);
        TextView desc = text(register
            ? "Lengkapi data untuk menyiapkan akun LEVPAY."
            : "Masuk ke akun LEVPAY kamu.", 13, muted, false);
        body.addView(desc);
        gap(22);
        if (register) authName = authField("Nama lengkap", 1);
        authContact = authField("Nomor HP atau email", 33);
        authPassword = authField("Kata sandi", 129);
        if (register) authConfirm = authField("Ulangi kata sandi", 129);
        gap(8);
        TextView action = button(register ? "DAFTAR" : "MASUK", deepPurple, Color.WHITE);
        body.addView(action, new LinearLayout.LayoutParams(-1, dp(52)));
        action.setOnClickListener(v -> {
            String contact = authContact.getText().toString().trim();
            String password = authPassword.getText().toString();
            if (contact.isEmpty() || password.isEmpty() ||
                (register && (authName.getText().toString().trim().isEmpty() ||
                authConfirm.getText().toString().isEmpty()))) {
                note("Lengkapi semua kolom terlebih dahulu.");
                return;
            }
            if (register && !password.equals(authConfirm.getText().toString())) {
                note("Kata sandi belum sama.");
                return;
            }
            note("Tampilan siap. Login/pendaftaran belum aktif karena backend keamanan belum terhubung.");
        });
        gap(10);
        if (!register) {
            TextView preview = text("Lihat tampilan aplikasi (pratinjau)", 13, deepPurple, true);
            preview.setGravity(Gravity.CENTER);
            body.addView(preview, new LinearLayout.LayoutParams(-1, dp(42)));
            preview.setOnClickListener(v -> showPage("Home"));
        }
        gap(8);
        TextView switchMode = text(register
            ? "Sudah punya akun? Masuk"
            : "Belum punya akun? Daftar", 13, purple, true);
        switchMode.setGravity(Gravity.CENTER);
        body.addView(switchMode, new LinearLayout.LayoutParams(-1, dp(44)));
        switchMode.setOnClickListener(v -> showAuth(!register));
        gap(18);
        TextView disclaimer = text("Versi uji tampilan: jangan gunakan kata sandi asli. Data belum dikirim atau disimpan.", 11, muted, false);
        disclaimer.setGravity(Gravity.CENTER);
        body.addView(disclaimer);
    }

    private void showPage(String page) {
        current = page; body.removeAllViews(); nav.removeAllViews(); nav.setVisibility(View.VISIBLE);
        body.setPadding(dp(18), dp(18), dp(18), dp(16));
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.VERTICAL);
        TextView brand = text("LEVPAY", 24, deepPurple, true);
        TextView sub = text("TOP UP & TRANSFER", 10, purple, true);
        header.addView(brand); header.addView(sub); body.addView(header);
        gap(20);
        if (page.equals("Home")) home();
        else if (page.equals("Riwayat")) history();
        else if (page.equals("QR")) qr();
        else if (page.equals("Voucher")) voucher();
        else if (page.equals("Keamanan & PIN")) security();
        else profile();
        String[] tabs = {"Home", "Riwayat", "QR", "Voucher", "Profil"};
        String[] icons = {"⌂", "▤", "▦", "◇", "●"};
        for (int i=0; i<tabs.length; i++) {
            final String tab = tabs[i];
            LinearLayout item = new LinearLayout(this);
            item.setOrientation(LinearLayout.VERTICAL);
            item.setGravity(Gravity.CENTER);
            if (tab.equals("QR")) {
                item.setBackground(shape(deepPurple, 50));
                item.setElevation(dp(8));
                TextView qrIcon = text("▦", 27, Color.WHITE, true);
                qrIcon.setGravity(Gravity.CENTER);
                TextView qrLabel = text("QR", 13, Color.WHITE, true);
                qrLabel.setGravity(Gravity.CENTER);
                item.addView(qrIcon);
                item.addView(qrLabel);
                LinearLayout.LayoutParams qp = new LinearLayout.LayoutParams(0, dp(72), 1);
                qp.setMargins(dp(3), -dp(13), dp(3), 0);
                nav.addView(item, qp);
            } else {
                int tint = tab.equals(page) ? purple : Color.rgb(145, 145, 153);
                TextView ico = text(icons[i], 25, tint, true);
                ico.setGravity(Gravity.CENTER);
                TextView label = text(tab, 11, tint, tab.equals(page));
                label.setGravity(Gravity.CENTER);
                item.addView(ico);
                item.addView(label);
                nav.addView(item, new LinearLayout.LayoutParams(0, -1, 1));
            }
            item.setOnClickListener(v -> showPage(tab));
        }
    }
    private void section(String title) {
        TextView t = text(title, 17, ink, true); body.addView(t); gap(10);
    }
    private void home() {
        body.addView(text("Halo, selamat datang! 👋", 19, ink, true));
        body.addView(text("Semua kebutuhan transaksi dalam satu tempat.", 12, muted, false));
        gap(16);
        LinearLayout balance = new LinearLayout(this); balance.setOrientation(LinearLayout.VERTICAL);
        balance.setPadding(dp(18), dp(18), dp(18), dp(18));
        balance.setBackground(shape(deepPurple, 20));
        balance.addView(text("TOTAL SALDO", 11, Color.WHITE, true));
        TextView amount = text("Rp ••••••••", 25, Color.WHITE, true);
        amount.setPadding(0, dp(9), 0, dp(5)); balance.addView(amount);
        balance.addView(text("Saldo ditampilkan setelah akun terhubung dan diverifikasi.", 11, Color.WHITE, false));
        LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(-1, -2); body.addView(balance, bp);
        gap(18); section("Menu Utama");
        String[][] menus = {{"＋  Top Up", "⇄  Transfer"}, {"↓  Tarik Tunai", "▦  QRIS"}, {"▣  Pulsa", "◉  Paket Data"}, {"ϟ  PLN", "◈  E-Wallet"}, {"🎮  Top Up Game", "•••  Lainnya"}};
        for (String[] pair : menus) {
            LinearLayout row = new LinearLayout(this);
            for (String name : pair) {
                TextView m = button(name, Color.WHITE, deepPurple);
                LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, dp(58), 1);
                p.setMargins(dp(3), dp(3), dp(3), dp(3)); row.addView(m, p);
                m.setOnClickListener(v -> note(name.replace("＋  ","") + " belum aktif di versi awal."));
            }
            body.addView(row);
        }
        gap(16);
        LinearLayout promo = new LinearLayout(this); promo.setOrientation(LinearLayout.VERTICAL);
        promo.setPadding(dp(16), dp(15), dp(16), dp(15)); promo.setBackground(shape(Color.rgb(235,225,255), 18));
        promo.addView(text("PROMO LEVPAY", 11, purple, true));
        promo.addView(text("Promo menarik akan hadir di sini.", 15, ink, true));
        card(promo);
        section("Aktivitas Terbaru");
        TextView empty = text("Belum ada transaksi. Aktivitas kamu akan muncul di sini.", 13, muted, false);
        card(empty);
    }
    private void history() {
        body.addView(text("Riwayat Transaksi", 21, ink, true));
        body.addView(text("Pantau semua aktivitas akun LEVPAY.", 12, muted, false)); gap(15);
        LinearLayout row = new LinearLayout(this);
        for (String s : new String[]{"Semua", "Berhasil", "Gagal"}) {
            TextView b = button(s, historyFilter.equals(s) ? deepPurple : Color.WHITE,
                historyFilter.equals(s) ? Color.WHITE : deepPurple);
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, dp(44), 1);
            p.setMargins(dp(3), 0, dp(3), 0); row.addView(b, p);
            b.setOnClickListener(v -> { historyFilter=s; showPage("Riwayat"); });
        }
        body.addView(row); gap(14);
        EditText search = new EditText(this); search.setSingleLine(true); search.setTextSize(13);
        search.setHint("⌕  Cari transaksi"); search.setPadding(dp(14), 0, dp(14), 0);
        search.setBackground(shape(Color.WHITE, 14)); body.addView(search, new LinearLayout.LayoutParams(-1, dp(50)));
        gap(18);
        TextView empty = text("Belum ada transaksi " + (historyFilter.equals("Semua") ? "" : historyFilter.toLowerCase()) + ".\nRiwayat akan muncul setelah transaksi tersedia.", 13, muted, false);
        card(empty);
    }
    private void qr() {
        body.addView(text("QR Pembayaran", 21, ink, true));
        body.addView(text("Pindai QR atau tampilkan QR akun.", 12, muted, false)); gap(16);
        LinearLayout panel = new LinearLayout(this); panel.setOrientation(LinearLayout.VERTICAL);
        panel.setGravity(Gravity.CENTER); panel.setPadding(dp(20), dp(25), dp(20), dp(25));
        panel.setBackground(shape(Color.WHITE, 20));
        TextView symbol = text("▦", 58, purple, true); symbol.setGravity(Gravity.CENTER); panel.addView(symbol);
        TextView info = text("QRIS BELUM TERHUBUNG", 13, deepPurple, true);
        info.setGravity(Gravity.CENTER); panel.addView(info);
        TextView detail = text("Fitur QRIS akan aktif setelah integrasi dengan penyedia QRIS resmi.", 12, muted, false);
        detail.setGravity(Gravity.CENTER); detail.setPadding(0, dp(8), 0, 0); panel.addView(detail);
        card(panel); gap(8);
        TextView scan = button("PINDAI QR", deepPurple, Color.WHITE);
        body.addView(scan, new LinearLayout.LayoutParams(-1, dp(50)));
        scan.setOnClickListener(v -> note("Pemindaian QR belum tersedia pada versi awal."));
        gap(9);
        TextView myQr = button("QR SAYA", Color.WHITE, deepPurple);
        body.addView(myQr, new LinearLayout.LayoutParams(-1, dp(50)));
        myQr.setOnClickListener(v -> note("QR pembayaran pribadi menunggu penerbitan resmi."));
    }
    private void voucher() {
        body.addView(text("Voucher Saya", 21, ink, true));
        body.addView(text("Simpan dan gunakan promo LEVPAY.", 12, muted, false)); gap(15);
        LinearLayout row = new LinearLayout(this);
        for (String s : new String[]{"Semua", "Aktif", "Kedaluwarsa"}) {
            TextView b = button(s, voucherFilter.equals(s) ? deepPurple : Color.WHITE,
                voucherFilter.equals(s) ? Color.WHITE : deepPurple);
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, dp(44), 1);
            p.setMargins(dp(2), 0, dp(2), 0); row.addView(b, p);
            b.setOnClickListener(v -> { voucherFilter=s; showPage("Voucher"); });
        }
        body.addView(row); gap(22);
        TextView empty = text("Belum ada voucher " + (voucherFilter.equals("Semua") ? "" : voucherFilter.toLowerCase()) + ".\nCek kembali nanti untuk melihat promo terbaru.", 13, muted, false);
        card(empty);
        TextView promo = button("LIHAT PROMO LAINNYA", deepPurple, Color.WHITE);
        body.addView(promo, new LinearLayout.LayoutParams(-1, dp(50)));
        promo.setOnClickListener(v -> note("Promo akan tersedia setelah layanan diluncurkan."));
    }
    private void security() {
        body.addView(text("Keamanan Akun", 21, ink, true));
        body.addView(text("Pengaturan keamanan LEVPAY", 12, muted, false));
        gap(16);
        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(16), dp(16), dp(16), dp(16));
        panel.setBackground(shape(Color.WHITE, 18));
        panel.addView(text("PIN transaksi", 16, ink, true));
        TextView desc = text("PIN akan digunakan untuk mengonfirmasi transaksi setelah akun dan layanan pembayaran resmi tersedia.", 12, muted, false);
        desc.setPadding(0, dp(8), 0, dp(12));
        panel.addView(desc);
        panel.addView(text("Status: Belum diaktifkan", 13, deepPurple, true));
        card(panel);
        gap(8);
        TextView create = button("ATUR PIN", deepPurple, Color.WHITE);
        body.addView(create, new LinearLayout.LayoutParams(-1, dp(50)));
        create.setOnClickListener(v -> note("Pengaturan PIN belum aktif. PIN belum disimpan atau digunakan."));
        gap(10);
        TextView safety = text("Jangan gunakan PIN atau kata sandi asli pada versi pratinjau ini. Pengamanan akun sungguhan memerlukan backend, penyimpanan kredensial yang aman, dan pengujian keamanan.", 12, muted, false);
        card(safety);
        TextView back = button("KEMBALI KE PROFIL", Color.WHITE, deepPurple);
        body.addView(back, new LinearLayout.LayoutParams(-1, dp(48)));
        back.setOnClickListener(v -> showPage("Profil"));
    }

    private void profile() {
        body.addView(text("Profil & Pengaturan", 21, ink, true));
        body.addView(text("Kelola informasi dan keamanan akun.", 12, muted, false)); gap(16);
        LinearLayout account = new LinearLayout(this); account.setOrientation(LinearLayout.VERTICAL);
        account.setPadding(dp(16), dp(16), dp(16), dp(16)); account.setBackground(shape(Color.WHITE, 18));
        account.addView(text("👤  Pengguna LEVPAY", 16, ink, true));
        account.addView(text("Akun belum terhubung", 12, muted, false)); card(account);
        String[] items = {"Edit Profil", "Keamanan & PIN", "Pengaturan Notifikasi", "Bahasa", "Pusat Bantuan", "Tentang LEVPAY", "Keluar"};
        for (String s : items) {
            TextView item = text(s + "                                      ›", 14, ink, true);
            card(item);
            item.setOnClickListener(v -> {
                if (s.equals("Keamanan & PIN")) showPage("Keamanan & PIN");
                else note(s + " belum tersedia di versi awal.");
            });
        }
    }
}