package com.amjad.recoverchat.ui.luancherActivity;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;

import androidx.appcompat.app.AppCompatActivity;

import com.amjad.recoverchat.R;
import com.amjad.recoverchat.ui.permissionActivity.PermissionActivity;

public class LuancherActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_luancher);

        Handler handler = new Handler();
        Runnable r = new Runnable() {
            public void run() {
                startActivity(new Intent(LuancherActivity.this, PermissionActivity.class));
                finish();
            }
        };
        handler.postDelayed(r, 1000);
    }
}