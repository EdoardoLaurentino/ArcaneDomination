package com.arcanedomination.matter.common.codex;
import com.arcanedomination.matter.config.MatterConfig;
import com.arcanedomination.matter.common.ritual.Sacrifice;
import java.util.*;
public final class MatterCodex {
    private MatterCodex() {}
    public static Map<String,String> values() {
        Map<String,String> v=new HashMap<>();
        if(!MatterConfig.SPEC.isLoaded()) return v;
        for(var type:Sacrifice.values()) {
            String key=type.name().toLowerCase(Locale.ROOT);
            v.put(key+"Item",type.itemId()); v.put(key+"Count",String.valueOf(type.count()));
        }
        v.put("radius",String.valueOf(MatterConfig.RITUAL_RADIUS.get()));
        v.put("ritualSeconds",String.valueOf(MatterConfig.RITUAL_TICKS.get()/20.0));
        v.put("stability",String.valueOf(MatterConfig.STABILITY.get()));
        v.put("manualOutput",String.valueOf(MatterConfig.MANUAL_OUTPUT.get()));
        v.put("locatorRadius",String.valueOf(MatterConfig.LOCATOR_RADIUS.get()));
        v.put("extractSeconds",String.valueOf(MatterConfig.EXTRACTOR_TICKS.get()/20.0));
        v.put("extractEnergy",String.valueOf(MatterConfig.EXTRACTOR_FE.get()));
        v.put("extractOutput",String.valueOf(MatterConfig.EXTRACTOR_OUTPUT.get()));
        v.put("duplicateSeconds",String.valueOf(MatterConfig.DUPLICATOR_TICKS.get()/20.0));
        v.put("duplicateEnergy",String.valueOf(MatterConfig.DUPLICATOR_FE.get()));
        v.put("duplicateOutput",String.valueOf(MatterConfig.DUPLICATOR_OUTPUT.get()));
        v.put("common",String.valueOf(MatterConfig.COMMON_COST.get()));
        v.put("medium",String.valueOf(MatterConfig.MEDIUM_COST.get()));
        v.put("rare",String.valueOf(MatterConfig.RARE_COST.get()));
        v.put("manualEnabled",String.valueOf(MatterConfig.MANUAL_ENABLED.get()));
        v.put("confinementEnabled",String.valueOf(MatterConfig.CONFINEMENT_ENABLED.get()));
        v.put("extractEnabled",String.valueOf(MatterConfig.EXTRACTOR_ENABLED.get()));
        v.put("duplicateEnabled",String.valueOf(MatterConfig.DUPLICATOR_ENABLED.get()));
        return v;
    }
}
