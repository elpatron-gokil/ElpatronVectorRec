package com.transsion.xos.recorder;

import android.app.Activity;
import android.content.Intent;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.os.*;
import android.view.*;
import android.widget.*;
import java.io.File;

public class MainActivity extends Activity {
    private Button btnRec;
    private TextView tvStatus;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout r = new LinearLayout(this);
        r.setOrientation(LinearLayout.VERTICAL);
        r.setGravity(Gravity.CENTER);
        r.setBackgroundColor(Color.parseColor("#0D1015"));
        r.setPadding(60, 60, 60, 60);

        TextView t = new TextView(this);
        t.setText("Perekam Layar XOS");
        t.setTextColor(Color.parseColor("#14C764"));
        t.setTextSize(23);
        t.setTypeface(null, Typeface.BOLD);
        t.setGravity(Gravity.CENTER);
        r.addView(t);

        tvStatus = new TextView(this);
        tvStatus.setTextSize(15);
        tvStatus.setGravity(Gravity.CENTER);
        tvStatus.setPadding(0, 40, 0, 40);
        r.addView(tvStatus);

        btnRec = new Button(this);
        btnRec.setTextSize(15);
        btnRec.setTextColor(Color.WHITE);
        btnRec.setPadding(40, 40, 40, 40);
        btnRec.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                sendBroadcast(new Intent("com.transsion.xos.recorder.ACTION_TOGGLE"));
                btnRec.postDelayed(new Runnable() { public void run() { refreshUI(); } }, 400);
            }
        });
        r.addView(btnRec);
        setContentView(r);
        refreshUI();
    }

    @Override
    protected void onResume() { super.onResume(); refreshUI(); }

    private void refreshUI() {
        boolean rec = isRecording();
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(35);
        tvStatus.setText(rec ? "Status: ● Merekam Layar (120Hz)" : "Status: Siap Merekam");
        tvStatus.setTextColor(Color.parseColor(rec ? "#FF4D4D" : "#A0AAB8"));
        btnRec.setText(rec ? "Hentikan Perekaman" : "Mulai Rekam Layar");
        bg.setColor(Color.parseColor(rec ? "#D9383A" : "#14C764"));
        btnRec.setBackground(bg);
    }

    public static boolean isRecording() {
        return new File(Environment.getExternalStorageDirectory(), "Movies/.xos_rec_state").exists();
    }
}
