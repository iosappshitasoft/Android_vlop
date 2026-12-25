package com.app.alhawanajd;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

import com.app.external.TouchImageView;
import com.bumptech.glide.Glide;

import timber.log.Timber;

public class SingleImageActivity extends BaseFragmentActivity {

    TouchImageView imgDisplay;
    ImageView close_button;
    String imageUrl;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_single_image);

        // Full-bleed black screen; pad close button below status bar/cutout
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        getWindow().setStatusBarColor(Color.TRANSPARENT);
        getWindow().setNavigationBarColor(Color.BLACK);
        WindowInsetsControllerCompat insetsController =
                WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        if (insetsController != null) {
            insetsController.setAppearanceLightStatusBars(false);
        }

        View rootLay = findViewById(R.id.rootLay);
        imgDisplay = findViewById(R.id.imgDisplay);
        close_button = findViewById(R.id.close_button);
        imageUrl = getIntent().getStringExtra("image");

        final int extraTop = (int) (8 * getResources().getDisplayMetrics().density);
        ViewCompat.setOnApplyWindowInsetsListener(rootLay, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            ViewGroup.MarginLayoutParams lp =
                    (ViewGroup.MarginLayoutParams) close_button.getLayoutParams();
            lp.topMargin = bars.top + extraTop;
            close_button.setLayoutParams(lp);
            return insets;
        });
        close_button.bringToFront();

        Timber.d("onCreate: imageURL %s", imageUrl);

        Glide.with(SingleImageActivity.this).load(imageUrl)
                .placeholder(R.drawable.default_profile_image)
                .into(imgDisplay);

        close_button.setOnClickListener(v -> {
            finish();
            closeActivity();
        });
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        closeActivity();
    }

    @Override
    public void onNetworkChanged(boolean isConnected) {

    }

    public void closeActivity() {
        overridePendingTransition(R.anim.anim_rtl_right_in, R.anim.anim_rtl_right_out);
    }
}
