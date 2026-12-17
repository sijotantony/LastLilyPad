package com.sijot.thelastlilypad;
// Y is up. All simulation, projection inputs and sound cues use a 60 Hz clock.
public abstract class Pond {
    public abstract void vertex(float x,float y,float z,int c);
    public abstract void rect(float x,float y,float w,float h,float radius,int c);
    public abstract void label(String s,float x,float y,int size,int c);
    public abstract void sound(int id);
    // States: title, perched, jumping, splash, results, paused.
    public int state,tick,score,pad,combo,perfect,held,air,duration,rest,notice,panel;
    public int[] data=new int[11]; // best, pearls, owned, skin, date, five goals, best combo
    public boolean charging,dirty,sank;
    int previous,seed,attempt,selection;
    float fromX,fromZ,fromY,endX,endZ,offsetX,offsetZ;
    public float fx,fy,fz,cx,cz;
    int[] targets={30,8,4,15,1000};
    String[] goals={"Land 30 jumps","Hit 8 perfect landings","Reach a 4x combo","Cross 15 pads in one run","Score 1,000 in one run"};
    int[] colors={0x83da49,0xffb732,0x40d9ca,0xff8391,0xaf91fb,0xf3faf6};
    int[] price={0,8,15,25,40,65};
    String[] skins={"Sprout","Mango","Lagoon","Peach","Iris","Snow"};
    String toast="";
    float sin(float x){return (float)Math.sin(x);}
    float cos(float x){return (float)Math.cos(x);}
    float root(float x){return (float)Math.sqrt(x);}
    float cap(float v){return v>1?1:v<0?0:v;}
    float mix(float a,float b,float t){return a+(b-a)*t;}
    int code(int i){return ((i%1021)*137+seed*71+5111)%1021;}
    float difficulty(){return cap(pad/32f);}
    float radius(int i){return i==0?1.39f:1.16f-.24f*cap(i/32f);}
    float px(int i,int t){
        if(i<=0)return 0;
        return .76f*sin(code(i)*.037f)+(.26f+.36f*cap(i/30f))*sin(t*(.019f+.01f*cap(i/40f))+i*2);
    }
    float pz(int i){return i*3.78f+(i==0?0:.53f*sin(code(i)*.073f));}
    int lifetime(){return pad==0?999999:246-(int)(106*difficulty());}
    float height(int i){
        float h=.17f+.036f*sin(tick*.055f+i);
        if(i==pad&&state!=2&&pad>0)h-=.25f*cap((rest-lifetime()+42)/42f);
        return h;
    }
    public void calendar(int day){
        data[2]|=1;
        if(data[4]==day)return;
        data[4]=day;for(int i=5;i<=9;i++)data[i]=0;
        dirty=true;
    }
    void reward(int id,int val){
        int n=id+5;
        if(data[n]>=targets[id]||data[n]>=val)return;
        data[n]=val;
        if(val>=targets[id]){data[n]=targets[id];data[1]+=5;toast="Daily goal     +5 pearls";notice=65;}
    }
    void begin(){
        seed=(data[4]%991+attempt++*37)%991;
        pad=score=combo=perfect=rest=air=held=notice=0;
        fx=fz=cx=cz=offsetX=offsetZ=0;fy=height(0);
        charging=false;state=1;sank=false;
    }
    public void pause(){
        if(state==1||state==2){previous=state;charging=false;state=5;}
        dirty=true;
    }
    public void down(float x,float y){
        if(panel!=0){
            if(y<191){panel=0;return;}
            if(panel==2)return;
            for(int i=0;i<6;i++){
                float dx=x-201-i%2*318,dy=y-333-i/2*242;
                if(dx>-145&&dx<145&&dy>-110&&dy<110){selection=i;return;}
            }
            if(y>985&&y<1130&&x>94&&x<626){
                int bit=1<<selection;
                if((data[2]&bit)==0){
                    if(data[1]<price[selection])return;
                    data[1]-=price[selection];data[2]|=bit;
                }
                data[3]=selection;dirty=true;panel=0;sound(4);
            }
            return;
        }
        if(state==5){state=previous;return;}
        if(state==0||state==4){
            if(y>1100){panel=x<360?1:2;selection=data[3];return;}
            begin();
        }
        if(state==1&&!charging){held=0;charging=true;sound(0);}
    }
    // Lead most of the lateral drift. The player controls distance.
    float charge(){int n=held%160;return (n>80?160-n:n)/80f;}
    void predict(){
        float length=1.05f+5.05f*charge();
        duration=26+(int)(length*3.5f);
        float dx=mix(px(pad+1,tick),px(pad+1,tick+duration),.76f)-fx,dz=pz(pad+1)-fz;
        float s=length/root(dx*dx+dz*dz);
        endX=fx+dx*s;endZ=fz+dz*s;
    }
    float error(){
        float x=endX-px(pad+1,charging?tick+duration:tick),z=endZ-pz(pad+1);
        return root(x*x+z*z);
    }
    public void up(){
        if(state!=1||!charging)return;
        if(held<4){charging=false;return;}
        predict();charging=false;fromX=fx;fromZ=fz;fromY=fy;
        air=0;state=2;sound(1);
    }
    void splash(boolean sink){
        sank=sink;state=3;charging=false;air=0;fy=0;notice=0;dirty=true;sound(3);
    }
    void land(){
        float d=error();
        if(d>radius(pad+1)*.92f){splash(false);return;}
        pad++;state=1;rest=0;air=0;
        offsetX=fx-px(pad,tick);offsetZ=fz-pz(pad);fy=height(pad);
        if(d<=.31f){
            combo++;perfect++;data[1]++;score+=25*combo;
            toast="PERFECT   "+combo+"x     +"+(25*combo);sound(4);
            reward(1,data[6]+1);reward(2,combo);
        }else{combo=0;score+=10;toast="Nice hop    +10";sound(2);}
        notice=45;
        if(pad%5==0){data[1]+=2;sound(5);}
        if(score>data[0])data[0]=score;
        if(combo>data[10])data[10]=combo;
        reward(0,data[5]+1);reward(3,pad);reward(4,score);dirty=true;
    }
    public void step(){
        if(state==5||panel!=0)return;
        tick++;
        if(notice>0)notice--;
        if(state==0){fy=height(0);return;}
        if(state==4)return;
        if(state==3){if(++air>42)state=4;return;}
        if(state==1){
            rest++;if(rest>=lifetime()){splash(true);return;}
            float settle=cap(1-rest/16f);
            fx=px(pad,tick)+offsetX*settle;fz=pz(pad)+offsetZ*settle;fy=height(pad);
            if(charging){held++;predict();}
        }else{
            float t=(float)++air/duration;
            fx=mix(fromX,endX,t);fz=mix(fromZ,endZ,t);
            fy=mix(fromY,.17f,t)+6.3f*t*(1-t);
            if(air>=duration)land();
        }
        cx=mix(cx,fx*.62f,.095f);cz=mix(cz,fz,.16f);
    }


    // Low-poly geometry shared by both GPU backends. Vertices use camera-relative X and Z.
    float[] sn=new float[25],cs=new float[25];
    boolean ready;
    int tint(int c,float f){
        int r=(int)((c>>16)*f),g=(int)(((c>>8)&255)*f),b=(int)((c&255)*f);
        return ((r>255?255:r)<<16)|((g>255?255:g)<<8)|(b>255?255:b);
    }
    void v(float x,float y,float z,int c){vertex(x-cx,y,z-cz,c);}
    void ell(float x,float y,float z,float a,float b,float d,int c){
        int step=a>.32f?2:3;
        for(int i=0;i<24;i+=step){
            float x1=a*cs[i],z1=d*sn[i],x2=a*cs[i+step],z2=d*sn[i+step];
            for(int j=0;j<12;j+=step){
                float r=sn[j],s=sn[j+step],l=y-b*cs[j],h=y-b*cs[j+step];
                int col=tint(c,.84f-.18f*cs[j+step/2]-.13f*cs[i]*r-.07f*sn[i]*r);
                if(j!=0){v(x+x1*r,l,z+z1*r,col);v(x+x2*r,l,z+z2*r,col);v(x+x2*s,h,z+z2*s,col);}
                if(j+step<12){v(x+x1*r,l,z+z1*r,col);v(x+x2*s,h,z+z2*s,col);v(x+x1*s,h,z+z1*s,col);}
            }
        }
    }
    void ring(float x,float y,float z,float r,float w,int c){
        for(int i=0;i<24;i++){
            float u=cs[i],a=sn[i],q=cs[i+1],b=sn[i+1],k=r+w;
            v(x+r*u,y,z+r*a,c);v(x+r*q,y,z+r*b,c);v(x+k*u,y,z+k*a,c);
            v(x+r*q,y,z+r*b,c);v(x+k*q,y,z+k*b,c);v(x+k*u,y,z+k*a,c);
        }
    }
    void leaf(float x,float y,float z,float r,int col,int gap){
        for(int j=0;j<24;j++){
            if(j==gap||j==gap+1){
                v(x,y,z,col);v(x+r*.38f*cs[j],y,z+r*.38f*sn[j],col);v(x+r*.38f*cs[j+1],y,z+r*.38f*sn[j+1],col);
                continue;
            }
            float a=x+r*cs[j],b=z+r*sn[j],u=x+r*cs[j+1],w=z+r*sn[j+1];
            int c=tint(col,.97f+.06f*sn[j]-.08f*cs[j]+(j%2)*.022f);
            v(x,y,z,c);v(a,y,b,c);v(u,y,w,c);
            int side=tint(col,.51f);
            v(a,y,b,side);v(u,y,w,side);v(a,y-.12f,b,side);
            v(u,y,w,side);v(u,y-.12f,w,side);v(a,y-.12f,b,side);
            if(j%3==1){
                int line=tint(col,1.14f);
                v(x,y+.007f,z,line);v(x+.88f*r*cs[j],y+.007f,z+.88f*r*sn[j],line);
                v(x+.5f*r*cs[j]-.023f*sn[j],y+.007f,z+.5f*r*sn[j]+.023f*cs[j],line);
            }
        }
    }
    void pond(){
        int rowStart=(int)cz;
        for(int j=-4;j<27;j+=2)for(int i=-13;i<13;i+=2){
            float z=rowStart+j;
            float tone=.91f+.08f*sin(i*1.23f+z*.7f+tick*.013f)+.07f*cos(z*1.63f-i*.41f);
            int c=tint(j>10?0x42999f:0x258b96,tone);
            v(i,0,z,c);v(i+2,0,z,c);v(i,0,z+2,c);
            int c2=tint(c,1.04f);
            v(i+2,0,z,c2);v(i+2,0,z+2,c2);v(i,0,z+2,c2);
        }
        for(int i=0;i<65;i++){
            float x=(i*177%100)*.113f-5.6f;
            float z=cz+((i*113+300000-cz*100)%1800)*.01f-3;
            float w=.09f+.065f*sin(tick*.067f+i*2);
            v(x-w,.012f,z,0x86dad1);v(x+w,.012f,z,0x86dad1);v(x,.012f,z+.046f,0x86dad1);
        }
        for(int j=-2;j<14;j++){
            int idx=rowStart+j;
            int side=(idx&1)==0?1:-1;
            float x=side*(3.14f+.54f*sin(idx*1.58f)),z=rowStart+j;
            if(idx%3==0){
                leaf(x,.051f,z,.59f,0x529b63,2);
                for(int k=0;k<24;k+=4)ell(x+.19f*cs[k],.16f,z+.19f*sn[k],.128f,.18f,.128f,0xff99b4);
                ell(x,.26f,z,.15f,.13f,.15f,0xffce57);
            }else{
                ell(x,.07f,z,.51f,.36f,.49f,0x32696a);
                for(int k=0;k<4;k++){
                    float h=.43f+.22f*sin(idx*5+k);
                    float u=x+.19f*k-.28f;
                    ell(u,h,z,.075f,h,.069f,k%2==0?0x92cc62:0x47985e);
                    if(k==1)ell(u,h*2,z,.084f,.21f,.08f,0xcc804a);
                }
            }
        }
    }
    void frog(){
        float x=fx,y=fy,z=fz;
        if(state==3||state==4){
            if(air<=42){
                ring(x,.027f,z,.2f+air*.039f,.04f,0xa5efeb);
                ring(x,.03f,z,.1f+air*.024f,.03f,0xd0ffff);
                for(int j=0;j<24;j+=2)ell(x+cs[j]*air*.038f,.08f+air*(29-air)*.005f,z+sn[j]*air*.038f,.052f,.09f,.052f,0xadfffe);
            }
            return;
        }
        int c=colors[data[3]],belly=0xfff5b4;
        float dir=state==0?-1:1;
        float squat=charging?.16f*charge():state==1&&rest<12?.13f*(1-rest/12f):0;
        float leap=state==2?sin(3.14159f*air/duration):0;
        float h=y+.36f-squat+.022f*sin(tick*.11f);
        ell(x,h,z,.39f,.32f-squat*.36f,.44f,c);
        ell(x,h+.16f,z+.17f*dir,.466f,.292f,.36f,c);
        ell(x,h+.076f,z+.26f*dir,.392f,.173f,.29f,belly);
        for(int k=-1;k<=1;k+=2){
            float eye=x+.253f*k,front=z+.19f*dir;
            ell(eye,h+.38f,front,.185f,.2f,.186f,c);
            ell(eye,h+.42f,front+.079f*dir,.14f,.152f,.14f,0xfff8cf);
            ell(eye,h+.469f,front+.151f*dir,.093f,.113f,.09f,0x132c36);
            ell(eye-.035f,h+.545f,front+.197f*dir,.033f,.033f,.033f,0xffffff);
            ell(x+.34f*k,h+.15f,z+.41f*dir,.066f,.04f,.04f,0xff9275);
            ell(x+.33f*k,y+.19f,z-.2f*dir,.206f,.178f,.258f,c);
            ell(x+.346f*k,y+.096f,z-(.292f+.27f*leap)*dir,.12f,.098f,.17f+.28f*leap,tint(c,.84f));
            ell(x+.32f*k,y+.14f,z+(.23f+.15f*leap)*dir,.091f,.134f,.159f,c);
            for(int j=-1;j<=1;j++){
                ell(x+k*(.36f+.075f*j),y+.051f,z-(.44f+.51f*leap)*dir,.055f,.05f,.099f,0xfbba49);
                ell(x+k*(.32f+.067f*j),y+.051f,z+(.36f+.16f*leap)*dir,.048f,.05f,.082f,0xfbdd6b);
            }
        }
        if(state==0)ell(x,h+.13f,z-.54f,.113f,.023f,.02f,0x204432);
        else for(int i=-1;i<=1;i++)ell(x+i*.15f,h+.27f,z-.18f,.054f,.025f,.071f,tint(c,.62f));
    }
    public void scene(){
        if(!ready){
            for(int i=0;i<=24;i++){sn[i]=sin(.26179939f*i);cs[i]=cos(.26179939f*i);}
            ready=true;
        }
        pond();
        for(int i=pad>0?pad-1:0;i<=pad+6;i++){
            float x=px(i,tick),z=pz(i),r=radius(i),y=height(i);
            if(i<pad)y-=.012f*rest;
            if(i==pad&&(state==3||state==4)&&sank)y=-.25f;
            if(y<0)continue;
            ring(x,.019f,z,r+.07f+.035f*sin(tick*.066f+i),.023f,0x76d4c1);
            leaf(x,y,z,r,i==pad+1?0xb4dc52:0x6ac554,2+(i*5)%19);
            if(i==pad+1)ring(x,y+.014f,z,.276f,.042f,0xffed94);
        }
        if(state==1||state==0||state==5)ell(fx,fy+.023f,fz,.51f,.018f,.49f,0x408556);
        if(charging){
            int color=error()<=.31f?0xffde57:error()<=radius(pad+1)*.92f?0xf3ffdf:0xff795d;
            for(int i=1;i<13;i++){
                float t=i/13f;
                ell(mix(fx,endX,t),mix(fy,.17f,t)+6.3f*t*(1-t),mix(fz,endZ,t),.044f,.044f,.044f,color);
            }
            ring(endX,.271f,endZ,.17f,.072f,color);
        }
        frog();
    }



    int ink=0x103e43,cream=0xfff9dc,lime=0xd6f679,yellow=0xffd867;
    void button(float x,float y,float w,String title,int color){
        rect(x-w/2,y-36,w,72,36,color);label(title,x,y,25,ink);
    }
    void pages(){
        rect(0,0,720,1280,0,ink);
        label(panel==1?"Frog pond":"Daily goals",211,106,43,cream);
        button(564,104,185,"BACK",lime);
        label(data[1]+" pearls",360,176,23,yellow);
        if(panel==1){
            for(int i=0;i<6;i++){
                int x=201+i%2*318,y=333+i/2*242;
                rect(x-145,y-110,290,220,30,selection==i?lime:0x296469);
                rect(x-139,y-104,278,208,25,0x195257);
                rect(x-72,y-57,144,78,39,colors[i]);
                for(int k=-1;k<=1;k+=2){
                    rect(x+39*k-27,y-79,54,54,27,colors[i]);
                    rect(x+39*k-15,y-67,30,30,15,ink);
                    rect(x+39*k-8,y-61,8,8,4,cream);
                }
                rect(x-16,y-15,32,6,3,ink);
                label(skins[i],x,y+49,26,cream);
                label(i==data[3]?"EQUIPPED":(data[2]&(1<<i))!=0?"OWNED":price[i]+" pearls",x,y+82,20,lime);
            }
            boolean owned=(data[2]&(1<<selection))!=0;
            button(360,1050,446,owned?(data[3]==selection?"DONE":"EQUIP"):price[selection]>data[1]?"NEED "+(price[selection]-data[1])+" MORE":"BUY FOR "+price[selection],yellow);
        }else{
            for(int i=0;i<5;i++){
                int y=300+i*155,n=data[5+i];
                rect(57,y-65,606,132,23,0x195257);
                label(goals[i],360,y-25,25,cream);
                rect(89,y+15,355,15,7,ink);
                if(n>0)rect(89,y+15,355f*n/targets[i],15,0,lime);
                label(n>=targets[i]?"DONE  +5":n+" / "+targets[i],550,y+22,22,yellow);
            }
            label("Earn 5 pearls per goal. Resets at midnight.",360,1110,24,cream);
        }
    }
    public void hud(){
        if(panel!=0){pages();return;}
        if(state==0||state==4){
            rect(91,105,538,240,48,ink);
            label(state==0?"T H E   L A S T":"P O N D   R U N",360,167,29,lime);
            label(state==0?"Lily Pad":score+" pts",360,245,81,cream);
            label(state==0?"BEST   "+data[0]:sank?"Your pad sank":"Missed the pad",360,311,24,yellow);
            if(state==4){
                rect(115,451,490,272,40,ink);
                label(pad+" pads crossed",360,513,32,cream);
                label(perfect+" perfect landings",360,587,28,lime);
                label("Best combo    "+data[10]+"x",360,656,25,yellow);
            }
            button(360,1035,480,state==0?"HOLD TO CHARGE":"HOLD TO RETRY",lime);
            button(183,1157,279,"SHOP   "+data[1],cream);
            button(537,1157,279,"DAILY",cream);
            return;
        }
        if(state==5){button(360,640,418,"TAP TO RESUME",cream);return;}
        rect(35,59,650,112,36,ink);
        label("SCORE",157,89,19,lime);label(""+score,157,131,38,cream);
        label("PADS",360,89,19,lime);label(""+pad,360,131,38,cream);
        label("COMBO",558,89,19,lime);label(combo+"x",558,131,38,yellow);
        if(state==3){button(360,387,366,"SPLASH!",yellow);return;}
        if(notice>0)button(360,258,444,toast,yellow);
        rect(51,1056,618,151,36,ink);
        if(state==1){
            float e=charging?error():99;
            int c=!charging?lime:e<=.31f?yellow:e<=radius(pad+1)*.92f?cream:0xff9773;
            label(!charging?"Hold to charge":e<=.31f?"Perfect range! Release":e<=radius(pad+1)*.92f?"Release to jump":"Aim for the next pad",360,1094,26,c);
            rect(96,1134,528,21,10,0x2d6264);
            if(charging)rect(96,1134,528*charge(),21,0,c);
            if(pad==0)label("Release when the ring turns white or gold",360,1179,19,cream);
            else{
                label("SINKS",137,1178,16,cream);
                rect(197,1173,421,10,5,0x2d6264);
                rect(197,1173,421f*(lifetime()-rest)/lifetime(),10,0,lifetime()-rest<65?0xff885e:yellow);
            }
        }else label("In flight",360,1130,29,cream);
    }
}
