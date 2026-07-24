package com.lolchest.android.ui;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.lolchest.android.R;
import com.lolchest.android.service.GiftClaimService;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private TextView tvUIN;
    private TextView tvLogs;
    private TextView tvSuccess;
    private TextView tvLimit;
    private TextView tvError;
    private TextView tvEssence;
    private Button btnClaim;
    private Button btnLogout;

    private String cookies;
    private String uin;
    private boolean isClaiming = false;

    private Handler handler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvUIN = findViewById(R.id.tvUIN);
        tvLogs = findViewById(R.id.tvLogs);
        tvSuccess = findViewById(R.id.tvSuccess);
        tvLimit = findViewById(R.id.tvLimit);
        tvError = findViewById(R.id.tvError);
        tvEssence = findViewById(R.id.tvEssence);
        btnClaim = findViewById(R.id.btnClaim);
        btnLogout = findViewById(R.id.btnLogout);

        Intent intent = getIntent();
        cookies = intent.getStringExtra("cookies");
        uin = intent.getStringExtra("uin");

        if (cookies == null || cookies.isEmpty()) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        tvUIN.setText("👤 UIN: " + uin);
        btnClaim.setEnabled(true);

        addLog("✅ 登录成功");
        addLog("📋 UIN: " + uin);
        addLog("📦 共 " + GiftClaimService.GIFT_AREAS.size() + " 个大区");

        btnClaim.setOnClickListener(v -> claimGifts());

        btnLogout.setOnClickListener(v -> {
            Intent loginIntent = new Intent(MainActivity.this, LoginActivity.class);
            loginIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(loginIntent);
            finish();
        });
    }

    private void claimGifts() {
        if (isClaiming) return;

        isClaiming = true;
        btnClaim.setEnabled(false);
        btnClaim.setText(R.string.claiming);

        tvSuccess.setText("0");
        tvLimit.setText("0");
        tvError.setText("0");
        tvEssence.setText("0");

        tvLogs.setText("");

        addLog("━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        addLog("🚀 开始全服领取蓝色精粹...");
        addLog("📋 共 " + GiftClaimService.GIFT_AREAS.size() + " 个大区");
        addLog("👤 UIN: " + uin);
        addLog("━━━━━━━━━━━━━━━━━━━━━━━━━━━━");

        GiftClaimService service = new GiftClaimService(cookies);
        service.claimAllGifts(uin, new GiftClaimService.ClaimCallback() {
            @Override
            public void onLog(String message) {
                handler.post(() -> addLog(message));
            }

            @Override
            public void onProgress(int current, int total, com.lolchest.android.model.GiftClaimResult result) {
                handler.post(() -> {
                    if (result.isSuccess()) {
                        tvSuccess.setText(String.valueOf(Integer.parseInt(tvSuccess.getText().toString()) + 1));
                        tvEssence.setText(String.valueOf(Integer.parseInt(tvEssence.getText().toString()) + result.getEssenceAmount()));
                    } else if (result.getMessage().contains("限购")) {
                        tvLimit.setText(String.valueOf(Integer.parseInt(tvLimit.getText().toString()) + 1));
                    } else {
                        tvError.setText(String.valueOf(Integer.parseInt(tvError.getText().toString()) + 1));
                    }
                });
            }

            @Override
            public void onComplete(int success, int limit, int error, int essence) {
                handler.post(() -> {
                    isClaiming = false;
                    btnClaim.setEnabled(true);
                    btnClaim.setText(R.string.claim_button);

                    tvSuccess.setText(String.valueOf(success));
                    tvLimit.setText(String.valueOf(limit));
                    tvError.setText(String.valueOf(error));
                    tvEssence.setText(String.valueOf(essence));
                });
            }
        });
    }

    private void addLog(String message) {
        String timestamp = new SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(new Date());
        String logEntry = "[" + timestamp + "] " + message + "\n";
        tvLogs.append(logEntry);

        int scrollAmount = tvLogs.getLayout().getLineTop(tvLogs.getLineCount()) - tvLogs.getHeight();
        if (scrollAmount > 0) {
            tvLogs.scrollTo(0, scrollAmount);
        }
    }
}