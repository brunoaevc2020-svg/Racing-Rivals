package com.example.dragracing;

import android.opengl.GLES20;
import android.opengl.GLSurfaceView;
import android.opengl.Matrix;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

public class DragRenderer implements GLSurfaceView.Renderer {
    private int program, aPos, uColor, uMvp;
    private boolean throttle=false;
    private int gear=1, cameraMode=0;
    private float rpm=0.18f, distance=0, carBob=0;
    private final float[] projection=new float[16], view=new float[16], model=new float[16], mvp=new float[16];

    public void setThrottle(boolean b){throttle=b;}
    public void setCameraMode(int mode){cameraMode=mode;}
    public void setCockpit(boolean on){cameraMode=on?2:0;}
    public void shiftGear(){if(gear<6 && rpm>0.42f){gear++;rpm=0.28f;}}

    @Override public void onSurfaceCreated(GL10 gl,EGLConfig cfg){
        GLES20.glClearColor(0.28f,0.42f,0.55f,1); GLES20.glEnable(GLES20.GL_DEPTH_TEST);
        String vs="attribute vec4 p; uniform mat4 m; void main(){gl_Position=m*p;}";
        String fs="precision mediump float; uniform vec4 c; void main(){gl_FragColor=c;}";
        int v=shader(GLES20.GL_VERTEX_SHADER,vs), f=shader(GLES20.GL_FRAGMENT_SHADER,fs);
        program=GLES20.glCreateProgram(); GLES20.glAttachShader(program,v); GLES20.glAttachShader(program,f); GLES20.glLinkProgram(program);
        aPos=GLES20.glGetAttribLocation(program,"p");uColor=GLES20.glGetUniformLocation(program,"c");uMvp=GLES20.glGetUniformLocation(program,"m");
    }
    private int shader(int t,String s){int x=GLES20.glCreateShader(t);GLES20.glShaderSource(x,s);GLES20.glCompileShader(x);return x;}
    @Override public void onSurfaceChanged(GL10 gl,int w,int h){GLES20.glViewport(0,0,w,h);Matrix.perspectiveM(projection,0, cameraMode==2?72: cameraMode==1?48:54,(float)w/h,0.1f,120f);}
    @Override public void onDrawFrame(GL10 gl){
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT|GLES20.GL_DEPTH_BUFFER_BIT);
        if(throttle){rpm+=0.0035f;if(rpm>0.94f)rpm=0.94f;}else rpm=Math.max(0.15f,rpm-0.002f);
        distance+=throttle?(0.015f+rpm*0.03f):0.002f; carBob=(float)Math.sin(distance*8)*0.018f;

        if(cameraMode==0) {
            // Câmara traseira: perspectiva sobre o carro e a pista.
            Matrix.setLookAtM(view,0,0,4.0f,9.5f,0,0,-1.5f,0,1,0);
        } else if(cameraMode==1) {
            // Câmara lateral: acompanha o carro de lado, mostrando o arranque e a pista.
            Matrix.setLookAtM(view,0,7.8f,2.2f,4.0f,0,-0.1f,1.0f,0,1,0);
        } else {
            // Câmara interior simplificada.
            Matrix.setLookAtM(view,0,0,1.25f,2.1f,0,1.1f,-8,0,1,0);
        }

        box(0,-1.2f,-20,7f,.15f,48,.13f,.14f,.17f);
        box(-3.8f,-1.15f,-20,.6f,.12f,48,.12f,.42f,.18f);
        box(3.8f,-1.15f,-20,.6f,.12f,48,.12f,.42f,.18f);
        for(int i=0;i<18;i++){float z=-42+i*3.0f+(distance%3);box(0,-1.11f,z,.08f,.025f,1.1f,.95f,.9f,.7f);}
        for(int i=0;i<12;i++){float z=-35+i*5;
            box(-4.25f,-.65f,z,.18f,.8f,.22f,.9f,.22f,.08f);
            box(4.25f,-.65f,z,.18f,.8f,.22f,.9f,.22f,.08f);
        }

        if(cameraMode==2) {
            box(0,-.2f,-.1f,2.5f,.22f,.55f,.07f,.08f,.09f);
            box(-1.25f,.45f,-.4f,.12f,1.2f,.12f,.04f,.05f,.06f);
            box(1.25f,.45f,-.4f,.12f,1.2f,.12f,.04f,.05f,.06f);
            box(0,-.55f,-.55f,1.0f,.12f,.3f,.72f,.035f,.045f);
        } else {
            box(0,-.55f+carBob,2.2f,1.25f,.42f,2.1f,.72f,.035f,.045f);
            box(0,-.18f+carBob,2.05f,.82f,.42f,.9f,.05f,.19f,.28f);
            box(-.68f,-.82f,2.9f,.2f,.34f,.42f,.02f,.02f,.02f);
            box(.68f,-.82f,2.9f,.2f,.34f,.42f,.02f,.02f,.02f);
            box(-.68f,-.82f,1.55f,.2f,.34f,.42f,.02f,.02f,.02f);
            box(.68f,-.82f,1.55f,.2f,.34f,.42f,.02f,.02f,.02f);
        }
    }

    private void box(float x,float y,float z,float sx,float sy,float sz,float r,float g,float b){
        float[] q={
        -.5f,-.5f,-.5f,.5f,-.5f,-.5f,.5f,.5f,-.5f, -.5f,-.5f,-.5f,.5f,.5f,-.5f,-.5f,.5f,-.5f,
        -.5f,-.5f,.5f,.5f,.5f,.5f,.5f,-.5f,.5f, -.5f,-.5f,.5f,-.5f,.5f,.5f,.5f,.5f,.5f,
        -.5f,.5f,-.5f,.5f,.5f,-.5f,.5f,.5f,.5f, -.5f,.5f,-.5f,.5f,.5f,.5f,-.5f,.5f,.5f,
        -.5f,-.5f,-.5f,-.5f,-.5f,.5f,.5f,-.5f,.5f, -.5f,-.5f,-.5f,.5f,-.5f,.5f,.5f,-.5f,-.5f,
        -.5f,-.5f,-.5f,-.5f,.5f,-.5f,-.5f,.5f,.5f, -.5f,-.5f,-.5f,-.5f,.5f,.5f,-.5f,-.5f,.5f,
        .5f,-.5f,-.5f,.5f,-.5f,.5f,.5f,.5f,.5f, .5f,-.5f,-.5f,.5f,.5f,.5f,.5f,.5f,-.5f};
        FloatBuffer buf=ByteBuffer.allocateDirect(q.length*4).order(ByteOrder.nativeOrder()).asFloatBuffer();buf.put(q).position(0);
        Matrix.setIdentityM(model,0);Matrix.translateM(model,0,x,y,z);Matrix.scaleM(model,0,sx,sy,sz);
        float[] mv=new float[16];Matrix.multiplyMM(mv,0,view,0,model,0);Matrix.multiplyMM(mvp,0,projection,0,mv,0);
        GLES20.glUseProgram(program);GLES20.glUniformMatrix4fv(uMvp,1,false,mvp,0);GLES20.glUniform4f(uColor,r,g,b,1);
        GLES20.glEnableVertexAttribArray(aPos);GLES20.glVertexAttribPointer(aPos,3,GLES20.GL_FLOAT,false,0,buf);
        GLES20.glDrawArrays(GLES20.GL_TRIANGLES,0,36);GLES20.glDisableVertexAttribArray(aPos);
    }
}
