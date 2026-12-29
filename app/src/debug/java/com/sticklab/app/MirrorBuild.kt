package com.sticklab.app

// Was das Hilfsprogramm dieser Version kennzeichnet: die Debug-App (echte App siehe src/release). Das Programm liegt in
// src/debug/jniLibs (Name "StickLab Controller", 27552 Bytes, NDK 30.0.16248370 -O2 -Wall -Wextra -Werror -fPIE -pie -lm,
// zweimal bitgleich gebaut 29.12.2026: event8 Odin 3 + event9 AYN Thor).
// Vorher 7ceac293… (06.11.2026), dc92f0de… (Z11), 06e592… (6b), 677564… (Z-1), 9f4e1ec0… (Stufe 5, 10 min)
internal object MirrorBuild {
    const val PACKAGE = "com.sticklab.app.debug"
    const val PROGRAM_SHA256 = "01b786b49c67e8ebe43f87f054221941cd1517f29609ff52476707d80f21bba0"
}
