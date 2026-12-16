package com.majruszlibrary.modhelper;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class DataNeoForge implements IDataPlatform {
    public static final Map< String, IEventBus > EVENT_BUSES = new ConcurrentHashMap<>();
    public DeferredRegister< ? > lastDeferredRegister = null;

    public static IEventBus getEventBus( String modId ) {
        return EVENT_BUSES.get( modId );
    }
}
