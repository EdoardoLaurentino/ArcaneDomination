package com.arcanedomination.rifts.common.construction;

import com.arcanedomination.rifts.common.registries.minecraft.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import java.util.WeakHashMap;

/** Player-local placement session. Preview never places blocks or loads chunks. */
public final class FacilityPlacementPreview {
    private record Selection(ServerLevel level,BlockPos anchor,String fingerprint){}
    private static final WeakHashMap<ServerPlayer,Selection> selections=new WeakHashMap<>();
    private FacilityPlacementPreview(){}
    private static boolean holding(ServerPlayer player){
        return player.getMainHandItem().is(ModItems.FACILITY_BLUEPRINT.get())||player.getOffhandItem().is(ModItems.FACILITY_BLUEPRINT.get());
    }
    public static BlockPos anchor(ServerPlayer player){
        var s=selections.get(player);var plan=FacilityBlueprint.plan();
        if(s==null)return null;
        if(s.level()!=player.level()||plan==null||!s.fingerprint().equals(plan.fingerprint())){clear(player);return null;}
        return s.anchor();
    }
    public static void clear(ServerPlayer player){selections.remove(player);}
    public static void move(ServerPlayer player,BlockPos target){
        var plan=FacilityBlueprint.plan();if(plan==null)return;
        var old=anchor(player);
        var next=old==null?target:new BlockPos(target.getX(),old.getY(),target.getZ());
        if(!valid(player,next,plan)){player.sendOverlayMessage(Component.literal("Preview outside world bounds"));return;}
        selections.put(player,new Selection((ServerLevel)player.level(),next.immutable(),plan.fingerprint()));
        show(player,next,plan);
        message(player,next);
    }
    public static void vertical(ServerPlayer player,int delta){
        var old=anchor(player);var plan=FacilityBlueprint.plan();
        if(old==null||plan==null)return;
        var next=old.offset(0,delta,0);
        if(!valid(player,next,plan)){player.sendOverlayMessage(Component.literal("Preview outside world bounds"));return;}
        selections.put(player,new Selection((ServerLevel)player.level(),next,plan.fingerprint()));
        show(player,next,plan);message(player,next);
    }
    private static boolean valid(ServerPlayer player,BlockPos pos,FacilityBlueprint.Plan plan){
        ServerLevel level=(ServerLevel)player.level();
        BlockPos first=FacilityConstruction.originFor(pos,plan);
        BlockPos top=first.offset(plan.width()-1,plan.height()-1,plan.depth()-1);
        return !level.isOutsideBuildHeight(pos)&&!level.isOutsideBuildHeight(top)&&
            level.getWorldBorder().isWithinBounds(pos)&&level.getWorldBorder().isWithinBounds(first)&&level.getWorldBorder().isWithinBounds(top)&&
            level.getWorldBorder().isWithinBounds(pos.offset(9,0,0));
    }
    private static void message(ServerPlayer player,BlockPos pos){
        player.sendOverlayMessage(Component.literal("Preview "+pos.toShortString()+" | RMB block: move | Sneak RMB: height | RMB air: build"));
    }
    public static void tick(PlayerTickEvent.Post event){
        if(!(event.getEntity() instanceof ServerPlayer player))return;
        if(!holding(player)){clear(player);return;}
        if(player.tickCount%10!=0)return;
        var pos=anchor(player);var plan=FacilityBlueprint.plan();
        if(pos!=null&&plan!=null)show(player,pos,plan);
    }
    private static void dot(ServerPlayer player,double x,double y,double z,boolean corner){
        if(player.distanceToSqr(x,y,z)>128D*128D)return;
        ((ServerLevel)player.level()).sendParticles(player,corner?ParticleTypes.END_ROD:ParticleTypes.HAPPY_VILLAGER,true,true,x,y,z,1,0,0,0,0);
    }
    private static void edge(ServerPlayer p,double x,double y,double z,double X,double Y,double Z){
        double distance=Math.max(Math.abs(X-x),Math.max(Math.abs(Y-y),Math.abs(Z-z)));
        int steps=Math.max(1,(int)Math.ceil(distance/5));
        for(int i=1;i<steps;i++){double f=(double)i/steps;dot(p,x+(X-x)*f,y+(Y-y)*f,z+(Z-z)*f,false);}
    }
    private static void show(ServerPlayer player,BlockPos anchor,FacilityBlueprint.Plan plan){
        BlockPos o=FacilityConstruction.originFor(anchor,plan);
        double x=o.getX(),z=o.getZ(),X=x+plan.width(),Z=z+plan.depth();
        double y=anchor.getY()+.1,Y=o.getY()+plan.height();
        for(double cx:new double[]{x,X})for(double cz:new double[]{z,Z}){
            dot(player,cx,y,cz,true);dot(player,cx,Y,cz,true);
            edge(player,cx,y,cz,cx,Y,cz);
        }
        edge(player,x,y,z,X,y,z);edge(player,x,y,Z,X,y,Z);
        edge(player,x,y,z,x,y,Z);edge(player,X,y,z,X,y,Z);
        edge(player,x,Y,z,X,Y,z);edge(player,x,Y,Z,X,Y,Z);
        edge(player,x,Y,z,x,Y,Z);edge(player,X,Y,z,X,Y,Z);
        dot(player,anchor.getX()+.5,anchor.getY()+.5,anchor.getZ()+.5,true);
        edge(player,anchor.getX()+.5,anchor.getY()+.5,anchor.getZ()+.5,anchor.getX()+9.5,anchor.getY()+.5,anchor.getZ()+.5);
    }
}
