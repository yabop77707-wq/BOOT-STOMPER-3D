package com.bootstomper.game;

import android.app.Activity;
import android.os.Bundle;
import android.content.Context;
import android.opengl.GLSurfaceView;
import android.opengl.GLES20;
import android.opengl.Matrix;
import android.view.MotionEvent;
import android.view.View;
import android.widget.FrameLayout;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Color;
import android.graphics.Typeface;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.util.Random;
import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

public class MainActivity extends Activity {
    private GameView game;
    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().getDecorView().setSystemUiVisibility(5894 | 1024 | 512 | 4096);
        FrameLayout root = new FrameLayout(this);
        game = new GameView(this);
        root.addView(game);
        root.addView(new Controls(this, game));
        setContentView(root);
    }
    @Override protected void onPause(){ super.onPause(); if(game!=null) game.onPause(); }
    @Override protected void onResume(){ super.onResume(); if(game!=null) game.onResume(); }

    static class GameView extends GLSurfaceView {
        final World renderer;
        volatile float moveX, moveY;
        volatile boolean stomp;
        GameView(Context c) {
            super(c); setEGLContextClientVersion(2);
            renderer = new World(this); setRenderer(renderer);
            setRenderMode(GLSurfaceView.RENDERMODE_CONTINUOUSLY);
        }
    }

    static class Controls extends View {
        final GameView game; final Paint p = new Paint(3);
        float jx, jy; boolean dragging;
        Controls(Context c, GameView g){ super(c); game=g; setLayerType(View.LAYER_TYPE_SOFTWARE,null); }
        @Override protected void onDraw(Canvas c) {
            super.onDraw(c);
            float w=getWidth(), h=getHeight();
            p.setColor(0x55303038); c.drawRoundRect(22,h-205,218,h-25,35,35,p);
            p.setColor(0x99ffffff); c.drawCircle(120,h-115,57,p);
            p.setColor(0xffe6c85a); c.drawCircle(dragging?jx:120,dragging?jy:h-115,28,p);
            p.setColor(0x88400000); c.drawCircle(w-115,h-112,77,p);
            p.setColor(0xfff0a52e); c.drawCircle(w-115,h-112,62,p);
            p.setColor(Color.WHITE); p.setTypeface(Typeface.create("sans-serif-black",Typeface.BOLD));
            p.setTextAlign(Paint.Align.CENTER); p.setTextSize(20);
            c.drawText("ТОПОТ",w-115,h-105,p); p.setTextSize(12);
            c.drawText("УДАР",w-115,h-84,p);
            p.setTextAlign(Paint.Align.LEFT); p.setTextSize(16);
            p.setColor(0xfff6f1dc); c.drawText("BOOT STOMPER 3D",24,35,p);
            p.setTextSize(12); c.drawText("ЛЕВЫЙ ДЖОЙСТИК • ПРАВАЯ КНОПКА — ТОПОТ",24,55,p);\n            p.setTextSize(15); c.drawText("РАЗДАВЛЕНО: " + game.renderer.crushed,24,80,p);
        }
        @Override public boolean onTouchEvent(MotionEvent e) {
            float x=e.getX(), y=e.getY(), w=getWidth(), h=getHeight();
            int a=e.getActionMasked();
            if(a==MotionEvent.ACTION_DOWN || a==MotionEvent.ACTION_MOVE) {
                if(x < w*0.43f && y > h*0.55f) {
                    dragging=true; float dx=x-120, dy=y-(h-115), len=(float)Math.sqrt(dx*dx+dy*dy);
                    if(len>55){dx*=55/len;dy*=55/len;}
                    jx=120+dx; jy=h-115+dy;
                    game.moveX=dx/55f; game.moveY=-dy/55f; invalidate(); return true;
                }
                if(x>w*0.72f && y>h*0.55f){game.stomp=true; invalidate(); return true;}
            }
            if(a==MotionEvent.ACTION_UP || a==MotionEvent.ACTION_CANCEL) {
                dragging=false; game.moveX=0; game.moveY=0; game.stomp=false; invalidate(); return true;
            }
            return true;
        }
    }

    static class World implements GLSurfaceView.Renderer {
        final GameView input;
        int program, pos, color, mvpLoc;
        final float[] projection=new float[16], view=new float[16], vp=new float[16], model=new float[16], mvp=new float[16];
        final Mesh cube=Mesh.cube(), sphere=Mesh.sphere();
        float px=0, pz=0, yaw=0, stompTime=0;
        int crushed=0; boolean wasStomp=false;
        final float[][] cars=new float[18][3];
        final Random random=new Random(9);
        long last=System.nanoTime();
        World(GameView v){input=v; for(int i=0;i<cars.length;i++){cars[i][0]=(random.nextFloat()-.5f)*22;cars[i][1]=(random.nextFloat()-.5f)*22;cars[i][2]=0;}}
        @Override public void onSurfaceCreated(GL10 gl,EGLConfig cfg){
            GLES20.glClearColor(.48f,.69f,.78f,1); GLES20.glEnable(GLES20.GL_DEPTH_TEST);
            String vs="attribute vec3 aPos; uniform mat4 uMVP; void main(){gl_Position=uMVP*vec4(aPos,1.0);}";
            String fs="precision mediump float; uniform vec4 uColor; void main(){gl_FragColor=uColor;}";
            int v=shader(GLES20.GL_VERTEX_SHADER,vs), f=shader(GLES20.GL_FRAGMENT_SHADER,fs);
            program=GLES20.glCreateProgram(); GLES20.glAttachShader(program,v); GLES20.glAttachShader(program,f); GLES20.glLinkProgram(program);
            pos=GLES20.glGetAttribLocation(program,"aPos"); color=GLES20.glGetUniformLocation(program,"uColor"); mvpLoc=GLES20.glGetUniformLocation(program,"uMVP");
        }
        int shader(int type,String src){int s=GLES20.glCreateShader(type);GLES20.glShaderSource(s,src);GLES20.glCompileShader(s);return s;}
        @Override public void onSurfaceChanged(GL10 gl,int w,int h){GLES20.glViewport(0,0,w,h);Matrix.perspectiveM(projection,0,55,(float)w/h,.1f,100);}
        @Override public void onDrawFrame(GL10 gl){
            GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT|GLES20.GL_DEPTH_BUFFER_BIT);
            long now=System.nanoTime(); float dt=Math.min(.05f,(now-last)/1e9f);last=now;
            float mx=input.moveX,my=input.moveY;
            if(Math.abs(mx)+Math.abs(my)>.05f){px+=mx*dt*5; pz-=my*dt*5; yaw=(float)Math.atan2(mx,my);}
            px=Math.max(-13,Math.min(13,px)); pz=Math.max(-13,Math.min(13,pz));
            if(input.stomp && !wasStomp){stompTime=.42f; for(float[] car:cars){float d=(float)Math.hypot(car[0]-px,car[1]-pz);if(d<2.1f&&car[2]<.5f){car[2]=1;crushed++;}}}
            wasStomp=input.stomp; stompTime=Math.max(0,stompTime-dt);
            float bob=stompTime>0?(float)Math.sin((.42f-stompTime)/.42f*Math.PI)*.35f:0;
            Matrix.setLookAtM(view,0,px+9*(float)Math.sin(yaw+0.65f),7.8f,pz+9*(float)Math.cos(yaw+0.65f),px,1.2f,pz,0,1,0);
            Matrix.multiplyMM(vp,0,projection,0,view,0);
            draw(cube,0,-.18f,0,32,.25f,32,0.25f,0.42f,0.29f);
            for(int i=-15;i<=15;i++){draw(cube,i,.005f,0,.025f,.012f,30,.34f,.48f,.32f);draw(cube,0,.006f,i,30,.012f,.025f,.34f,.48f,.32f);}
            for(int i=0;i<cars.length;i++){float[] car=cars[i];float s=car[2]>.5f?.38f:1;
                draw(cube,car[0],.48f*s,car[1],1.65f*s,.48f*s,.82f*s,.35f,.38f,.42f);
                draw(cube,car[0]-.05f,.95f*s,car[1],.82f*s,.34f*s,.72f*s,.22f,.55f,.68f);
                for(int side=-1;side<=1;side+=2)for(int front=-1;front<=1;front+=2)
                    draw(sphere,car[0]+front*.55f*s,.25f*s,car[1]+side*.48f*s,.22f*s,.22f*s,.13f*s,.08f,.08f,.09f);
            }
            // Tail and body
            draw(sphere,px-.52f,1.15f+bob,pz-.48f,.58f,.38f,.35f,.72f,.42f,.25f);
            draw(sphere,px,1.55f+bob,pz,.52f,.78f,.36f,.72f,.42f,.25f);
            // Head, ears, muzzle
            draw(sphere,px,2.52f+bob,pz+.03f,.62f,.58f,.48f,.78f,.49f,.31f);
            draw(sphere,px-.38f,3.02f+bob,pz,.19f,.43f,.18f,.55f,.30f,.20f);
            draw(sphere,px+.38f,3.02f+bob,pz,.19f,.43f,.18f,.55f,.30f,.20f);
            draw(sphere,px,2.35f+bob,pz+.42f,.28f,.22f,.18f,.92f,.72f,.55f);
            draw(sphere,px-.22f,2.62f+bob,pz+.43f,.055f,.07f,.04f,.05f,.04f,.03f);
            draw(sphere,px+.22f,2.62f+bob,pz+.43f,.055f,.07f,.04f,.05f,.04f,.03f);
            // Arms
            draw(sphere,px-.68f,1.72f+bob,pz,.19f,.57f,.20f,.68f,.39f,.23f);
            draw(sphere,px+.68f,1.72f+bob,pz,.19f,.57f,.20f,.68f,.39f,.23f);
            // legs and oversized yellow rubber boots
            float lift=stompTime>0?.25f:0;
            draw(sphere,px-.27f,.72f+bob+lift,pz,.22f,.42f,.22f,.65f,.37f,.23f);
            draw(sphere,px+.27f,.72f+bob,pz,.22f,.42f,.22f,.65f,.37f,.23f);
            draw(cube,px-.30f,.28f+bob+lift,pz+.12f,.38f,.34f,.52f,.95f,.62f,.10f);
            draw(cube,px+.30f,.28f+bob,pz+.12f,.38f,.34f,.52f,.95f,.62f,.10f);
            // UI-free 3D marker for the crush zone
            draw(sphere,px,.035f,pz,2.1f,.012f,2.1f,.95f,.68f,.12f);
        }
        void draw(Mesh mesh,float x,float y,float z,float sx,float sy,float sz,float r,float g,float b){
            Matrix.setIdentityM(model,0); Matrix.translateM(model,0,x,y,z); Matrix.scaleM(model,0,sx,sy,sz);
            Matrix.multiplyMM(mvp,0,vp,0,model,0); GLES20.glUseProgram(program);
            GLES20.glUniformMatrix4fv(mvpLoc,1,false,mvp,0); GLES20.glUniform4f(color,r,g,b,1);
            mesh.draw(pos);
        }
    }

    static class Mesh {
        final FloatBuffer data; final int count;
        Mesh(float[] a){count=a.length/3;data=ByteBuffer.allocateDirect(a.length*4).order(ByteOrder.nativeOrder()).asFloatBuffer();data.put(a).position(0);}
        void draw(int attr){data.position(0);GLES20.glEnableVertexAttribArray(attr);GLES20.glVertexAttribPointer(attr,3,GLES20.GL_FLOAT,false,0,data);GLES20.glDrawArrays(GLES20.GL_TRIANGLES,0,count);GLES20.glDisableVertexAttribArray(attr);}
        static Mesh cube(){
            float[] a={-1,-1,1,1,-1,1,1,1,1,-1,-1,1,1,1,1,-1,1,1, 1,-1,-1,-1,-1,-1,-1,1,-1,1,-1,-1,-1,1,-1,1,1,-1,
            -1,-1,-1,-1,-1,1,-1,1,1,-1,-1,-1,-1,1,1,-1,1,-1, 1,-1,1,1,-1,-1,1,1,-1,1,-1,1,1,1,-1,1,1,1,
            -1,1,1,1,1,1,1,1,-1,-1,1,1,1,1,-1,-1,1,-1, -1,-1,-1,1,-1,-1,1,-1,1,-1,-1,-1,1,-1,1,-1,-1,1};
            return new Mesh(a);
        }
        static Mesh sphere(){
            java.util.ArrayList<Float> v=new java.util.ArrayList<>(); int rings=10,segs=14;
            for(int i=0;i<rings;i++){double a=Math.PI*(-.5+i/(double)rings),b=Math.PI*(-.5+(i+1)/(double)rings);
                for(int j=0;j<segs;j++){double c=2*Math.PI*j/segs,d=2*Math.PI*(j+1)/segs;
                    addTri(v,a,c,b,c,b,d); addTri(v,a,c,b,d,a,d);
                }}
            float[] f=new float[v.size()];for(int i=0;i<f.length;i++)f[i]=v.get(i);return new Mesh(f);
        }
        static void addTri(java.util.ArrayList<Float> v,double a,double c,double b,double d,double e,double f){
            put(v,a,c);put(v,b,d);put(v,e,f);
        }
        static void put(java.util.ArrayList<Float> v,double a,double b){v.add((float)(Math.cos(a)*Math.cos(b)));v.add((float)Math.sin(a));v.add((float)(Math.cos(a)*Math.sin(b)));}
    }
}
