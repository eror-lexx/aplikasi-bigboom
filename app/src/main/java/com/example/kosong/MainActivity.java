
package com.example.kosong;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.net.Uri;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;

public class MainActivity extends Activity {

    private TextView fileName;
    private Button importButton;
    private Uri selectedFile;

    private static final int PICK_FILE = 1001;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        createUI();
    }

    private void createUI() {

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setPadding(28, 28, 28, 28);
        layout.setBackgroundColor(Color.WHITE);

        TextView title = new TextView(this);
        title.setText("LEDON");
        title.setTextSize(28);
        title.setTextColor(Color.BLACK);
        title.setTypeface(null, Typeface.BOLD);
        title.setGravity(Gravity.CENTER);

        layout.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("Minecraft Bedrock Importer");
        subtitle.setTextSize(13);
        subtitle.setTextColor(Color.GRAY);
        subtitle.setGravity(Gravity.CENTER);

        layout.addView(subtitle);

        fileName = new TextView(this);
        fileName.setText("No file selected");
        fileName.setTextSize(14);
        fileName.setTextColor(Color.DKGRAY);
        fileName.setGravity(Gravity.CENTER);
        fileName.setPadding(10, 30, 10, 30);

        layout.addView(fileName);

        Button selectButton = new Button(this);
        selectButton.setText("＋ Select MCpack");
        selectButton.setAllCaps(false);

        layout.addView(selectButton);

        importButton = new Button(this);
        importButton.setText("Import to Minecraft");
        importButton.setAllCaps(false);
        importButton.setEnabled(false);

        layout.addView(importButton);

        selectButton.setOnClickListener(v -> {

            Intent intent = new Intent(
                Intent.ACTION_OPEN_DOCUMENT
            );

            intent.addCategory(
                Intent.CATEGORY_OPENABLE
            );

            intent.setType("*/*");

            startActivityForResult(
                intent,
                PICK_FILE
            );
        });

        importButton.setOnClickListener(v -> {

            if (selectedFile != null) {
                sendToMinecraft();
            }
        });

        setContentView(layout);
    }

    @Override
    protected void onActivityResult(
        int requestCode,
        int resultCode,
        Intent data
    ) {

        super.onActivityResult(
            requestCode,
            resultCode,
            data
        );

        if (requestCode == PICK_FILE &&
            resultCode == RESULT_OK &&
            data != null) {

            Uri uri = data.getData();

            if (uri == null) return;

            String name = getContentResolver()
                .query(uri, null, null, null, null)
                .getColumnIndex(
                    android.provider.OpenableColumns.DISPLAY_NAME
                ) >= 0 ? getName(uri) : "";

            if (name == null ||
                !name.toLowerCase().endsWith(".mcpack")) {

                fileName.setText("Invalid MCpack file");
                return;
            }

            selectedFile = uri;

            fileName.setText(name);

            importButton.setEnabled(true);
        }
    }

    private String getName(Uri uri) {

        android.database.Cursor cursor =
            getContentResolver().query(
                uri,
                null,
                null,
                null,
                null
            );

        if (cursor == null) return null;

        try {
            if (cursor.moveToFirst()) {

                int index = cursor.getColumnIndex(
                    android.provider.OpenableColumns.DISPLAY_NAME
                );

                if (index >= 0) {
                    return cursor.getString(index);
                }
            }
        } finally {
            cursor.close();
        }

        return null;
    }

    private void sendToMinecraft() {

        // Akan kita sambungkan ke ContentProvider
        // pada tahap berikutnya.
    }
            }
