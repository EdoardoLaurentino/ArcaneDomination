package com.arcanedomination.core.client;

import com.arcanedomination.core.common.blockentities.InfiniteFluidTankBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.world.phys.Vec3;

public final class InfiniteTankRenderer implements BlockEntityRenderer<InfiniteFluidTankBlockEntity,InfiniteTankRenderer.State> {
    public static final class State extends BlockEntityRenderState { TextureAtlasSprite sprite; int tint; }
    public InfiniteTankRenderer(BlockEntityRendererProvider.Context context) {}
    @Override public State createRenderState(){return new State();}
    @Override public void extractRenderState(InfiniteFluidTankBlockEntity be,State state,float partial,Vec3 camera,ModelFeatureRenderer.CrumblingOverlay overlay){
        BlockEntityRenderer.super.extractRenderState(be,state,partial,camera,overlay);
        state.sprite=null;
        var fluid=be.storage().getResource(0);
        if(fluid.isEmpty()) return;
        var model=Minecraft.getInstance().getModelManager().getFluidStateModelSet().get(fluid.getFluid().defaultFluidState());
        state.sprite=model.stillMaterial().sprite();
        state.tint=model.fluidTintSource()==null?0xffffffff:model.fluidTintSource().colorAsStack(fluid.toStack(1000))|0xff000000;
    }
    @Override public void submit(State state,PoseStack pose,SubmitNodeCollector collector,CameraRenderState camera){
        var sprite=state.sprite;
        if(sprite==null) return;
        int color=state.tint;
        collector.submitCustomGeometry(pose,RenderTypes.entityTranslucentEmissive(sprite.atlasLocation()),(p,v)->{
            float a=.13f,b=.87f,lo=.13f,hi=.87f;
            face(p,v,sprite,color,0,0,-1,new float[]{b,lo,a,a,lo,a,a,hi,a,b,hi,a});
            face(p,v,sprite,color,0,0,1,new float[]{a,lo,b,b,lo,b,b,hi,b,a,hi,b});
            face(p,v,sprite,color,-1,0,0,new float[]{a,lo,a,a,lo,b,a,hi,b,a,hi,a});
            face(p,v,sprite,color,1,0,0,new float[]{b,lo,b,b,lo,a,b,hi,a,b,hi,b});
            face(p,v,sprite,color,0,1,0,new float[]{a,hi,b,b,hi,b,b,hi,a,a,hi,a});
            face(p,v,sprite,color,0,-1,0,new float[]{a,lo,a,b,lo,a,b,lo,b,a,lo,b});
        });
    }
    private static void face(PoseStack.Pose p,VertexConsumer v,TextureAtlasSprite s,int color,float nx,float ny,float nz,float[] xyz){
        for(int i=0;i<4;i++) v.addVertex(p,xyz[i*3],xyz[i*3+1],xyz[i*3+2]).setColor(color)
            .setUv(i==0||i==3?s.getU0():s.getU1(),i<2?s.getV1():s.getV0())
            .setOverlay(OverlayTexture.NO_OVERLAY).setLight(0x00f000f0).setNormal(p,nx,ny,nz);
    }
}
