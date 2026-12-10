package com.arcanedomination.rifts.common.construction;

import com.mojang.logging.LogUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.*;
import net.minecraft.resources.Identifier;
import net.minecraft.util.datafix.DataFixers;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.fml.loading.FMLPaths;
import java.nio.file.*;
import java.security.MessageDigest;
import java.util.*;

public final class FacilityBlueprint {
    public record Entry(BlockPos relative,BlockState state){}
    public record Plan(int width,int height,int depth,String fingerprint,List<Entry> entries){}
    private static volatile Plan plan;
    private static volatile String error="Blueprint not loaded";
    private FacilityBlueprint(){}
    public static Plan plan(){return plan;}
    public static String error(){return error;}
    public static void load(net.neoforged.neoforge.event.server.ServerStartedEvent event){
        plan=null;
        Path path=FMLPaths.CONFIGDIR.get().resolve("arcane-rifts").resolve("greenhouse.nbt");
        try{
            final int maxBytes=8*1024*1024;
            byte[] bytes;
            if(Files.exists(path)){
                if(!Files.isRegularFile(path))throw new java.io.IOException("Invalid greenhouse override: "+path);
                if(Files.size(path)>maxBytes)throw new java.io.IOException("Compressed blueprint too large");
                try(var stream=Files.newInputStream(path)){bytes=stream.readNBytes(maxBytes+1);}
                LogUtils.getLogger().info("Using custom Noetic greenhouse from {}",path);
            }else{
                try(var stream=FacilityBlueprint.class.getResourceAsStream("/data/arcane_rifts/structure/greenhouse.nbt")){
                    if(stream==null)throw new java.io.IOException("Built-in greenhouse missing from Arcane Rifts JAR");
                    bytes=stream.readNBytes(maxBytes+1);
                }
                LogUtils.getLogger().info("Using bundled Noetic greenhouse");
            }
            if(bytes.length>maxBytes)throw new java.io.IOException("Compressed blueprint too large");
            String fingerprint=HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
            CompoundTag tag=NbtIo.readCompressed(new java.io.ByteArrayInputStream(bytes),NbtAccounter.create(128L*1024*1024));
            tag=DataFixTypes.STRUCTURE.updateToCurrentVersion(DataFixers.getDataFixer(),tag,tag.getIntOr("DataVersion",3955));
            var size=tag.getListOrEmpty("size");
            int w=size.getIntOr(0,0),h=size.getIntOr(1,0),d=size.getIntOr(2,0);
            if(w<1||w>256||h<1||h>128||d<1||d>256)throw new IllegalArgumentException("Invalid blueprint dimensions");
            var palette=tag.getListOrEmpty("palette");var blocks=tag.getListOrEmpty("blocks");
            if(palette.size()>4096||blocks.size()>250000)throw new IllegalArgumentException("Blueprint exceeds supported limits");
            var states=new ArrayList<BlockState>(palette.size());
            for(int i=0;i<palette.size();i++){
                var state=palette.getCompoundOrEmpty(i);
                // The structure data fixer migrates Name/Properties to id/properties in 26.3.
                String name=state.getStringOr("id",state.getStringOr("Name",""));
                if(name.isBlank())throw new IllegalArgumentException("Missing block id in palette entry "+i+": "+state);
                var id=Identifier.tryParse(name);
                if(id==null||!id.getNamespace().equals("minecraft")||!BuiltInRegistries.BLOCK.containsKey(id))
                    throw new IllegalArgumentException("Unknown or non-vanilla block at palette index "+i+": "+name);
                var normalized=new CompoundTag();
                normalized.putString("id",id.toString());
                normalized.put("properties",state.getCompoundOrEmpty("properties").isEmpty()?state.getCompoundOrEmpty("Properties"):state.getCompoundOrEmpty("properties"));
                var decoded=NbtUtils.readBlockState(BuiltInRegistries.BLOCK,normalized);
                if(!BuiltInRegistries.BLOCK.getKey(decoded.getBlock()).equals(id))
                    throw new IllegalArgumentException("Unable to decode palette entry "+i+": "+name);
                states.add(decoded);
            }
            var entries=new ArrayList<Entry>(blocks.size());var seen=new HashSet<BlockPos>();
            for(int i=0;i<blocks.size();i++){
                var block=blocks.getCompoundOrEmpty(i);var pos=block.getListOrEmpty("pos");
                int x=pos.getIntOr(0,-1),y=pos.getIntOr(1,-1),z=pos.getIntOr(2,-1),idx=block.getIntOr("state",-1);
                if(x<0||x>=w||y<0||y>=h||z<0||z>=d||idx<0||idx>=states.size())throw new IllegalArgumentException("Invalid block entry");
                var state=states.get(idx);
                if(state.isAir()||state.is(Blocks.BEDROCK)||state.is(Blocks.HOPPER))continue;
                var relative=new BlockPos(x,y,z);
                if(!seen.add(relative))throw new IllegalArgumentException("Duplicate block position");
                // Never restore entity data or block-entity inventories from the imported world.
                entries.add(new Entry(relative,state));
            }
            entries.sort(Comparator.comparingInt((Entry e)->e.relative().getY()).thenComparingInt(e->e.relative().getZ()>>4).thenComparingInt(e->e.relative().getX()>>4).thenComparingInt(e->e.relative().getZ()).thenComparingInt(e->e.relative().getX()));
            if(entries.isEmpty())throw new IllegalArgumentException("Empty blueprint");
            plan=new Plan(w,h,d,fingerprint,List.copyOf(entries));error="";
            LogUtils.getLogger().info("Loaded Noetic greenhouse: {} blocks, {} x {} x {}",entries.size(),w,h,d);
        }catch(Exception e){error=e.getMessage()==null?"Invalid greenhouse blueprint":e.getMessage();LogUtils.getLogger().warn("Noetic greenhouse unavailable: {}",error);}
    }
}
