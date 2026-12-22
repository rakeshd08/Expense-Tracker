package com.example;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.activity.SystemBarStyle;
import androidx.appcompat.app.AppCompatActivity;

/**
 * Screen 1: Welcome Screen featuring the wallet logo, tagline, and Get Started button.
 */
public class MainActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        EdgeToEdge.enable(
                this,
                SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
                SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        );
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        View content = findViewById(R.id.llWelcomeContent);
        ExpenseUtils.applyEdgeToEdgePadding(content);

        dbHelper = DatabaseHelper.getInstance(this);

        ImageView ivLogo = findViewById(R.id.ivWalletLogo);
        TextView tvAppName = findViewById(R.id.tvAppName);
        TextView tvTagline = findViewById(R.id.tvTagline);
        Button btnGetStarted = findViewById(R.id.btnGetStarted);

        // Subtle entrance motion
        ivLogo.setScaleX(0.88f);
        ivLogo.setScaleY(0.88f);
        ivLogo.setAlpha(0f);
        ivLogo.animate()
                .scaleX(1f)
                .scaleY(1f)
                .alpha(1f)
                .setDuration(420)
                .setInterpolator(new DecelerateInterpolator())
                .start();

        tvAppName.setAlpha(0f);
        tvAppName.setTranslationY(18f);
        tvAppName.animate()
                .alpha(1f)
                .translationY(0f)
                .setStartDelay(100)
                .setDuration(380)
                .start();

        tvTagline.setAlpha(0f);
        tvTagline.animate()
                .alpha(1f)
                .setStartDelay(180)
                .setDuration(360)
                .start();

        btnGetStarted.setOnClickListener(v -> handleGetStarted());
    }

    private void handleGetStarted() {
        if (dbHelper.getMonthCount() > 0) {
            Intent intent = new Intent(MainActivity.this, DashboardActivity.class);
            startActivity(intent);
        } else {
            Intent intent = new Intent(MainActivity.this, CreateMonthActivity.class);
            intent.putExtra(ExpenseUtils.EXTRA_FROM_WELCOME, true);
            startActivity(intent);
        }
        ExpenseUtils.applyForwardTransition(this);
    }
}
