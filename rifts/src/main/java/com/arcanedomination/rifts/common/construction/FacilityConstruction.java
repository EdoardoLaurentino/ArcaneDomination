package com.arcanedomination.rifts.common.construction;

import com.arcanedomination.rifts.common.blockentities.*;
import com.arcanedomination.rifts.common.registries.minecraft.ModBlocks;
import com.arcanedomination.rifts.config.RiftsConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import java.util.*;

public final class FacilityConstruction {
    private static final int CHECK=1,BUILD=2,PORTS=3,DONE=4;
    private static final int FLAGS=Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE|Block.UPDATE_SUPPRESS_DROPS;
    private static final class Budget {long tick=Long.MIN_VALUE;int left;}
    private static final Map<ServerLevel,Budget> BUDGETS=new WeakHashMap<>();
    private int phase,cursor;
    private BlockPos origin;
    private String fingerprint="";
    private String status="";
    public boolean active(){return phase>=CHECK&&phase< DONE;}
    public boolean generated(){return phase==DONE;}
    public String status(){return status;}
    public int percent(){
        var p=FacilityBlueprint.plan();
        if(phase==DONE)return 100;if(p==null||phase==0)return 0;
        return phase==CHECK?0:phase==PORTS?99:(int)Math.min(99,100L*cursor/p.entries().size());
    }
    public static BlockPos originFor(BlockPos anchor,FacilityBlueprint.Plan plan){return anchor.offset(-plan.width()/2,-5,3);}
    public boolean begin(BlockPos anchor){
        var p=FacilityBlueprint.plan();if(p==null||phase!=0)return false;
        // Anchor is the service controller, outside the negative-Z facade; original ground plane is y=4.
        origin=originFor(anchor,p);
        fingerprint=p.fingerprint();cursor=0;phase=CHECK;status="Checking site";return true;
    }
    private static List<Block> ports(){return List.of(ModBlocks.PORT_ENERGY.get(),ModBlocks.PORT_NOETIC_INPUT.get(),
        ModBlocks.PORT_AGRICULTURE.get(),ModBlocks.PORT_WOODWORKING.get(),ModBlocks.PORT_ALCHEMY.get(),
        ModBlocks.PORT_ITEM_INPUT.get(),ModBlocks.PORT_ITEM_OUTPUT.get(),ModBlocks.PORT_FLUID_INPUT.get(),ModBlocks.PORT_FLUID_OUTPUT.get());}
    private static BlockPos portPos(BlockPos anchor,int i){return anchor.offset(i+1,0,0);}
    private static boolean allowed(ServerLevel level,BlockPos pos,BlockState desired,boolean foundation){
        if(level.isOutsideBuildHeight(pos)||!level.getWorldBorder().isWithinBounds(pos))return false;
        var old=level.getBlockState(pos);
        if(level.getBlockEntity(pos)!=null)return false;
        if(old.equals(desired)||old.isAir())return true;
        return foundation&&(old.is(Blocks.DIRT)||old.is(Blocks.GRASS_BLOCK)||old.is(Blocks.STONE)||old.is(Blocks.SAND)||old.is(Blocks.GRAVEL)||old.is(Blocks.CLAY)||old.is(Blocks.COARSE_DIRT));
    }
    public void tick(ServerLevel level,NoeticFacilityBlockEntity controller){
        if(!active())return;
        var plan=FacilityBlueprint.plan();
        if(plan==null||!fingerprint.equals(plan.fingerprint())){status="Blueprint missing or changed; restore original file";return;}
        var budget=BUDGETS.computeIfAbsent(level,l->new Budget());
        if(budget.tick!=level.getGameTime()){budget.tick=level.getGameTime();budget.left=RiftsConfig.CONSTRUCTION_BUDGET.get();}
        if(budget.left<=0)return;
        var entries=plan.entries();
        if(phase==CHECK||phase==BUILD){
            while(cursor<entries.size()&&budget.left>0){
                var entry=entries.get(cursor);BlockPos pos=origin.offset(entry.relative());
                // Superflat worlds can have fewer underground layers than the imported foundation.
                // Clip only buried foundation entries; never clip the building above its ground plane.
                boolean foundation=entry.relative().getY()<=4;
                if(level.isOutsideBuildHeight(pos)){
                    if(foundation&&pos.getY()<controller.getBlockPos().getY()){cursor++;budget.left--;controller.setChanged();continue;}
                    status="Outside world height at "+pos.toShortString();return;
                }
                if(!level.hasChunkAt(pos)){status="Waiting for loaded chunk at "+pos.toShortString();return;}
                if(foundation&&level.getBlockState(pos).is(Blocks.BEDROCK)){cursor++;budget.left--;controller.setChanged();continue;}
                status=phase==CHECK?"Checking site "+(100L*cursor/entries.size())+"%":"Building";
                if(phase==BUILD&&level.getBlockState(pos).equals(entry.state())){cursor++;budget.left--;controller.setChanged();continue;}
                if(!allowed(level,pos,entry.state(),foundation)){status="Obstructed at "+pos.toShortString();return;}
                if(phase==BUILD&&!level.setBlock(pos,entry.state(),FLAGS)){status="Unable to place at "+pos.toShortString();return;}
                cursor++;budget.left--;controller.setChanged();
            }
            if(cursor==entries.size()){
                if(phase==CHECK){
                    for(int i=0;i<ports().size();i++){
                        BlockPos pos=portPos(controller.getBlockPos(),i);
                        if(!level.hasChunkAt(pos)){status="Waiting for service area chunks";return;}
                        if(!allowed(level,pos,ports().get(i).defaultBlockState(),false)){status="Service area obstructed at "+pos.toShortString();return;}
                    }
                    phase=BUILD;status="Building";cursor=0;
                }else{phase=PORTS;cursor=0;status="Installing external ports";}
                controller.setChanged();
            }
        }
        if(phase==PORTS){
            var blocks=ports();
            while(cursor<blocks.size()&&budget.left>0){
                BlockPos pos=portPos(controller.getBlockPos(),cursor);
                if(!level.hasChunkAt(pos)){status="Waiting for service area chunks";return;}
                var desired=blocks.get(cursor).defaultBlockState();
                if(level.getBlockEntity(pos) instanceof FacilityPortBlockEntity existing&&level.getBlockState(pos).equals(desired)&&existing.connectedTo(controller)){
                    cursor++;budget.left--;controller.setChanged();continue;
                }
                if(!allowed(level,pos,desired,false)){status="Service area obstructed at "+pos.toShortString();return;}
                if(!level.setBlock(pos,desired,Block.UPDATE_ALL)||!(level.getBlockEntity(pos) instanceof FacilityPortBlockEntity port)){status="Unable to place port";return;}
                port.linkGenerated(controller);cursor++;budget.left--;controller.setChanged();
            }
            if(cursor==blocks.size()){phase=DONE;status="Facility ready";controller.setChanged();}
        }
    }
    public void save(ValueOutput out){
        out.putInt("construction_phase",phase);out.putInt("construction_cursor",cursor);out.putString("construction_fingerprint",fingerprint);
        if(origin!=null)out.store("construction_origin",BlockPos.CODEC,origin);
    }
    public void load(ValueInput in){
        phase=Math.max(0,Math.min(DONE,in.getIntOr("construction_phase",0)));cursor=Math.max(0,in.getIntOr("construction_cursor",0));
        fingerprint=in.getStringOr("construction_fingerprint","");origin=in.read("construction_origin",BlockPos.CODEC).orElse(null);
        if(origin==null)phase=0;
        status=phase==DONE?"Facility ready":active()?"Resuming construction":"";
    }
}
