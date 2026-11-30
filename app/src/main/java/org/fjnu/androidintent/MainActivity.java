package org.fjnu.androidintent;

import android.content.Intent;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        MaterialButton btnExp1 = findViewById(R.id.btnExp1);
        MaterialButton btnExp2 = findViewById(R.id.btnExp2);

        // 显式 Intent 跳转到实验一
        btnExp1.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, PhotoPickerActivity.class);
            startActivity(intent);
        });

        // 显式 Intent 跳转到实验二
        btnExp2.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, IntentToolboxActivity.class);
            startActivity(intent);
        });
    }
}