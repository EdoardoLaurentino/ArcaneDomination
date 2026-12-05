package com.arcanedomination.matter.client.render;

import com.arcanedomination.matter.common.blockentities.ArcanePortalBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

/** A camera-facing procedural tear. All animation is local to the renderer. */
public final class ArcanePortalRenderer implements BlockEntityRenderer<ArcanePortalBlockEntity,ArcanePortalRenderer.State> {
    private static final Identifier WHITE=Identifier.fromNamespaceAndPath("arcane_matter","textures/effect/portal_white.png");
    private static final int LIGHT=0x00f000f0;
    private static final float[] CENTER={0,-.045f,.055f,-.085f,.07f,-.025f,.045f,-.045f,0};
    private static final float[] WIDTH={0,.065f,.13f,.095f,.18f,.11f,.085f,.035f,0};
    public static final class State extends BlockEntityRenderState { float time; double yaw; }
    public ArcanePortalRenderer(BlockEntityRendererProvider.Context context) {}
    @Override public State createRenderState(){return new State();}
    @Override public void extractRenderState(ArcanePortalBlockEntity be,State state,float partial,Vec3 camera,ModelFeatureRenderer.CrumblingOverlay overlay){
        BlockEntityRenderer.super.extractRenderState(be,state,partial,camera,overlay);
        state.time=(be.getLevel()==null?0:(be.getLevel().getGameTime()%24000))+partial;
        Vec3 center=Vec3.atCenterOf(be.getBlockPos());
        state.yaw=Math.atan2(camera.x-center.x,camera.z-center.z);
    }
    @Override public void submit(State state,PoseStack pose,SubmitNodeCollector collector,CameraRenderState camera){
        final float t=state.time;
        pose.pushPose();
        pose.translate(.5,1.0,.5);
        pose.mulPose(new Matrix4f().rotationY((float)state.yaw));
        pose.translate(0,.025*Math.sin(t*.07),0);
        pose.scale(1.65f,2.2f,1f);
        collector.submitCustomGeometry(pose,RenderTypes.entityTranslucentEmissive(WHITE),(matrix,buffer)->draw(matrix,buffer,t));
        pose.popPose();
    }
    private static void draw(PoseStack.Pose pose,VertexConsumer out,float time){
        int n=CENTER.length;
        float[] x=new float[n],y=new float[n],w=new float[n];
        for(int i=0;i<n;i++){
            y[i]=-.43f+.86f*i/(n-1);
            x[i]=CENTER[i]+(float)Math.sin(time*.09+i*1.7)*.018f;
            w[i]=WIDTH[i]*(1+.12f*(float)Math.sin(time*.12+i*.8));
        }
        // Layered rim, silver edge and opaque void. No crossed sprites.
        for(int i=0;i<n-1;i++){
            float a=w[i],b=w[i+1];
            float ga=a==0?0:.044f,gb=b==0?0:.044f;
            quad(pose,out,x[i]-a-ga,x[i]+a+ga,y[i],x[i+1]-b-gb,x[i+1]+b+gb,y[i+1],-.006f,0x405e789c);
            quad(pose,out,x[i]-a-.012f,x[i]+a+.012f,y[i],x[i+1]-b-.012f,x[i+1]+b+.012f,y[i+1],0,0xffdce9ef);
            quad(pose,out,x[i]-a,x[i]+a,y[i],x[i+1]-b,x[i+1]+b,y[i+1],.004f,0xff080a11);
        }
        // Tiny motes orbit inward over a repeated cycle.
        for(int i=0;i<9;i++){
            float phase=(time*.025f+i/9f)%1f;
            double angle=i*2.39996+time*.018;
            float radius=.36f*(1-phase);
            float px=(float)Math.cos(angle)*radius,py=(float)Math.sin(angle)*radius*1.2f;
            float size=.009f+.012f*(1-phase);
            int alpha=(int)(180*Math.sin(phase*Math.PI));
            quad(pose,out,px-size,px+size,py-size,px-size,px+size,py+size,.012f,(alpha<<24)|0xdce9ef);
        }
    }
    private static void quad(PoseStack.Pose p,VertexConsumer v,float l0,float r0,float y0,float l1,float r1,float y1,float z,int color){
        vertex(p,v,l0,y0,z,0,1,color);vertex(p,v,r0,y0,z,1,1,color);
        vertex(p,v,r1,y1,z,1,0,color);vertex(p,v,l1,y1,z,0,0,color);
    }
    private static void vertex(PoseStack.Pose p,VertexConsumer v,float x,float y,float z,float u,float vv,int color){
        v.addVertex(p,x,y,z).setColor(color).setUv(u,vv).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LIGHT).setNormal(p,0,0,1);
    }
}
