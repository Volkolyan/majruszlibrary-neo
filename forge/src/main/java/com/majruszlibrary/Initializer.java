package com.majruszlibrary;

import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.fml.common.Mod;

@Mod( MajruszLibrary.MOD_ID )
public class Initializer {
	public Initializer() {
		MajruszLibrary.HELPER.register();
		NeoForge.EVENT_BUS.register( this );
	}
}
