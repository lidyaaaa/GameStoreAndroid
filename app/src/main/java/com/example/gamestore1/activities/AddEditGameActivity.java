package com.example.gamestore1.activities;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import com.example.gamestore1.R;
import com.example.gamestore1.database.DBHelper;
import com.example.gamestore1.model.Game;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;

public class AddEditGameActivity extends AppCompatActivity {
    private static final int PICK_IMAGE_REQUEST = 1;

    private EditText etTitle, etDescription, etPrice, etCategory, etImageUrl;
    private Button btnSave, btnSelectImage;
    private ImageView ivGameImage;

    private DBHelper dbHelper;
    private String currentImagePath = "";
    private String mode;
    private int gameId;
    private Game currentGame;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_game);

        dbHelper = new DBHelper(this);
        mode = getIntent().getStringExtra("mode");
        gameId = getIntent().getIntExtra("game_id", -1);

        initViews();
        setupMode();
    }

    private void setupMode() {
    }

    private void initViews() {
        etTitle = findViewById(R.id.etTitle);
        etDescription = findViewById(R.id.etDescription);
        etPrice = findViewById(R.id.etPrice);
        etCategory = findViewById(R.id.etCategory);
        etImageUrl = findViewById(R.id.etImageUrl);
        btnSave = findViewById(R.id.btnSave);
        btnSelectImage = findViewById(R.id.btnSelectImage);
        ivGameImage = findViewById(R.id.ivGameImage);

        // Sembunyikan URL input awalnya
        etImageUrl.setVisibility(View.GONE);

        btnSelectImage.setOnClickListener(v -> showImageOptions());
        btnSave.setOnClickListener(v -> saveGame());
    }

    private void showImageOptions() {
        String[] options = {"Use Image URL", "Select from Gallery", "Cancel"};

        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(this);
        builder.setTitle("Choose Image Source");
        builder.setItems(options, (dialog, which) -> {
            switch (which) {
                case 0: // Use URL
                    etImageUrl.setVisibility(View.VISIBLE);
                    break;
                case 1: // Select from Gallery
                    etImageUrl.setVisibility(View.GONE);
                    selectImageFromGallery();
                    break;
                case 2: // Cancel
                    dialog.dismiss();
                    break;
            }
        });
        builder.show();
    }

    private void selectImageFromGallery() {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("image/*");

        try {
            startActivityForResult(Intent.createChooser(intent, "Select Picture"), PICK_IMAGE_REQUEST);
        } catch (Exception e) {
            Toast.makeText(this, "No gallery app found", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null && data.getData() != null) {
            Uri imageUri = data.getData();
            try {
                Bitmap bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), imageUri);
                ivGameImage.setImageBitmap(bitmap);

                // Save image to internal storage
                currentImagePath = saveImageToInternalStorage(bitmap);
                Toast.makeText(this, "Image selected successfully", Toast.LENGTH_SHORT).show();
            } catch (IOException e) {
                e.printStackTrace();
                Toast.makeText(this, "Failed to load image", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private String saveImageToInternalStorage(Bitmap bitmap) {
        String filename = "game_" + System.currentTimeMillis() + ".png";
        File file = new File(getFilesDir(), filename);

        try (FileOutputStream out = new FileOutputStream(file)) {
            bitmap.compress(Bitmap.CompressFormat.PNG, 90, out);
            return file.getAbsolutePath();
        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Failed to save image", Toast.LENGTH_SHORT).show();
            return "";
        }
    }

    private void saveGame() {
        String title = etTitle.getText().toString().trim();
        String description = etDescription.getText().toString().trim();
        String priceStr = etPrice.getText().toString().trim();
        String category = etCategory.getText().toString().trim();
        String imageUrl = etImageUrl.getText().toString().trim();

        if (title.isEmpty() || description.isEmpty() || priceStr.isEmpty() || category.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        double price;
        try {
            price = Double.parseDouble(priceStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Please enter a valid price", Toast.LENGTH_SHORT).show();
            return;
        }

        // Jika user pilih URL, gunakan URL. Jika tidak, gunakan local path
        String finalImagePath = !imageUrl.isEmpty() ? imageUrl : currentImagePath;

        if ("add".equals(mode)) {
            Game game = new Game(title, description, price, category, finalImagePath);
            long result = dbHelper.addGame(game);
            if (result != -1) {
                Toast.makeText(this, "Game added successfully!", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Failed to add game", Toast.LENGTH_SHORT).show();
            }
        } else if ("edit".equals(mode)) {
            if (currentGame != null) {
                currentGame.setTitle(title);
                currentGame.setDescription(description);
                currentGame.setPrice(price);
                currentGame.setCategory(category);
                currentGame.setImagePath(finalImagePath);

                int result = dbHelper.updateGame(currentGame);
                if (result > 0) {
                    Toast.makeText(this, "Game updated successfully!", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(this, "Failed to update game", Toast.LENGTH_SHORT).show();
                }
            }
        }
    }

    // Class untuk load image dari URL (buat preview)
    private class LoadImageFromURL extends AsyncTask<String, Void, Bitmap> {
        @Override
        protected Bitmap doInBackground(String... urls) {
            String imageURL = urls[0];
            Bitmap bitmap = null;
            try {
                InputStream in = new java.net.URL(imageURL).openStream();
                bitmap = BitmapFactory.decodeStream(in);
            } catch (Exception e) {
                e.printStackTrace();
            }
            return bitmap;
        }

        @Override
        protected void onPostExecute(Bitmap result) {
            if (result != null) {
                ivGameImage.setImageBitmap(result);
                Toast.makeText(AddEditGameActivity.this, "Image loaded from URL", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(AddEditGameActivity.this, "Failed to load image from URL", Toast.LENGTH_SHORT).show();
            }
        }
    }
}