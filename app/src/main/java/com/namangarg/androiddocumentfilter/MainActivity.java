package com.namangarg.androiddocumentfilter;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import org.opencv.android.OpenCVLoader;

import java.io.InputStream;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MainActivity";
    private static final int PICK_IMAGE_REQUEST = 1;

    private ImageView imageView;
    private Button btnLoad, btnFilter;
    private Bitmap currentBitmap;
    private ShadowRemovalFilter shadowRemovalFilter;
    private boolean isOpenCVLoaded = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Khởi tạo OpenCV nâng cao
        try {
            if (!OpenCVLoader.initDebug()) {
                Log.d(TAG, "Internal OpenCV library not found. Trying System.loadLibrary...");
                System.loadLibrary("opencv_java");
                isOpenCVLoaded = true;
            } else {
                Log.d(TAG, "OpenCV initialization succeeded via initDebug.");
                isOpenCVLoaded = true;
            }
        } catch (UnsatisfiedLinkError e) {
            Log.e(TAG, "Cannot load OpenCV native library!", e);
            Toast.makeText(this, "Lỗi: Không thể nạp thư viện OpenCV!", Toast.LENGTH_LONG).show();
        }

        imageView = findViewById(R.id.imageView);
        btnLoad = findViewById(R.id.btnLoad);
        btnFilter = findViewById(R.id.btnFilter);

        shadowRemovalFilter = new ShadowRemovalFilter();

        btnLoad.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openGallery();
            }
        });

        btnFilter.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!isOpenCVLoaded) {
                    Toast.makeText(MainActivity.this, "OpenCV chưa được nạp!", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (currentBitmap != null) {
                    applyShadowRemoval();
                } else {
                    Toast.makeText(MainActivity.this, "Vui lòng chọn ảnh trước", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("image/*");
        startActivityForResult(Intent.createChooser(intent, "Select Picture"), PICK_IMAGE_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null && data.getData() != null) {
            Uri imageUri = data.getData();
            try {
                InputStream inputStream = getContentResolver().openInputStream(imageUri);
                currentBitmap = BitmapFactory.decodeStream(inputStream);
                imageView.setImageBitmap(currentBitmap);
            } catch (Exception e) {
                Log.e(TAG, "Error loading image", e);
                Toast.makeText(this, "Failed to load image", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void applyShadowRemoval() {
        shadowRemovalFilter.getShadowFilteredImage(currentBitmap, new MyCallBack<Bitmap>() {
            @Override
            public void onComplete(Bitmap result) {
                if (result != null) {
                    imageView.setImageBitmap(result);
                    Toast.makeText(MainActivity.this, "Đã xóa bóng!", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }
}
