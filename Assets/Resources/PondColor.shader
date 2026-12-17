Shader "Pond/Facets" {
    SubShader {
        Pass {
            Cull Off
            ZWrite On
            CGPROGRAM
            #pragma vertex vert
            #pragma fragment frag
            #include "UnityCG.cginc"
            struct V { float4 pos : POSITION; fixed4 color : COLOR; };
            struct F { float4 pos : SV_POSITION; fixed4 color : COLOR; };
            F vert(V v){ F o; o.pos=UnityObjectToClipPos(v.pos); o.color=v.color; return o; }
            fixed4 frag(F f) : SV_Target {return f.color;}
            ENDCG
        }
    }
}
