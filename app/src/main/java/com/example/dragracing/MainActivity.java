package com.example.dragracing;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.view.MotionEvent;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {
    private DragView game;
    private int cameraMode = 0; // 0 traseira, 1 lateral, 2 interior

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        game = new DragView(this);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.rgb(8,12,20));

        TextView hud = new TextView(this);
        hud.setTextColor(Color.WHITE);
        hud.setTextSize(17);
        hud.setGravity(Gravity.CENTER);
        hud.setText("DRAG RACING 3D     MOEDAS: ∞     DIAMANTES: ∞");
        root.addView(hud, new LinearLayout.LayoutParams(-1,48));
        root.addView(game, new LinearLayout.LayoutParams(-1,0,1));

        LinearLayout controls = new LinearLayout(this);
        controls.setGravity(Gravity.CENTER);
        Button shift = new Button(this); shift.setText("MUDAR");
        Button throttle = new Button(this); throttle.setText("ACELERAR");
        Button camera = new Button(this); camera.setText("CÂMARA: TRASEIRA");
        controls.addView(shift,new LinearLayout.LayoutParams(0,60,1));
        controls.addView(throttle,new LinearLayout.LayoutParams(0,60,1));
        controls.addView(camera,new LinearLayout.LayoutParams(0,60,1));
        root.addView(controls,new LinearLayout.LayoutParams(-1,68));

        throttle.setOnTouchListener((v,e)->{
            game.setThrottle(e.getAction()!=MotionEvent.ACTION_UP && e.getAction()!=MotionEvent.ACTION_CANCEL);
            return true;
        });
        shift.setOnClickListener(v -> game.shiftGear());
        camera.setOnClickListener(v -> {
            cameraMode = (cameraMode + 1) % 3;
            game.setCameraMode(cameraMode);
            if (cameraMode == 0) camera.setText("CÂMARA: TRASEIRA");
            else if (cameraMode == 1) camera.setText("CÂMARA: LATERAL");
            else camera.setText("CÂMARA: INTERIOR");
        });
        setContentView(root);
    }

    @Override protected void onPause(){super.onPause();game.onPause();}
    @Override protected void onResume(){super.onResume();game.onResume();}
}
