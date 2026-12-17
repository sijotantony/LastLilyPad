using UnityEngine;
using System.Collections.Generic;

[RequireComponent(typeof(Camera))]
public sealed class TheLastLilyPad : MonoBehaviour {
    sealed class Stage : Pond {
        public List<Vector3> vertices=new List<Vector3>(48000);
        public List<Color32> colors3D=new List<Color32>(48000);
        public List<int> indices=new List<int>(48000);
        public GUIStyle style;
        public Texture2D circle;
        public AudioSource fxSource;
        public AudioClip[] clips=new AudioClip[6];
        Color32 ink(int c){return new Color32((byte)(c>>16),(byte)(c>>8),(byte)c,255);}
        public override void vertex(float x,float y,float z,int c){
            indices.Add(vertices.Count);vertices.Add(new Vector3(x,y,z));colors3D.Add(ink(c));
        }
        public override void sound(int id){fxSource.PlayOneShot(clips[id],.63f);}
        public override void rect(float x,float y,float w,float h,float r,int c){
            GUI.color=ink(c);
            if(r<=0){GUI.DrawTexture(new Rect(x,y,w,h),Texture2D.whiteTexture);return;}
            GUI.DrawTexture(new Rect(x+r,y,w-2*r,h),Texture2D.whiteTexture);
            GUI.DrawTexture(new Rect(x,y+r,w,h-2*r),Texture2D.whiteTexture);
            for(int j=0;j<4;j++)GUI.DrawTexture(new Rect(x+(j%2)*(w-2*r),y+(j/2)*(h-2*r),2*r,2*r),circle);
        }
        public override void label(string s,float x,float y,int size,int c){
            style.fontSize=size;GUI.color=ink(c);GUI.Label(new Rect(x-500,y-size,1000,size*2),s,style);
        }
    }
    Stage stage=new Stage();
    Mesh mesh;
    Material mat;
    Camera cam;
    AudioSource song;
    float elapsed;
    void Awake(){
        Application.targetFrameRate=60;
        cam=GetComponent<Camera>();cam.orthographic=false;
        transform.position=new Vector3(0,7.4f,-4.2f);transform.rotation=Quaternion.Euler(45,0,0);
        cam.fieldOfView=2*Mathf.Atan(640f/1024f)*Mathf.Rad2Deg;
        cam.nearClipPlane=.2f;cam.farClipPlane=40;
        cam.clearFlags=CameraClearFlags.SolidColor;cam.backgroundColor=new Color32(10,49,56,255);
        mesh=new Mesh(){name="Pond geometry",indexFormat=UnityEngine.Rendering.IndexFormat.UInt32};mesh.MarkDynamic();
        mat=new Material(Resources.Load<Shader>("PondColor"));
        var obj=new GameObject("Pond and frog",typeof(MeshFilter),typeof(MeshRenderer));
        obj.GetComponent<MeshFilter>().sharedMesh=mesh;
        obj.GetComponent<MeshRenderer>().sharedMaterial=mat;
        for(int j=0;j<stage.data.Length;j++)stage.data[j]=PlayerPrefs.GetInt("Pond"+j);
        stage.circle=new Texture2D(128,128,TextureFormat.RGBA32,false);
        for(int y=0;y<128;y++)for(int x=0;x<128;x++){
            float dx=x-63.5f,dy=y-63.5f;
            stage.circle.SetPixel(x,y,new Color(1,1,1,Mathf.Clamp01(64-Mathf.Sqrt(dx*dx+dy*dy))));
        }
        stage.circle.Apply(false,true);
        stage.fxSource=gameObject.AddComponent<AudioSource>();
        string[] names={"charge","jump","land","splash","perfect","pearl"};
        for(int i=0;i<6;i++)stage.clips[i]=Resources.Load<AudioClip>("PondAudio/"+names[i]);
        song=gameObject.AddComponent<AudioSource>();song.clip=Resources.Load<AudioClip>("PondAudio/pondsong");
        song.volume=.36f;song.loop=true;song.Play();Date();
    }
    void Date(){var d=System.DateTime.Now;stage.calendar(d.Year*10000+d.Month*100+d.Day);}
    void Store(){
        if(!stage.dirty)return;
        for(int j=0;j<stage.data.Length;j++)PlayerPrefs.SetInt("Pond"+j,stage.data[j]);
        PlayerPrefs.Save();stage.dirty=false;
    }
    void OnApplicationPause(bool paused){if(paused){stage.pause();Store();}}
    void OnApplicationFocus(bool focus){
        if(!focus){stage.pause();Store();if(song)song.Pause();}
        else if(song)song.UnPause();
    }
    void OnDestroy(){Destroy(stage.circle);Destroy(mesh);Destroy(mat);}
    float Scale(){return Mathf.Min(Screen.width/720f,Screen.height/1280f);}
    void Update(){
        float s=Scale();
        cam.rect=new Rect(.5f-360*s/Screen.width,.5f-640*s/Screen.height,720*s/Screen.width,1280*s/Screen.height);
        if(Time.frameCount%60==0)Date();
        bool touch=Input.touchCount>0;
        if(Input.GetKeyDown(KeyCode.Space)||(touch?Input.GetTouch(0).phase==TouchPhase.Began:Input.GetMouseButtonDown(0))){
            Vector2 p=touch?Input.GetTouch(0).position:(Vector2)Input.mousePosition;
            if(Input.GetKeyDown(KeyCode.Space))p=new Vector2(Screen.width*.5f,Screen.height*.5f);
            stage.down(360+(p.x-Screen.width*.5f)/s,640-(p.y-Screen.height*.5f)/s);
        }
        if(Input.GetKeyUp(KeyCode.Space)||(touch?Input.GetTouch(0).phase==TouchPhase.Ended:Input.GetMouseButtonUp(0)))stage.up();
        if(touch&&Input.GetTouch(0).phase==TouchPhase.Canceled)stage.pause();
        elapsed+=Mathf.Min(Time.deltaTime,.1f)*60;
        while(elapsed>=1){stage.step();elapsed--;}
        Store();
        stage.vertices.Clear();stage.indices.Clear();stage.colors3D.Clear();stage.scene();
        mesh.Clear();mesh.SetVertices(stage.vertices);mesh.SetColors(stage.colors3D);mesh.SetTriangles(stage.indices,0);
    }
    void OnGUI(){
        if(Event.current.type!=EventType.Repaint)return;
        if(stage.style==null){
            stage.style=new GUIStyle(GUI.skin.label){alignment=TextAnchor.MiddleCenter,fontStyle=FontStyle.Bold};
            stage.style.normal.textColor=Color.white;
        }
        var old=GUI.matrix;var tint=GUI.color;float s=Scale();
        float x=(Screen.width-720*s)/2,y=(Screen.height-1280*s)/2;
        stage.rect(0,0,x,Screen.height,0,0x0a3138);stage.rect(Screen.width-x,0,x,Screen.height,0,0x0a3138);
        stage.rect(0,0,Screen.width,y,0,0x0a3138);stage.rect(0,Screen.height-y,Screen.width,y,0,0x0a3138);
        GUI.matrix=Matrix4x4.TRS(new Vector3(x,y,0),Quaternion.identity,new Vector3(s,s,1));
        stage.hud();GUI.color=tint;GUI.matrix=old;
    }
}
