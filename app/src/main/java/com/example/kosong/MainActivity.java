
package com.example.kosong;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.graphics.Color;

public class MainActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        View view = new View(this);
        view.setBackgroundColor(Color.WHITE);

        setContentView(view);
    }
}
