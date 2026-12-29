package com.sticklab.app

// Was das Hilfsprogramm dieser Version kennzeichnet: die echte App (Debug-Fassung siehe src/debug). Das Programm liegt in
// src/release/jniLibs, gebaut mit -DSTICKLAB_PACKAGE=\"com.sticklab.app\" (NDK 30.0.16248370 -O2 -Wall -Wextra -Werror
// -fPIE -pie -lm), zweimal bitgleich 29.12.2026, 27408 Bytes, Name "StickLab Controller" (event8 Odin 3 + event9 AYN Thor).
// Prüfsumme nie von Hand ändern, ohne das Programm neu zu bauen und zu prüfen
internal object MirrorBuild {
    const val PACKAGE = "com.sticklab.app"
    const val PROGRAM_SHA256 = "7e9925b3db7120e769fcc705f1023a07f177bcce1a503af95c811be8a4b4b7fb"
}
