package com.amjad.recoverchat.ui.DashboardActivity;

import android.os.Bundle;
import android.view.MenuItem;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.amjad.recoverchat.ui.delatemediaFragment.DelatedmediaFragment;
import com.amjad.recoverchat.ui.homeFragment.HomeFragment;
import com.amjad.recoverchat.R;
import com.amjad.recoverchat.ui.settingsFragment.SettingsFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class DashboardActivity extends AppCompatActivity implements BottomNavigationView.OnNavigationItemSelectedListener{

    private BottomNavigationView bottomNavigationView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        bottomNavigationView
                = findViewById(R.id.bottomNavigationView);

        bottomNavigationView
                .setOnNavigationItemSelectedListener(this);
        bottomNavigationView.setSelectedItemId(R.id.home);

    }

    HomeFragment homeFragment = new HomeFragment();
    DelatedmediaFragment delatedmediaFragment = new DelatedmediaFragment();
    SettingsFragment settingsFragment = new SettingsFragment();

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.home){
            loadFragment(homeFragment);
            return true;
        }else if (id == R.id.deletedmedia){
            loadFragment(delatedmediaFragment);
            return true;
        }else if (id == R.id.settings){
            loadFragment(settingsFragment);
            return true;
        }
        return false;
    }
    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.flFragment, fragment)
                .commit();
    }
}