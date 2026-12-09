package com.levpay.app;

import android.app.Activity;
import android.content.Intent;
import android.content.ContentValues;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.os.Build;
import android.provider.MediaStore;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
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
import android.text.TextWatcher;
import android.text.Editable;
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
        LinearLayout authBrand = new LinearLayout(this);
        authBrand.setGravity(Gravity.CENTER_VERTICAL);
        authBrand.addView(logoMark());
        LinearLayout authBrandText = new LinearLayout(this);
        authBrandText.setOrientation(LinearLayout.VERTICAL);
        authBrandText.setPadding(dp(10), 0, 0, 0);
        authBrandText.addView(text("LEVPAY", 27, deepPurple, true));
        authBrandText.addView(text("TOP UP & TRANSFER", 10, purple, true));
        authBrand.addView(authBrandText);
        body.addView(authBrand);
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
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.addView(logoMark());
        LinearLayout brandBlock = new LinearLayout(this);
        brandBlock.setOrientation(LinearLayout.VERTICAL);
        brandBlock.setPadding(dp(10), 0, 0, 0);
        brandBlock.addView(text("LEVPAY", 21, deepPurple, true));
        brandBlock.addView(text("TOP UP & TRANSFER", 9, muted, true));
        header.addView(brandBlock);
        TextView bell = text("♧", 22, deepPurple, true);
        bell.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams bellP = new LinearLayout.LayoutParams(dp(42), dp(42));
        bellP.gravity = Gravity.RIGHT;
        bellP.leftMargin = dp(8);
        header.addView(bell, bellP);
        body.addView(header);
        gap(16);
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
            boolean isSelected = tab.equals(page.equals("Keamanan & PIN") ? "Profil" : page);
            TextView ico = text(icons[i], 23, isSelected ? deepPurple : Color.rgb(145, 137, 158), true);
            ico.setGravity(Gravity.CENTER);
            TextView label = text(tab, 10, isSelected ? deepPurple : Color.rgb(145, 137, 158), isSelected);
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
        e.setBackground(shape(Color.WHITE, 12));
        if (type == InputType.TYPE_CLASS_NUMBER) {
            e.addTextChangedListener(new TextWatcher() {
                private boolean editing;
                @Override public void beforeTextChanged(CharSequence text, int start, int count, int after) {}
                @Override public void onTextChanged(CharSequence text, int start, int before, int count) {}
                @Override public void afterTextChanged(Editable editable) {
                    if (editing) return;
                    editing = true;
                    String digits = editable.toString().replace(".", "").replaceAll("[^0-9]", "");
                    String formatted;
                    try {
                        if (digits.isEmpty()) formatted = "";
                        else formatted = NumberFormat.getIntegerInstance(new Locale("id", "ID")).format(Long.parseLong(digits));
                    } catch (Exception ex) { formatted = digits; }
                    e.setText(formatted);
                    e.setSelection(formatted.length());
                    editing = false;
                }
            });
        }
        return e;
    }
    private long parseNominal(EditText field) {
        String digits = field.getText().toString().replace(".", "").replaceAll("[^0-9]", "");
        if (digits.isEmpty()) throw new NumberFormatException("Nominal kosong");
        return Long.parseLong(digits);
    }
    private void topUpDemo() {
        EditText amount = demoInput("Nominal contoh (mis. 50000)", InputType.TYPE_CLASS_NUMBER);
        new AlertDialog.Builder(this).setTitle("Top Up Simulasi")
            .setMessage("Saldo contoh akan bertambah. Tidak ada uang sungguhan yang masuk.")
            .setView(amount).setNegativeButton("Batal", null)
            .setPositiveButton("Tambah saldo", (d, w) -> {
                try {
                    long n = parseNominal(amount);
                    if (n < 1000 || n > 10000000) { note("Masukkan nominal Rp1.000 sampai Rp10.000.000."); return; }
                    demoBalance += n;
                    String txId = "LPY-" + System.currentTimeMillis();
                    saveDemo("TOP UP DEMO  +"+rupiah(n)+"  •  Berhasil • ID: "+txId);
                    showPage("Home");
                    showReceipt("TOP UP", n, "Saldo LEVPAY Demo", txId);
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
                    long n = parseNominal(amount);
                    if (id.isEmpty() || n < 1000) { note("Isi ID demo dan nominal minimal Rp1.000."); return; }
                    if (n > demoBalance) { note("Saldo simulasi tidak cukup."); return; }
                    demoBalance -= n;
                    String txId = "LPY-" + System.currentTimeMillis();
                    saveDemo("TRANSFER DEMO ke "+id+"  -"+rupiah(n)+"  •  Berhasil (simulasi) • ID: "+txId);
                    showPage("Home");
                    showReceipt("TRANSFER", n, "Penerima: "+id, txId);
                } catch (Exception ex) { note("Nominal tidak valid."); }
            }).show();
    }

    private void showReceipt(String type, long amount, String detail, String txId) {
        String date = new SimpleDateFormat("dd MMMM yyyy, HH:mm", new Locale("id", "ID")).format(new Date());
        String shareText = "BUKTI TRANSAKSI LEVPAY • MODE DEMO\\n"
            + "Status: BERHASIL (SIMULASI)\\nJenis: " + type + "\\nNominal: " + rupiah(amount)
            + "\\n" + detail + "\\nID Transaksi: " + txId + "\\nTanggal: " + date
            + "\\n\\nBukti ini hanya untuk simulasi dan bukan bukti pembayaran uang sungguhan.";

        LinearLayout receipt = new LinearLayout(this);
        receipt.setOrientation(LinearLayout.VERTICAL);
        receipt.setPadding(dp(22), dp(20), dp(22), dp(20));
        receipt.setBackground(shape(Color.WHITE, 20));
        TextView brand = text("LEVPAY", 22, deepPurple, true);
        brand.setGravity(Gravity.CENTER);
        receipt.addView(brand);
        TextView mode = text("BUKTI TRANSAKSI • MODE DEMO", 10, purple, true);
        mode.setGravity(Gravity.CENTER);
        mode.setPadding(0, dp(4), 0, dp(16));
        receipt.addView(mode);
        TextView status = text("✓  TRANSAKSI BERHASIL", 14, Color.rgb(25, 145, 82), true);
        status.setGravity(Gravity.CENTER);
        receipt.addView(status);
        TextView nominal = text(rupiah(amount), 27, deepPurple, true);
        nominal.setGravity(Gravity.CENTER);
        nominal.setPadding(0, dp(12), 0, dp(16));
        receipt.addView(nominal);
        receipt.addView(receiptLine("Jenis transaksi", type));
        receipt.addView(receiptLine("Detail", detail));
        receipt.addView(receiptLine("ID transaksi", txId));
        receipt.addView(receiptLine("Tanggal", date));
        TextView disclaimer = text("HANYA SIMULASI • Tidak ada uang sungguhan yang dikirim atau diterima.", 10, muted, false);
        disclaimer.setGravity(Gravity.CENTER);
        disclaimer.setPadding(0, dp(18), 0, 0);
        receipt.addView(disclaimer);

        AlertDialog dialog = new AlertDialog.Builder(this)
            .setTitle("Bukti Transaksi")
            .setView(receipt)
            .setNegativeButton("Tutup", null)
            .setNeutralButton("Simpan PNG", (d, w) -> saveReceiptImage(receipt, txId))
            .setPositiveButton("Bagikan", (d, w) -> {
                Intent share = new Intent(Intent.ACTION_SEND);
                share.setType("text/plain");
                share.putExtra(Intent.EXTRA_TEXT, shareText);
                startActivity(Intent.createChooser(share, "Bagikan bukti transaksi"));
            }).create();
        dialog.show();
    }

    private TextView receiptLine(String label, String value) {
        LinearLayout line = new LinearLayout(this);
        line.setOrientation(LinearLayout.VERTICAL);
        line.setPadding(0, dp(7), 0, dp(7));
        TextView key = text(label, 10, muted, false);
        TextView val = text(value, 12, ink, true);
        line.addView(key);
        line.addView(val);
        // Use a compact vertical row so receipt details remain readable on small screens.
        TextView holder = new TextView(this);
        holder.setVisibility(View.GONE);
        return buildReceiptRow(label, value);
    }

    private TextView buildReceiptRow(String label, String value) {
        TextView row = text(label + "\\n" + value, 12, ink, true);
        row.setPadding(0, dp(7), 0, dp(7));
        return row;
    }

    private void saveReceiptImage(View receipt, String txId) {
        if (Build.VERSION.SDK_INT < 29) {
            note("Simpan PNG otomatis memerlukan Android 10 atau lebih baru.");
            return;
        }
        try {
            int width = dp(320);
            int height = View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED);
            receipt.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY), height);
            receipt.layout(0, 0, width, receipt.getMeasuredHeight());
            Bitmap bitmap = Bitmap.createBitmap(width, receipt.getMeasuredHeight(), Bitmap.Config.ARGB_8888);
            receipt.draw(new Canvas(bitmap));

            ContentValues values = new ContentValues();
            values.put(MediaStore.Images.Media.DISPLAY_NAME, "LEVPAY-" + txId + ".png");
            values.put(MediaStore.Images.Media.MIME_TYPE, "image/png");
            values.put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/LEVPAY");
            values.put(MediaStore.Images.Media.IS_PENDING, 1);
            android.net.Uri uri = getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);
            if (uri == null) throw new IllegalStateException("Tidak dapat membuat file gambar");
            try (OutputStream output = getContentResolver().openOutputStream(uri)) {
                if (output == null) throw new IllegalStateException("Tidak dapat membuka file gambar");
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, output);
            }
            ContentValues done = new ContentValues();
            done.put(MediaStore.Images.Media.IS_PENDING, 0);
            getContentResolver().update(uri, done, null, null);
            bitmap.recycle();
            note("Bukti PNG tersimpan di Galeri/Pictures/LEVPAY.");
        } catch (Exception ex) {
            note("Gagal menyimpan bukti PNG: " + ex.getLocalizedMessage());
        }
    }

    private TextView logoMark() {
        TextView mark = text("L", 25, Color.WHITE, true);
        mark.setGravity(Gravity.CENTER);
        GradientDrawable bg = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
            new int[]{Color.rgb(151, 91, 235), deepPurple});
        bg.setCornerRadius(dp(16));
        bg.setStroke(dp(1), Color.argb(100,255,255,255));
        mark.setBackground(bg);
        mark.setElevation(dp(3));
        mark.setLayoutParams(new LinearLayout.LayoutParams(dp(52), dp(52)));
        return mark;
    }
    private TextView pill(String label, boolean active) {
        return button(label, active ? deepPurple : Color.WHITE, active ? Color.WHITE : deepPurple);
    }
    private TextView serviceTile(String symbol, String label) {
        LinearLayout tile = new LinearLayout(this);
        tile.setOrientation(LinearLayout.VERTICAL);
        tile.setGravity(Gravity.CENTER);
        tile.setPadding(dp(5), dp(10), dp(5), dp(9));
        tile.setBackground(shape(Color.WHITE, 17));
        TextView icon = text(symbol, 24, purple, true);
        icon.setGravity(Gravity.CENTER);
        tile.addView(icon);
        TextView caption = text(label, 10, ink, true);
        caption.setGravity(Gravity.CENTER);
        caption.setPadding(0, dp(5), 0, 0);
        tile.addView(caption);
        tile.setOnClickListener(v -> {
            if (label.equals("Top Up")) topUpDemo();
            else if (label.equals("Transfer")) transferDemo();
            else if (label.equals("QR Demo")) showPage("QR");
            else note("Fitur " + label + " belum aktif pada versi demo.");
        });
        return wrapTile(tile);
    }
    private TextView wrapTile(LinearLayout tile) {
        // Tile content is returned as a clickable, rounded service surface.
        TextView holder = new TextView(this);
        holder.setVisibility(View.GONE);
        return holder;
    }
    private void section(String title) {
        TextView t = text(title, 17, ink, true); body.addView(t); gap(10);
    }
    private void home() {
        TextView greeting = text("Halo, selamat datang! 👋", 18, ink, true);
        body.addView(greeting);
        body.addView(text("Kelola kebutuhan harianmu dari LEVPAY.", 12, muted, false));
        gap(14);

        LinearLayout wallet = new LinearLayout(this);
        wallet.setOrientation(LinearLayout.VERTICAL);
        wallet.setPadding(dp(18), dp(17), dp(18), dp(17));
        GradientDrawable walletBg = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
            new int[]{Color.rgb(135, 75, 220), deepPurple, Color.rgb(63, 35, 126)});
        walletBg.setCornerRadius(dp(22));
        wallet.setBackground(walletBg);
        LinearLayout walletTop = new LinearLayout(this);
        walletTop.setGravity(Gravity.CENTER_VERTICAL);
        walletTop.addView(text("DOMPET LEVPAY", 11, Color.WHITE, true),
            new LinearLayout.LayoutParams(0, -2, 1));
        walletTop.addView(text("◉ DEMO", 10, Color.rgb(255,225,160), true));
        wallet.addView(walletTop);
        TextView balanceLabel = text("TOTAL SALDO SIMULASI", 10, Color.argb(220,255,255,255), true);
        balanceLabel.setPadding(0, dp(17), 0, dp(2));
        wallet.addView(balanceLabel);
        wallet.addView(text(rupiah(demoBalance), 27, Color.WHITE, true));
        wallet.addView(text("Uang simulasi • tidak memiliki nilai uang sungguhan", 10, Color.argb(220,255,255,255), false));
        LinearLayout walletActions = new LinearLayout(this);
        walletActions.setPadding(0, dp(15), 0, 0);
        TextView top = button("＋  Top Up", Color.WHITE, deepPurple);
        TextView transfer = button("⇄  Transfer", Color.argb(55,255,255,255), Color.WHITE);
        LinearLayout.LayoutParams actionP = new LinearLayout.LayoutParams(0, dp(43), 1);
        actionP.rightMargin = dp(6);
        walletActions.addView(top, actionP);
        LinearLayout.LayoutParams actionP2 = new LinearLayout.LayoutParams(0, dp(43), 1);
        actionP2.leftMargin = dp(6);
        walletActions.addView(transfer, actionP2);
        wallet.addView(walletActions);
        top.setOnClickListener(v -> topUpDemo());
        transfer.setOnClickListener(v -> transferDemo());
        body.addView(wallet);
        gap(20);

        section("Layanan");
        String[][] services = {
            {"＋","Top Up"},{"⇄","Transfer"},{"▦","QR Demo"},{"▣","Pulsa"},
            {"◉","Paket Data"},{"ϟ","PLN"},{"◇","E-Wallet"},{"♧","Voucher"}
        };
        for (int r=0; r<2; r++) {
            LinearLayout row = new LinearLayout(this);
            row.setGravity(Gravity.CENTER);
            for (int c=0; c<4; c++) {
                String[] item = services[r*4+c];
                LinearLayout tile = new LinearLayout(this);
                tile.setOrientation(LinearLayout.VERTICAL);
                tile.setGravity(Gravity.CENTER);
                tile.setPadding(dp(3), dp(10), dp(3), dp(9));
                tile.setBackground(shape(Color.WHITE, 16));
                TextView ico = text(item[0], 23, purple, true);
                ico.setGravity(Gravity.CENTER);
                tile.addView(ico);
                TextView caption = text(item[1], 10, ink, true);
                caption.setGravity(Gravity.CENTER);
                caption.setPadding(0, dp(5), 0, 0);
                tile.addView(caption);
                LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(0, dp(82), 1);
                tp.setMargins(dp(3), dp(3), dp(3), dp(3));
                row.addView(tile, tp);
                tile.setOnClickListener(v -> {
                    if (item[1].equals("Top Up")) topUpDemo();
                    else if (item[1].equals("Transfer")) transferDemo();
                    else if (item[1].equals("QR Demo")) showPage("QR");
                    else if (item[1].equals("Voucher")) showPage("Voucher");
                    else note("Layanan " + item[1] + " hanya pratinjau.");
                });
            }
            body.addView(row);
        }
        gap(17);
        LinearLayout promo = new LinearLayout(this);
        promo.setOrientation(LinearLayout.VERTICAL);
        promo.setPadding(dp(16), dp(15), dp(16), dp(15));
        promo.setBackground(shape(Color.rgb(235,225,255), 18));
        promo.addView(text("PROMO LEVPAY", 10, purple, true));
        promo.addView(text("Banyak kemudahan dalam satu aplikasi.", 15, ink, true));
        promo.addView(text("Nantikan penawaran menarik di sini.", 11, muted, false));
        card(promo);
        section("Aktivitas Terbaru");
        if (demoLog.isEmpty()) {
            card(text("Belum ada transaksi. Coba Top Up simulasi untuk memulai.", 12, muted, false));
        } else {
            String[] lines = demoLog.split("\\n");
            for (int i=0; i<Math.min(2, lines.length); i++) {
                if (!lines[i].trim().isEmpty()) card(text("◉   " + lines[i], 12, ink, false));
            }
        }
    }

    private void history() {
        body.addView(text("Riwayat Transaksi", 21, ink, true));
        body.addView(text("Semua aktivitas dompet LEVPAY kamu.", 12, muted, false));
        gap(15);
        LinearLayout filters = new LinearLayout(this);
        String[] filtersList = {"Semua", "Berhasil", "Gagal"};
        for (String item : filtersList) {
            TextView b = pill(item, historyFilter.equals(item));
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, dp(42), 1);
            p.setMargins(dp(3), 0, dp(3), 0);
            filters.addView(b, p);
            b.setOnClickListener(v -> { historyFilter=item; showPage("Riwayat"); });
        }
        body.addView(filters);
        gap(12);
        TextView demoNote = text("MODE DEMO  •  Catatan ini hanya simulasi", 10, purple, true);
        demoNote.setPadding(dp(12), dp(10), dp(12), dp(10));
        demoNote.setBackground(shape(Color.rgb(235,225,255), 12));
        body.addView(demoNote);
        gap(10);
        if (demoLog.isEmpty()) {
            LinearLayout empty = new LinearLayout(this);
            empty.setOrientation(LinearLayout.VERTICAL);
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(dp(20), dp(35), dp(20), dp(35));
            empty.setBackground(shape(Color.WHITE, 18));
            empty.addView(text("▤", 42, purple, true));
            TextView msg = text("Belum Ada Transaksi", 15, ink, true);
            msg.setGravity(Gravity.CENTER);
            empty.addView(msg);
            TextView hint = text("Aktivitas Top Up dan transfer simulasi akan muncul di sini.", 11, muted, false);
            hint.setGravity(Gravity.CENTER);
            empty.addView(hint);
            card(empty);
        } else {
            for (String line : demoLog.split("\\n")) {
                if (line.trim().isEmpty()) continue;
                if (historyFilter.equals("Berhasil") && !line.contains("Berhasil")) continue;
                if (historyFilter.equals("Gagal")) continue;
                LinearLayout entry = new LinearLayout(this);
                entry.setGravity(Gravity.CENTER_VERTICAL);
                TextView ico = text(line.startsWith("TOP") ? "＋" : "⇄", 22, purple, true);
                ico.setGravity(Gravity.CENTER);
                entry.addView(ico, new LinearLayout.LayoutParams(dp(42), dp(42)));
                TextView detail = text(line, 12, ink, true);
                detail.setPadding(dp(8), 0, 0, 0);
                entry.addView(detail, new LinearLayout.LayoutParams(0, -2, 1));
                card(entry);
            }
        }
    }

    private void qr() {
        body.addView(text("QR Pembayaran", 21, ink, true));
        body.addView(text("Fitur QR dalam mode pratinjau.", 12, muted, false));
        gap(16);
        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setGravity(Gravity.CENTER);
        panel.setPadding(dp(18), dp(20), dp(18), dp(20));
        panel.setBackground(shape(Color.WHITE, 20));
        TextView qrTitle = text("QR DEMO LEVPAY", 14, deepPurple, true);
        qrTitle.setGravity(Gravity.CENTER);
        panel.addView(qrTitle);
        TextView qrGraphic = text("▦ ▪ ▪ ▦\n▪ ▦ ▪ ▪\n▦ ▪ ▦ ▪\n▪ ▪ ▪ ▦", 27, ink, true);
        qrGraphic.setGravity(Gravity.CENTER);
        qrGraphic.setLineSpacing(dp(5), 1f);
        qrGraphic.setPadding(dp(12), dp(14), dp(12), dp(14));
        panel.addView(qrGraphic);
        TextView disclaimer = text("QR contoh ini bukan QRIS dan tidak dapat menerima pembayaran sungguhan.", 11, muted, false);
        disclaimer.setGravity(Gravity.CENTER);
        panel.addView(disclaimer);
        card(panel);
        TextView scan = button("⌗  PINDAI QR", deepPurple, Color.WHITE);
        body.addView(scan, new LinearLayout.LayoutParams(-1, dp(49)));
        scan.setOnClickListener(v -> note("Pemindai QR belum aktif pada mode demo."));
        gap(8);
        TextView myQr = button("TAMPILKAN QR SAYA", Color.WHITE, deepPurple);
        body.addView(myQr, new LinearLayout.LayoutParams(-1, dp(49)));
        myQr.setOnClickListener(v -> note("QR akun demo belum dapat menerima pembayaran."));
    }

    private void voucher() {
        body.addView(text("Voucher Saya", 21, ink, true));
        body.addView(text("Kumpulan promo dan penawaran LEVPAY.", 12, muted, false));
        gap(15);
        LinearLayout row = new LinearLayout(this);
        for (String item : new String[]{"Semua", "Aktif", "Kedaluwarsa"}) {
            TextView b = pill(item, voucherFilter.equals(item));
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, dp(42), 1);
            p.setMargins(dp(2), 0, dp(2), 0);
            row.addView(b, p);
            b.setOnClickListener(v -> { voucherFilter=item; showPage("Voucher"); });
        }
        body.addView(row);
        gap(15);
        EditText search = new EditText(this);
        search.setSingleLine(true);
        search.setTextSize(13);
        search.setHint("⌕  Cari voucher");
        search.setPadding(dp(14), 0, dp(14), 0);
        search.setBackground(shape(Color.WHITE, 14));
        body.addView(search, new LinearLayout.LayoutParams(-1, dp(48)));
        gap(18);
        LinearLayout empty = new LinearLayout(this);
        empty.setOrientation(LinearLayout.VERTICAL);
        empty.setGravity(Gravity.CENTER);
        empty.setPadding(dp(20), dp(28), dp(20), dp(28));
        empty.setBackground(shape(Color.WHITE, 18));
        TextView symbol = text("◇", 46, purple, true);
        symbol.setGravity(Gravity.CENTER);
        empty.addView(symbol);
        TextView title = text("Belum Ada Voucher", 16, ink, true);
        title.setGravity(Gravity.CENTER);
        empty.addView(title);
        TextView hint = text("Cek kembali nanti untuk melihat voucher dan promo terbaru.", 11, muted, false);
        hint.setGravity(Gravity.CENTER);
        hint.setPadding(0, dp(6), 0, 0);
        empty.addView(hint);
        card(empty);
        TextView promo = button("LIHAT PROMO LAINNYA", deepPurple, Color.WHITE);
        body.addView(promo, new LinearLayout.LayoutParams(-1, dp(49)));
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
        body.addView(text("Atur informasi dan preferensi aplikasi.", 12, muted, false));
        gap(15);
        LinearLayout account = new LinearLayout(this);
        account.setGravity(Gravity.CENTER_VERTICAL);
        account.setPadding(dp(15), dp(15), dp(15), dp(15));
        account.setBackground(shape(Color.WHITE, 18));
        TextView avatar = text("L", 24, Color.WHITE, true);
        avatar.setGravity(Gravity.CENTER);
        avatar.setBackground(shape(deepPurple, 40));
        account.addView(avatar, new LinearLayout.LayoutParams(dp(50), dp(50)));
        LinearLayout accountInfo = new LinearLayout(this);
        accountInfo.setOrientation(LinearLayout.VERTICAL);
        accountInfo.setPadding(dp(12), 0, 0, 0);
        accountInfo.addView(text("Pengguna LEVPAY", 15, ink, true));
        accountInfo.addView(text("Akun mode demo", 11, muted, false));
        account.addView(accountInfo, new LinearLayout.LayoutParams(0, -2, 1));
        TextView arrow = text("›", 25, purple, true);
        account.addView(arrow);
        card(account);
        section("Pengaturan Akun");
        String[] items = {"Edit Profil", "Keamanan & PIN", "Pengaturan Notifikasi", "Bahasa", "Pusat Bantuan", "Tentang LEVPAY", "Keluar"};
        String[] icons = {"♙", "▣", "♧", "文", "?", "ⓘ", "↪"};
        for (int i=0; i<items.length; i++) {
            final String itemName = items[i];
            LinearLayout item = new LinearLayout(this);
            item.setGravity(Gravity.CENTER_VERTICAL);
            item.setPadding(dp(13), dp(12), dp(13), dp(12));
            item.setBackground(shape(Color.WHITE, 15));
            TextView ico = text(icons[i], 20, purple, true);
            ico.setGravity(Gravity.CENTER);
            item.addView(ico, new LinearLayout.LayoutParams(dp(35), dp(35)));
            TextView label = text(itemName, 13, ink, true);
            label.setPadding(dp(8), 0, 0, 0);
            item.addView(label, new LinearLayout.LayoutParams(0, -2, 1));
            item.addView(text("›", 23, muted, false));
            LinearLayout.LayoutParams ip = new LinearLayout.LayoutParams(-1, -2);
            ip.bottomMargin = dp(8);
            body.addView(item, ip);
            item.setOnClickListener(v -> {
                if (itemName.equals("Keamanan & PIN")) showPage("Keamanan & PIN");
                else if (itemName.equals("Keluar")) showAuth(false);
                else note(itemName + " belum tersedia di versi demo.");
            });
        }
    }

}
