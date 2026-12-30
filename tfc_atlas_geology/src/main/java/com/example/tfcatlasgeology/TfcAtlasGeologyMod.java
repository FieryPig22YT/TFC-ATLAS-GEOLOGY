package com.example.tfcatlasgeology;

import com.example.tfcatlasgeology.network.ModNetwork;
import net.minecraftforge.fml.common.Mod;

@Mod(TfcAtlasGeologyMod.MOD_ID)
public class TfcAtlasGeologyMod {
    public static final String MOD_ID = "tfc_atlas_geology";

    public TfcAtlasGeologyMod() {
        ModNetwork.register();
    }
}
