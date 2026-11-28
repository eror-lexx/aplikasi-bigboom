
package com.example.kosong;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.content.ContentValues;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;
import android.provider.OpenableColumns;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.IOException;

public class MainActivity extends Activity {

    private static final int PICK_FILE = 1001;

    private TextView fileNameText;
    private Button importButton;
    private Uri selectedUri;
    private String selectedName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setPadding(32, 32, 32, 32);
        layout.setBackgroundColor(0xFFFFFFFF);

        TextView title = new TextView(this);
        title.setText("MCpack Importer");
        title.setTextSize(24);
        title.setTextColor(0xFF111111);
        title.setGravity(Gravity.CENTER);

        Button selectButton = new Button(this);
        selectButton.setText("Select MCpack");

        fileNameText = new TextView(this);
        fileNameText.setText("No file selected");
        fileNameText.setTextSize(14);
        fileNameText.setTextColor(0xFF555555);
        fileNameText.setGravity(Gravity.CENTER);
        fileNameText.setPadding(0, 24, 0, 24);

        importButton = new Button(this);
        importButton.setText("Import to Minecraft");
        importButton.setVisibility(View.GONE);

        layout.addView(title);
        layout.addView(selectButton);
        layout.addView(fileNameText);
        layout.addView(importButton);

        setContentView(layout);

        selectButton.setOnClickListener(v -> selectFile());

        importButton.setOnClickListener(v -> importToMinecraft());
    }

    private void selectFile() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.setType("*/*");
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        startActivityForResult(intent, PICK_FILE);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_FILE && resultCode == RESULT_OK && data != null) {
            Uri uri = data.getData();

            if (uri == null) return;

            String name = getName(uri);

            if (name == null || !name.toLowerCase().endsWith(".mcpack")) {
                Toast.makeText(this, "Pilih file .mcpack", Toast.LENGTH_LONG).show();
                return;
            }

            selectedUri = uri;
            selectedName = name;

            fileNameText.setText(name);
            importButton.setVisibility(View.VISIBLE);
        }
    }

    private String getName(Uri uri) {
        Cursor cursor = null;

        try {
            cursor = getContentResolver().query(
                uri,
                null,
                null,
                null,
                null
            );

            if (cursor != null && cursor.moveToFirst()) {
                int index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);

                if (index >= 0) {
                    return cursor.getString(index);
                }
            }
        } catch (Exception e) {
            return null;
        } finally {
            if (cursor != null) cursor.close();
        }

        return null;
    }

    private File copyToCache(Uri uri) throws IOException {
        String fileName = selectedName;

        if (fileName == null) {
            throw new IOException("Nama file tidak ditemukan");
        }

        File outputFile = new File(getCacheDir(), fileName);

        try (
            InputStream input = getContentResolver().openInputStream(uri);
            FileOutputStream output = new FileOutputStream(outputFile)
        ) {
            if (input == null) {
                throw new IOException("Tidak bisa membaca file");
            }

            byte[] buffer = new byte[8192];
            int length;

            while ((length = input.read(buffer)) != -1) {
                output.write(buffer, 0, length);
            }
        }

        return outputFile;
    }

    private void importToMinecraft() {
        if (selectedUri == null) return;

        try {
            File file = copyToCache(selectedUri);

            Uri contentUri = Uri.parse(
                "content://" + getPackageName() + ".mcpackprovider/" + file.getName()
            );

            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setDataAndType(contentUri, "application/octet-stream");
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

            Intent chooser = Intent.createChooser(
                intent,
                "Open MCpack with"
            );

            startActivity(chooser);

        } catch (Exception e) {
            Toast.makeText(
                this,
                "Import gagal: " + e.getMessage(),
                Toast.LENGTH_LONG
            ).show();
        }
    }
}
