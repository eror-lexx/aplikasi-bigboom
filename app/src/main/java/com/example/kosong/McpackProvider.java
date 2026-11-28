
package com.example.kosong;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import android.provider.OpenableColumns;

import java.io.File;
import java.io.FileNotFoundException;

public class McpackProvider extends ContentProvider {

    @Override
    public boolean onCreate() {
        return true;
    }

    @Override
    public ParcelFileDescriptor openFile(Uri uri, String mode)
            throws FileNotFoundException {

        if (!"r".equals(mode)) {
            throw new FileNotFoundException("Read only");
        }

        String fileName = uri.getLastPathSegment();

        if (fileName == null || fileName.contains("..")) {
            throw new FileNotFoundException("Invalid file");
        }

        File file = new File(getContext().getCacheDir(), fileName);

        if (!file.exists() || !file.isFile()) {
            throw new FileNotFoundException("File not found");
        }

        return ParcelFileDescriptor.open(
            file,
            ParcelFileDescriptor.MODE_READ_ONLY
        );
    }

    @Override
    public Cursor query(
            Uri uri,
            String[] projection,
            String selection,
            String[] selectionArgs,
            String sortOrder) {

        String fileName = uri.getLastPathSegment();

        if (fileName == null) return null;

        File file = new File(getContext().getCacheDir(), fileName);

        if (!file.exists() || !file.isFile()) return null;

        MatrixCursor cursor = new MatrixCursor(
            new String[] {
                OpenableColumns.DISPLAY_NAME,
                OpenableColumns.SIZE
            }
        );

        cursor.addRow(new Object[] {
            file.getName(),
            file.length()
        });

        return cursor;
    }

    @Override
    public String getType(Uri uri) {
        return "application/octet-stream";
    }

    @Override
    public Uri insert(Uri uri, ContentValues values) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int delete(Uri uri, String selection, String[] selectionArgs) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int update(
            Uri uri,
            ContentValues values,
            String selection,
            String[] selectionArgs) {
        throw new UnsupportedOperationException();
    }
}
