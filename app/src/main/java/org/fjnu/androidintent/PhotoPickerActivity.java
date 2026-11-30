package org.fjnu.androidintent;

import android.content.ActivityNotFoundException;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;

public class PhotoPickerActivity extends AppCompatActivity {

    private static final String KEY_SELECTED_URI = "selected_image_uri";

    private ImageView ivPreview;
    private TextView tvPlaceholder;
    private MaterialButton btnSelectPhoto;
    private Uri selectedImageUri;

    // 通过 Activity Result API 注册系统照片选择器
    private final ActivityResultLauncher<PickVisualMediaRequest> pickMedia =
            registerForActivityResult(new ActivityResultContracts.PickVisualMedia(), uri -> {
                if (uri != null) {
                    showSelectedImage(uri);
                } else {
                    Toast.makeText(this, "未选择任何图片", Toast.LENGTH_SHORT).show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_photo_picker);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        ivPreview = findViewById(R.id.ivPreview);
        tvPlaceholder = findViewById(R.id.tvPlaceholder);
        btnSelectPhoto = findViewById(R.id.btnSelectPhoto);

        if (savedInstanceState != null) {
            String uriString = savedInstanceState.getString(KEY_SELECTED_URI);
            if (uriString != null) {
                showSelectedImage(Uri.parse(uriString));
            }
        }

        btnSelectPhoto.setOnClickListener(v -> {
            PickVisualMediaRequest request = new PickVisualMediaRequest.Builder()
                    .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE)
                    .build();
            try {
                pickMedia.launch(request);
            } catch (ActivityNotFoundException e) {
                Toast.makeText(this, "未找到可用的照片选择器", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        if (selectedImageUri != null) {
            outState.putString(KEY_SELECTED_URI, selectedImageUri.toString());
        }
    }

    private void showSelectedImage(@NonNull Uri uri) {
        selectedImageUri = uri;
        ivPreview.setImageURI(uri);
        ivPreview.setVisibility(View.VISIBLE);
        tvPlaceholder.setVisibility(View.GONE);
        btnSelectPhoto.setText("重新选择");
    }
}