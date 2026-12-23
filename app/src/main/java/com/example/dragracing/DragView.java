package com.example.dragracing;

import android.content.Context;
import android.opengl.GLSurfaceView;

public class DragView extends GLSurfaceView {
    private final DragRenderer renderer;
    public DragView(Context c) {
        super(c); setEGLContextClientVersion(2);
        renderer = new DragRenderer(); setRenderer(renderer);
        setRenderMode(GLSurfaceView.RENDERMODE_CONTINUOUSLY);
    }
    public void setThrottle(boolean on){renderer.setThrottle(on);}
    public void shiftGear(){renderer.shiftGear();}
    public void setCockpit(boolean on){renderer.setCockpit(on);}
    public void setCameraMode(int mode){renderer.setCameraMode(mode);}
}
