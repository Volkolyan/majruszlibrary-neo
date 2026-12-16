package com.majruszlibrary;

import com.majruszlibrary.modhelper.DataNeoForge;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod( MajruszLibrary.MOD_ID )
public class Initializer {
    public Initializer( IEventBus modEventBus ) {
        DataNeoForge.EVENT_BUSES.put( MajruszLibrary.MOD_ID, modEventBus );
        MajruszLibrary.HELPER.register();
    }
}

