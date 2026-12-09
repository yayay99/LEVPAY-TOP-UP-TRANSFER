package com.levpay.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import android.content.SharedPreferences;
import java.text.NumberFormat;
import java.util.Locale;
import android.widget.FrameLayout;
import android.animation.ObjectAnimator;
import android.view.animation.DecelerateInterpolator;
import android.text.InputType;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.PhoneAuthOptions;
import com.google.firebase.auth.PhoneAuthProvider;
import com.google.firebase.auth.PhoneAuthCredential;
import com.google.firebase.auth.UserProfileChangeRequest;
import java.util.concurrent.TimeUnit;

public class MainActivity extends Activity {
    private final int purple = Color.rgb(105, 50, 190);
    private final int deepPurple = Color.rgb(78, 42, 150);
    private final int pale = Color.rgb(246, 242, 255);
    private final int ink = Color.rgb(42, 31, 62);
    private final int muted = Color.rgb(126, 116, 143);
    private LinearLayout root, body, nav;
    private FrameLayout navShell;
    private View navIndicator;
    private String current = "Home";
    private String historyFilter = "Semua";
    private String voucherFilter = "Semua";
    private EditText authName, authContact, authPassword, authConfirm, otpField;
    private FirebaseAuth firebaseAuth;
    private String authMode = "Email";
    private String verificationId;
    private SharedPreferences demoPrefs;
    private long demoBalance;
    private String demoLog;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(pale);
        getWindow().setNavigationBarColor(Color.WHITE);
        getWindow().getDecorView().setSystemUiVisibility(
            View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
        );
        firebaseAuth = FirebaseAuth.getInstance();
        demoPrefs = getSharedPreferences("levpay_demo_wallet", MODE_PRIVATE);
        demoBalance = demoPrefs.getLong("balance", 500000L);
        demoLog = demoPrefs.getString("log", "");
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
        navShell = new FrameLayout(this);
        GradientDrawable glassBackground = new GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            new int[]{Color.argb(246, 255, 255, 255), Color.argb(226, 242, 235, 255)}
        );
        glassBackground.setCornerRadius(dp(28));
        glassBackground.setStroke(dp(1), Color.argb(220, 255, 255, 255));
        navShell.setBackground(glassBackground);
        navShell.setElevation(dp(14));
        navShell.setClipChildren(false);
        navShell.setClipToPadding(false);
        navIndicator = new View(this);
        navIndicator.setBackground(shape(Color.rgb(232, 220, 255), 50));
        navIndicator.setElevation(dp(2));
        FrameLayout.LayoutParams indicatorParams = new FrameLayout.LayoutParams(dp(48), dp(48), Gravity.TOP | Gravity.LEFT);
        indicatorParams.topMargin = dp(12);
        navShell.addView(navIndicator, indicatorParams);
        nav = new LinearLayout(this);
        nav.setGravity(Gravity.CENTER);
        nav.setOrientation(LinearLayout.HORIZONTAL);
        nav.setBackgroundColor(Color.TRANSPARENT);
        nav.setPadding(dp(4), 0, dp(4), 0);
        nav.setClipChildren(false);
        nav.setClipToPadding(false);
        navShell.addView(nav, new FrameLayout.LayoutParams(-1, -1));
        root.setClipChildren(false);
        root.setClipToPadding(false);
        LinearLayout.LayoutParams shellParams = new LinearLayout.LayoutParams(-1, dp(76));
        shellParams.setMargins(dp(12), dp(4), dp(12), dp(10));
        root.addView(navShell, shellParams);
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

    // Login email dan nomor HP menggunakan Firebase Authentication.
    private void showAuth(boolean register) {
        body.removeAllViews();
        navShell.setVisibility(View.GONE);
        body.setPadding(dp(22), dp(34), dp(22), dp(22));
        body.addView(text("LEVPAY", 30, deepPurple, true));
        body.addView(text("TOP UP & TRANSFER", 11, purple, true));
        gap(30);
        body.addView(text(register ? "Buat Akun" : "Selamat Datang", 25, ink, true));
        body.addView(text(register ? "Daftar menggunakan email atau nomor HP." : "Masuk ke akun LEVPAY kamu.", 13, muted, false));
        gap(20);
        LinearLayout modes = new LinearLayout(this);
        TextView email = button("EMAIL", authMode.equals("Email") ? deepPurple : Color.WHITE, authMode.equals("Email") ? Color.WHITE : deepPurple);
        TextView phone = button("NOMOR HP", authMode.equals("Phone") ? deepPurple : Color.WHITE, authMode.equals("Phone") ? Color.WHITE : deepPurple);
        modes.addView(email, new LinearLayout.LayoutParams(0, dp(46), 1));
        modes.addView(phone, new LinearLayout.LayoutParams(0, dp(46), 1));
        body.addView(modes);
        email.setOnClickListener(v -> { authMode = "Email"; showAuth(register); });
        phone.setOnClickListener(v -> { authMode = "Phone"; showAuth(register); });
        if (register) authName = authField("Nama lengkap", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PERSON_NAME);
        authContact = authField(authMode.equals("Email") ? "Alamat email" : "Nomor HP (+62812...)", authMode.equals("Email") ? InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS | InputType.TYPE_CLASS_TEXT : InputType.TYPE_CLASS_PHONE);
        if (authMode.equals("Email")) {
            authPassword = authField("Kata sandi (minimal 6 karakter)", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
            if (register) authConfirm = authField("Ulangi kata sandi", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        } else if (verificationId != null) {
            otpField = authField("Kode OTP SMS", InputType.TYPE_CLASS_NUMBER);
        }
        gap(8);
        TextView action = button(authMode.equals("Phone") ? (verificationId == null ? "KIRIM KODE OTP" : "VERIFIKASI OTP") : (register ? "DAFTAR" : "MASUK"), deepPurple, Color.WHITE);
        body.addView(action, new LinearLayout.LayoutParams(-1, dp(52)));
        action.setOnClickListener(v -> {
            String contact = authContact.getText().toString().trim();
            if (contact.isEmpty()) { note("Isi email atau nomor HP."); return; }
            if (authMode.equals("Phone")) {
                if (verificationId == null) {
                    if (!contact.startsWith("+")) { note("Gunakan format internasional, contoh +62812..."); return; }
                    PhoneAuthOptions options = PhoneAuthOptions.newBuilder(firebaseAuth)
                        .setPhoneNumber(contact).setTimeout(60L, TimeUnit.SECONDS).setActivity(this)
                        .setCallbacks(new PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
                            @Override public void onVerificationCompleted(PhoneAuthCredential credential) {
                                firebaseAuth.signInWithCredential(credential).addOnCompleteListener(MainActivity.this, task -> {
                                    if (task.isSuccessful()) showPage("Home"); else note("Login nomor HP gagal.");
                                });
                            }
                            @Override public void onVerificationFailed(com.google.firebase.FirebaseException e) {
                                note("OTP gagal dikirim: " + e.getLocalizedMessage());
                            }
                            @Override public void onCodeSent(String id, PhoneAuthProvider.ForceResendingToken token) {
                                verificationId = id; note("OTP terkirim. Masukkan kode SMS."); showAuth(false);
                            }
                        }).build();
                    PhoneAuthProvider.verifyPhoneNumber(options);
                } else {
                    String code = otpField == null ? "" : otpField.getText().toString().trim();
                    if (code.isEmpty()) { note("Masukkan kode OTP."); return; }
                    firebaseAuth.signInWithCredential(PhoneAuthProvider.getCredential(verificationId, code))
                        .addOnCompleteListener(this, task -> {
                            if (task.isSuccessful()) { verificationId = null; showPage("Home"); }
                            else note("Kode OTP salah atau kedaluwarsa.");
                        });
                }
                return;
            }
            String password = authPassword.getText().toString();
            if (password.length() < 6) { note("Kata sandi minimal 6 karakter."); return; }
            if (register) {
                if (authName.getText().toString().trim().isEmpty() || !password.equals(authConfirm.getText().toString())) {
                    note("Periksa nama dan konfirmasi kata sandi."); return;
                }
                firebaseAuth.createUserWithEmailAndPassword(contact, password).addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser user = firebaseAuth.getCurrentUser();
                        if (user != null) {
                            user.updateProfile(new UserProfileChangeRequest.Builder().setDisplayName(authName.getText().toString().trim()).build());
                            user.sendEmailVerification();
                        }
                        firebaseAuth.signOut();
                        note("Akun dibuat. Verifikasi email sebelum masuk.");
                        showAuth(false);
                    } else note("Pendaftaran gagal. Periksa email dan coba lagi.");
                });
            } else {
                firebaseAuth.signInWithEmailAndPassword(contact, password).addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser user = firebaseAuth.getCurrentUser();
                        if (user != null && user.isEmailVerified()) showPage("Home");
                        else { firebaseAuth.signOut(); note("Verifikasi email dahulu sebelum masuk."); }
                    } else note("Login gagal. Periksa email dan kata sandi.");
                });
            }
        });
        gap(12);
        TextView demoEntry = button("MASUK MODE DEMO - TANPA AKUN", Color.rgb(235,225,255), deepPurple);
        body.addView(demoEntry, new LinearLayout.LayoutParams(-1, dp(48)));
        demoEntry.setOnClickListener(v -> { note("Mode demo aktif. Saldo dan transaksi hanya simulasi."); showPage("Home"); });
        gap(12);
        TextView switchMode = text(register ? "Sudah punya akun? Masuk" : "Belum punya akun? Daftar", 13, purple, true);
        switchMode.setGravity(Gravity.CENTER);
        body.addView(switchMode, new LinearLayout.LayoutParams(-1, dp(44)));
        switchMode.setOnClickListener(v -> { verificationId = null; showAuth(!register); });
        TextView disclaimer = text("Jangan bagikan kata sandi atau kode OTP kepada siapa pun.", 11, muted, false);
        disclaimer.setGravity(Gravity.CENTER);
        body.addView(disclaimer);
    }

    private void showPage(String page) {
        current = page; body.removeAllViews(); nav.removeAllViews(); navShell.setVisibility(View.VISIBLE);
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
        final int selectedIndex = java.util.Arrays.asList(tabs).indexOf(page.equals("Keamanan & PIN") ? "Profil" : page);
        for (int i=0; i<tabs.length; i++) {
            final String tab = tabs[i];
            LinearLayout item = new LinearLayout(this);
            item.setOrientation(LinearLayout.VERTICAL);
            item.setGravity(Gravity.CENTER);
            item.setBackgroundColor(Color.TRANSPARENT);
            TextView ico = text(icons[i], 23, tab.equals(page) ? deepPurple : Color.rgb(145, 137, 158), true);
            ico.setGravity(Gravity.CENTER);
            TextView label = text(tab, 10, tab.equals(page) ? deepPurple : Color.rgb(145, 137, 158), tab.equals(page));
            label.setGravity(Gravity.CENTER);
            item.addView(ico);
            item.addView(label);
            nav.addView(item, new LinearLayout.LayoutParams(0, -1, 1));
            item.setOnClickListener(v -> showPage(tab));
        }
        navShell.post(() -> {
            float target = navShell.getWidth() * (selectedIndex + 0.5f) / 5f - dp(24);
            ObjectAnimator slide = ObjectAnimator.ofFloat(navIndicator, "translationX",
                navIndicator.getTranslationX(), target);
            slide.setDuration(320);
            slide.setInterpolator(new DecelerateInterpolator());
            slide.start();
        });
        navShell.setOnTouchListener((v, event) -> false);
    }

    private String rupiah(long value) {
        return NumberFormat.getCurrencyInstance(new Locale("id", "ID")).format(value).replace(",00", "");
    }
    private void saveDemo(String entry) {
        demoLog = entry + (demoLog.isEmpty() ? "" : "\n" + demoLog);
        demoPrefs.edit().putLong("balance", demoBalance).putString("log", demoLog).apply();
    }
    private EditText demoInput(String hint, int type) {
        EditText e = new EditText(this); e.setSingleLine(true); e.setTextSize(15);
        e.setHint(hint); e.setInputType(type); e.setPadding(dp(12), 0, dp(12), 0);
        e.setBackground(shape(Color.WHITE, 12)); return e;
    }
    private void topUpDemo() {
        EditText amount = demoInput("Nominal contoh (mis. 50000)", InputType.TYPE_CLASS_NUMBER);
        new AlertDialog.Builder(this).setTitle("Top Up Simulasi")
            .setMessage("Saldo contoh akan bertambah. Tidak ada uang sungguhan yang masuk.")
            .setView(amount).setNegativeButton("Batal", null)
            .setPositiveButton("Tambah saldo", (d, w) -> {
                try {
                    long n = Long.parseLong(amount.getText().toString().trim());
                    if (n < 1000 || n > 10000000) { note("Masukkan nominal Rp1.000 sampai Rp10.000.000."); return; }
                    demoBalance += n; saveDemo("TOP UP DEMO  +"+rupiah(n)+"  •  Berhasil");
                    showPage("Home"); note("Saldo simulasi berhasil ditambah.");
                } catch (Exception ex) { note("Nominal tidak valid."); }
            }).show();
    }
    private void transferDemo() {
        LinearLayout fields = new LinearLayout(this); fields.setOrientation(LinearLayout.VERTICAL);
        EditText recipient = demoInput("ID penerima LEVPAY demo", InputType.TYPE_CLASS_TEXT);
        EditText amount = demoInput("Nominal contoh", InputType.TYPE_CLASS_NUMBER);
        fields.addView(recipient); fields.addView(amount);
        new AlertDialog.Builder(this).setTitle("Transfer Internal • Demo")
            .setMessage("Simulasi saja. Tidak mengirim uang ke bank, e-wallet, atau aplikasi lain.")
            .setView(fields).setNegativeButton("Batal", null)
            .setPositiveButton("Simulasikan", (d, w) -> {
                String id = recipient.getText().toString().trim();
                try {
                    long n = Long.parseLong(amount.getText().toString().trim());
                    if (id.isEmpty() || n < 1000) { note("Isi ID demo dan nominal minimal Rp1.000."); return; }
                    if (n > demoBalance) { note("Saldo simulasi tidak cukup."); return; }
                    demoBalance -= n; saveDemo("TRANSFER DEMO ke "+id+"  -"+rupiah(n)+"  •  Berhasil (simulasi)");
                    showPage("Home"); note("Transfer simulasi dicatat. Penerima tidak menerima uang sungguhan.");
                } catch (Exception ex) { note("Nominal tidak valid."); }
            }).show();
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
        balance.addView(text("MODE DEMO • UANG SIMULASI", 10, Color.rgb(255,225,150), true));
        balance.addView(text("TOTAL SALDO SIMULASI", 11, Color.WHITE, true));
        TextView amount = text(rupiah(demoBalance), 25, Color.WHITE, true);
        amount.setPadding(0, dp(9), 0, dp(5)); balance.addView(amount);
        balance.addView(text("Saldo contoh untuk latihan. Tidak memiliki nilai uang.", 11, Color.WHITE, false));
        LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(-1, -2); body.addView(balance, bp);
        gap(18); section("Menu Utama");
        String[][] menus = {{"＋  Top Up", "⇄  Transfer"}, {"↓  Tarik Tunai", "▦  QR Demo"}, {"▣  Pulsa", "◉  Paket Data"}, {"ϟ  PLN", "◈  E-Wallet"}, {"🎮  Top Up Game", "•••  Lainnya"}};
        for (String[] pair : menus) {
            LinearLayout row = new LinearLayout(this);
            for (String name : pair) {
                TextView m = button(name, Color.WHITE, deepPurple);
                LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, dp(58), 1);
                p.setMargins(dp(3), dp(3), dp(3), dp(3)); row.addView(m, p);
                m.setOnClickListener(v -> { if (name.contains("＋  Top Up")) topUpDemo(); else if (name.contains("Transfer")) transferDemo(); else if (name.contains("QR")) showPage("QR"); else note("Layanan ini hanya tampilan pratinjau dan belum aktif."); });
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
        TextView empty = text(demoLog.isEmpty() ? "Belum ada transaksi simulasi." : demoLog.split("\\n")[0], 13, muted, false);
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
        TextView demoNote = text("MODE DEMO • Semua catatan transaksi hanya simulasi.", 11, purple, true); body.addView(demoNote); gap(8);
        if (demoLog.isEmpty()) card(text("Belum ada transaksi simulasi.", 13, muted, false));
        else {
            for (String line : demoLog.split("\\n")) {
                if (!line.trim().isEmpty()) card(text(line, 13, ink, false));
            }
        }
    }
    private void qr() {
        body.addView(text("QR Pembayaran", 21, ink, true));
        body.addView(text("Pindai QR atau tampilkan QR akun.", 12, muted, false)); gap(16);
        LinearLayout panel = new LinearLayout(this); panel.setOrientation(LinearLayout.VERTICAL);
        panel.setGravity(Gravity.CENTER); panel.setPadding(dp(20), dp(25), dp(20), dp(25));
        panel.setBackground(shape(Color.WHITE, 20));
        TextView symbol = text("▦", 58, purple, true); symbol.setGravity(Gravity.CENTER); panel.addView(symbol);
        TextView info = text("QR DEMO LEVPAY", 13, deepPurple, true);
        info.setGravity(Gravity.CENTER); panel.addView(info);
        TextView detail = text("Ini hanya contoh QR. Tidak dapat digunakan untuk pembayaran atau menerima uang sungguhan.", 12, muted, false);
        detail.setGravity(Gravity.CENTER); detail.setPadding(0, dp(8), 0, 0); panel.addView(detail);
        card(panel); gap(8);
        TextView scan = button("PINDAI QR", deepPurple, Color.WHITE);
        body.addView(scan, new LinearLayout.LayoutParams(-1, dp(50)));
        scan.setOnClickListener(v -> note("Pemindai QR belum aktif dalam versi demo."));
        gap(9);
        TextView myQr = button("QR SAYA", Color.WHITE, deepPurple);
        body.addView(myQr, new LinearLayout.LayoutParams(-1, dp(50)));
        myQr.setOnClickListener(v -> note("QR akun demo belum dapat menerima pembayaran."));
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