package com.sijot.thelastlilypad;
import java.awt.*;
import java.awt.image.*;
import javax.imageio.ImageIO;
import java.io.File;
import java.util.Arrays;

class Test extends Pond {
    BufferedImage img=new BufferedImage(720,1280,1);
    Graphics2D g=img.createGraphics();
    int[] pixels=((DataBufferInt)img.getRaster().getDataBuffer()).getData();
    float[] depth=new float[720*1280],x=new float[3],y=new float[3],z=new float[3];
    int vertices;
    public void vertex(float u,float v,float w,int c){
        int i=vertices++%3;
        z[i]=1/((11.6f-v+w)*.70710678f);
        x[i]=360+u*1024*z[i];y[i]=640-(v+w-3.2f)*724.07734f*z[i];
        if(i!=2)return;
        float ax=x[1]-x[0],ay=y[1]-y[0],bx=x[2]-x[0],by=y[2]-y[0],den=ax*by-ay*bx;
        if(Math.abs(den)<.00001f)return;
        int x0=Math.max(0,(int)Math.min(x[0],Math.min(x[1],x[2]))),x1=Math.min(719,(int)Math.max(x[0],Math.max(x[1],x[2])));
        int y0=Math.max(0,(int)Math.min(y[0],Math.min(y[1],y[2]))),y1=Math.min(1279,(int)Math.max(y[0],Math.max(y[1],y[2])));
        for(int j=y0;j<=y1;j++)for(int k=x0;k<=x1;k++){
            float dx=k+.5f-x[0],dy=j+.5f-y[0],p=(dx*by-dy*bx)/den,q=(dy*ax-dx*ay)/den;
            if(p<0||q<0||p+q>1)continue;
            float d=z[0]*(1-p-q)+z[1]*p+z[2]*q;
            if(d>depth[j*720+k]){depth[j*720+k]=d;pixels[j*720+k]=c;}
        }
    }
    public void rect(float x,float y,float w,float h,float r,int c){
        g.setColor(new Color(c));g.fillRoundRect((int)x,(int)y,(int)w,(int)h,(int)(r*2),(int)(r*2));
    }
    public void label(String s,float x,float y,int size,int c){
        g.setFont(new Font("Arial",1,size));g.setColor(new Color(c));g.drawString(s,x-g.getFontMetrics().stringWidth(s)/2,y+size*.35f);
    }
    public void sound(int i){}
    void shot(String name)throws Exception{
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
        Arrays.fill(depth,0);Arrays.fill(pixels,0);vertices=0;scene();hud();
        check(vertices<100000&&vertices%3==0);
        System.out.println(name+" "+vertices/3+" triangles");
        ImageIO.write(img,"png",new File("../../../../Previews/"+name+".png"));
    }
    static void check(boolean v){if(!v)throw new AssertionError();}
    public static void main(String[] args)throws Exception{
        Test t=new Test();t.calendar(20261217);t.step();t.shot("menu");
        for(int i=0;i<120;i++){
            t.down(360,790);
            int f=0;
            while(f++<200){
                t.step();
                if(i==4&&f==58)t.shot("croc");
                if(t.error()<.31f&&!t.badLanding(t.error(),t.duration))break;
            }
            if(!t.charging||t.badLanding(t.error(),t.duration))throw new AssertionError("No opening at "+i);
            if(i==2)t.shot("thorns");
            if(i==6)t.shot("cracked");if(i==7)t.shot("rapids");
            if(i==9)t.shot("whirlpool");
            check(t.charging);
            if(i==0)t.shot("aim");
            if(i==1){t.pause();t.step();check(t.state==5);t.down(360,458);t.down(360,458);for(int wait=0;wait<100&&(t.error()>.31f||t.held<4);wait++)t.step();}
            float e=t.error();
            t.up();
            while(t.state==2){
                if(i==1&&t.air==t.duration/2)t.shot("jump");
                t.step();
            }
            check(t.pad==i+1&&t.state==1&&((e<=.31f)==(t.combo>0)));
            if(i==0)check(t.score==25);
            if(i==1)check(t.score==75);
        }
        System.out.println("Hops "+t.pad+" perfect "+t.perfect+" score "+t.score);
        for(int i=0;i<300;i++)t.step();
        check(t.sank&&t.state==4);
        t.down(533,1170);check(t.panel==2);t.shot("daily");for(int goal=5;goal<9;goal++)check(t.data[t.slotFor(goal)]==t.targets[goal]);t.down(550,100);
        t.down(150,1160);t.down(536,326);t.down(350,1050);check(t.data[3]==1);
        t.down(147,1150);t.shot("shop");t.down(560,90);
        t.calendar(20261218);check(t.data[5]==0&&t.data[3]==1);
        t.down(330,719);for(int i=0;i<10;i++)t.step();t.up();
        for(int i=0;i<90;i++)t.step();check(t.state==4&&!t.sank&&t.combo==0);
        int jumps=0;
        for(int route=0;route<24;route++){
            t.begin();
            for(int i=0;i<80;i++){
                t.down(330,390);
                int limit=t.lifetime();
                for(int j=0;j<185;j++){
                    t.step();
                    if(t.error()<(i%2==0?.31f:.78f)&&!t.badLanding(t.error(),t.duration))break;
                }
                if(t.error()>=.8f||t.rest>=limit||t.badLanding(t.error(),t.duration))throw new AssertionError("Route "+route+" pad "+i+" hazard "+t.hazard(i+1));
                boolean center=t.error()<=.31f;
                int previousScore=t.score,oldCombo=t.combo;
                t.up();while(t.state==2)t.step();
                check(t.state==1&&t.pad==i+1);
                check(t.score-previousScore==(center?25*(oldCombo+1):10));
                if(!center)check(t.combo==0);
                jumps++;
            }
        }
        int mask=0;
        for(int i=2;i<10;i++){
            t.begin();t.pad=i;t.fx=t.px(i,t.tick);t.fz=t.pz(i);t.down(300,600);
            int kind=t.hazard(i+1);mask|=1<<kind;
            if(t.hazard(i)==3){
                int life=t.lifetime();for(int j=0;j<life;j++)t.step();check(t.sank&&t.state==3);continue;
            }
            if(kind!=1&&kind!=2&&kind!=5)continue;
            for(int j=0;j<90;j++){
                t.step();
                if(t.error()<t.radius(i+1)*.90f&&t.badLanding(t.error(),t.duration))break;
            }
            check(t.badLanding(t.error(),t.duration));t.up();while(t.state==2)t.step();
            check(t.state==3);System.out.println("Hazard hit: "+t.cause);
        }
        check(mask==63);
        System.out.println("24 routes, "+jumps+" predicted hops passed");
        System.out.println("Sinking, pause, shopping, rollover, restart and miss checks passed");
    }
}

