package com.sijot.thelastlilypad;
import android.app.Activity;
import android.os.Bundle;
import android.view.*;
import android.graphics.*;
import android.media.*;
import android.opengl.GLSurfaceView;
import static android.opengl.GLES20.*;
import java.nio.*;
import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

public class Game extends Activity {
    GLSurfaceView surface;
    Overlay hud;
    MediaPlayer music;
    SoundPool sounds;
    int[] ids=new int[6];
    final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
    Canvas canvas;
    final FloatBuffer buffer=ByteBuffer.allocateDirect(4*6*100000).order(ByteOrder.nativeOrder()).asFloatBuffer();
    final Pond game=new Pond(){
        public void vertex(float x,float y,float z,int c){
            buffer.put(x).put(y).put(z).put((c>>16)/255f).put(((c>>8)&255)/255f).put((c&255)/255f);
        }
        public void rect(float x,float y,float w,float h,float r,int c){
            paint.setColor(0xff000000|c);canvas.drawRoundRect(x,y,x+w,y+h,r,r,paint);
        }
        public void label(String s,float x,float y,int size,int c){
            paint.setColor(0xff000000|c);paint.setTextSize(size);canvas.drawText(s,x,y-(paint.ascent()+paint.descent())*.5f,paint);
        }
        public void sound(int id){sounds.play(ids[id],.63f,.63f,1,0,1);}
    };
    public void onCreate(Bundle b){
        super.onCreate(b);
        paint.setTextAlign(Paint.Align.CENTER);paint.setTypeface(Typeface.DEFAULT_BOLD);
        setVolumeControlStream(AudioManager.STREAM_MUSIC);
        music=MediaPlayer.create(this,R.raw.pondsong);
        if(music!=null){music.setLooping(true);music.setVolume(.36f,.36f);}
        sounds=new SoundPool.Builder().setMaxStreams(6).setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME).build()).build();
        int[] wav={R.raw.charge,R.raw.jump,R.raw.land,R.raw.splash,R.raw.perfect,R.raw.pearl};
        for(int i=0;i<6;i++)ids[i]=sounds.load(this,wav[i],1);
        for(int i=0;i<game.data.length;i++)game.data[i]=getPreferences(0).getInt("pond"+i,0);
        surface=new GLSurfaceView(this);surface.setEGLContextClientVersion(2);
        surface.setRenderer(new Water());surface.setRenderMode(GLSurfaceView.RENDERMODE_WHEN_DIRTY);
        setContentView(surface);hud=new Overlay();addContentView(hud,new ViewGroup.LayoutParams(-1,-1));
    }
    void store(){
        if(!game.dirty)return;
        android.content.SharedPreferences.Editor e=getPreferences(0).edit();
        for(int i=0;i<game.data.length;i++)e.putInt("pond"+i,game.data[i]);
        e.apply();game.dirty=false;
    }
    public void onWindowFocusChanged(boolean f){
        super.onWindowFocusChanged(f);
        if(f)getWindow().getDecorView().setSystemUiVisibility(5894);
    }
    protected void onPause(){
        synchronized(game){game.pause();store();}
        surface.onPause();if(music!=null&&music.isPlaying())music.pause();super.onPause();
    }
    protected void onResume(){
        super.onResume();surface.onResume();hud.last=0;hud.date=0;hud.invalidate();if(music!=null)music.start();
    }
    protected void onDestroy(){if(music!=null)music.release();sounds.release();super.onDestroy();}
    class Water implements GLSurfaceView.Renderer{
        int program,pos,col;
        int shader(int type,String src){
            int id=glCreateShader(type);glShaderSource(id,src);glCompileShader(id);
            int[] ok=new int[1];glGetShaderiv(id,GL_COMPILE_STATUS,ok,0);
            if(ok[0]==0)throw new IllegalStateException(glGetShaderInfoLog(id));return id;
        }
        public void onSurfaceCreated(GL10 gl,EGLConfig cfg){
            int vs=shader(GL_VERTEX_SHADER,"attribute vec3 p;attribute vec3 color;varying lowp vec3 rgb;void main(){float d=(11.6-p.y+p.z)*0.70710678;gl_Position=vec4(p.x*2.844444,(p.y+p.z-3.2)*1.13137085,d*1.01005-0.40201,d);rgb=color;}");
            int fs=shader(GL_FRAGMENT_SHADER,"precision mediump float;varying lowp vec3 rgb;void main(){gl_FragColor=vec4(rgb,1.0);}");
            program=glCreateProgram();glAttachShader(program,vs);glAttachShader(program,fs);glLinkProgram(program);
            int[] ok=new int[1];glGetProgramiv(program,GL_LINK_STATUS,ok,0);
            if(ok[0]==0)throw new IllegalStateException(glGetProgramInfoLog(program));
            pos=glGetAttribLocation(program,"p");col=glGetAttribLocation(program,"color");
            glEnable(GL_DEPTH_TEST);glClearColor(.04f,.19f,.22f,1);
        }
        public void onSurfaceChanged(GL10 gl,int w,int h){
            float s=Math.min(w/720f,h/1280f);
            glViewport((int)((w-720*s)/2),(int)((h-1280*s)/2),(int)(720*s),(int)(1280*s));
        }
        public void onDrawFrame(GL10 gl){
            buffer.clear();synchronized(game){game.scene();}
            int count=buffer.position()/6;
            glClear(GL_COLOR_BUFFER_BIT|GL_DEPTH_BUFFER_BIT);glUseProgram(program);
            buffer.position(0);glEnableVertexAttribArray(pos);glVertexAttribPointer(pos,3,GL_FLOAT,false,24,buffer);
            buffer.position(3);glEnableVertexAttribArray(col);glVertexAttribPointer(col,3,GL_FLOAT,false,24,buffer);
            glDrawArrays(GL_TRIANGLES,0,count);
        }
    }
    class Overlay extends View {
        long last,date;double frames;
        Overlay(){super(Game.this);}
        float scale(){return Math.min(getWidth()/720f,getHeight()/1280f);}
        public boolean onTouchEvent(MotionEvent e){
            synchronized(game){
                int a=e.getActionMasked();
                if(a==MotionEvent.ACTION_DOWN)game.down(360+(e.getX()-getWidth()*.5f)/scale(),640+(e.getY()-getHeight()*.5f)/scale());
                if(a==MotionEvent.ACTION_UP)game.up();
                if(a==MotionEvent.ACTION_CANCEL)game.pause();
            }
            invalidate();return true;
        }
        protected void onDraw(Canvas c){
            long now=System.nanoTime();
            boolean active;
            synchronized(game){
                if(now-date>1000000000L||date==0){
                    java.util.Calendar d=java.util.Calendar.getInstance();
                    game.calendar(d.get(1)*10000+(1+d.get(2))*100+d.get(5));date=now;
                }
                if(last!=0)frames+=60*Math.min(.1,(now-last)*1e-9);
                last=now;while(frames>=1){game.step();frames--;}
                store();float s=scale();c.save();c.translate((getWidth()-720*s)/2,(getHeight()-1280*s)/2);
                c.scale(s,s);canvas=c;game.hud();canvas=null;c.restore();
                active=game.state==1||game.state==2;
            }
            if(getKeepScreenOn()!=active)setKeepScreenOn(active);
            surface.requestRender();postInvalidateOnAnimation();
        }
    }
}

