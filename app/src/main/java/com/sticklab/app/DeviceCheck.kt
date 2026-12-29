package com.sticklab.app

import android.os.Build

// Wie gut StickLab dieses Gerät kennt (Plan Regel 7: "Die App prüft Gerät und Firmware-Version. Auf unbekannten
// Geräten oder Versionen bleiben riskante Funktionen aus")
enum class DeviceSupport {
    // Odin 3 mit einer Firmware, auf der alles gemessen wurde: alle Funktionen
    KNOWN,

    // Odin 3 mit anderer Firmware: Werte wie im Odin-Menü gehen, virtueller Controller bleibt aus (Plan E2:
    // ein Firmware-Update kann den Weg schließen)
    UNKNOWN_FIRMWARE,

    // Gerät, auf dem Curve mode noch nie lief (Odin 3 Portal): alles andere geht. Auch die Schwarze Liste von
    // com.odin.mapping bleibt unberührt (OdinMapping), denn nur Curve mode braucht sie
    NO_CURVE_MODE,

    // Anderes Gerät: StickLab schickt nichts an das Gerät (Plan E6: andere Geräte später)
    UNKNOWN_DEVICE;

    // Darf StickLab hier die Schwarze Liste lesen und ändern? Auf einem Odin 3 immer, auch nach einem Firmware-Update:
    // "Restore everything" muss einen früheren Eintrag wieder entfernen können
    val usesBlackList: Boolean get() = this == KNOWN || this == UNKNOWN_FIRMWARE

    // Darf hier der Licht-Motor laufen (einzelne LEDs, Reaktionen; LICHT_PLAN.md)? Odin 3 mit bekannter Firmware: am Odin des
    // Besitzers getestet. Odin 3 Portal: mit Diagnose 1.4 bewiesen (12.12.2026, Firmware 1.0.0.259: gleiche LED-Chips an
    // I2C 10/11, SELinux permissive, Verbindung App–Motor, keine Schreibfehler). Der Motor prüft die Chip-Namen ohnehin selbst
    val usesLightMotor: Boolean get() = this == KNOWN || this == NO_CURVE_MODE
}

// Die Geräte, die StickLab kennt.
// modelName = Modellname in Android (ro.product.model).
// firmwarePrefix = Anfang des Firmware-Texts (ro.build.display.id), danach folgt die Versionsnummer.
// curveModeFirmware = Firmware-Versionen, auf denen der virtuelle Controller geprüft ist, leer = auf keiner.
// blackListGetCode / blackListSetCode = Nummern der Schwarzen Liste in com.odin.mapping (null = nicht bewiesen).
// inputEventNumber / inputDevMinor = /dev/input/event<n> (13:<minor>) des eingebauten Controllers (null = nicht bewiesen).
// hasBackButtons = hat das Gerät physische M1/M2-Tasten auf der Rückseite?
// lightMotorProven = ist der Licht-Motor (direktes I2C) auf diesem Gerät bewiesen?
// minStickDeadzone = kleinste Stick-Deadzone, die die Firmware wirklich annimmt (Thor klemmt in librsinput.so auf 5 %)
enum class OdinModel(
    val modelName: String,
    val firmwarePrefix: String,
    val curveModeFirmware: Set<String>,
    val blackListGetCode: Int? = null,
    val blackListSetCode: Int? = null,
    val inputEventNumber: Int? = null,
    val inputDevMinor: Int? = null,
    val hasBackButtons: Boolean = true,
    val lightMotorProven: Boolean = true,
    val minStickDeadzone: Float = 0.0f,
) {

    // "Odin3_V1.0.0.187_20260616_193307_user": Stand aller Messungen seit 10.10.2026 (PROJEKT_DOKU Abschnitt 2)
    ODIN_3(
        modelName = "Odin3",
        firmwarePrefix = "Odin3_V",
        curveModeFirmware = setOf("1.0.0.187"),
        blackListGetCode = 37,
        blackListSetCode = 38,
        inputEventNumber = 8,
        inputDevMinor = 72,
    ),

    // "Odin3Portal_V1.0.0.259_20261202_175755_user": Einstellungen, M1/M2 und die Aufrufe für Deadzone, Sensitivity
    // und Trigger am Gerät bewiesen (Diagnose-Berichte vom 09.12.2026)
    ODIN_3_PORTAL("Odin3 Portal", "Odin3Portal_V", emptySet()),

    // "Thor_V1.0.0.377_20260206_165408_user" (AYN Thor Base/Pro/Max, QCS8550/kalama; nicht der SD865 "AYN Thor Lite"):
    // Aufrufe 9/10/12-15 (Diagnose) und Licht-Motor (I2C 3/6, htr3212l/r) bewiesen. Keine M1/M2-Tasten,
    // Firmware klemmt Stick-Deadzone auf >= 5 %. Schwarze Liste liegt auf 35/36 (37/38 sind Lüftersteuerung!),
    // eingebauter Controller liegt auf /dev/input/event9 (13:73)
    AYN_THOR(
        modelName = "AYN Thor",
        firmwarePrefix = "Thor_V",
        curveModeFirmware = setOf("1.0.0.377"),
        blackListGetCode = 35,
        blackListSetCode = 36,
        inputEventNumber = 9,
        inputDevMinor = 73,
        hasBackButtons = false,
        lightMotorProven = true,
        minStickDeadzone = 0.05f,
    );

    // Auto-Set setzt die Deadzone zum Messen auf 0 %; mit Firmware-Untergrenze lässt sich darunter nichts messen
    val supportsAutoSet: Boolean get() = minStickDeadzone == 0.0f
}

// Die Prüfung selbst: nur Vergleich von Texten, ohne Android-Teile, darum auf dem Laptop geprüft
// (DeviceCheckTest). Die Werte des laufenden Geräts holt DeviceCheck.current
object DeviceCheck {

    // Versionsnummer hinter dem Anfang des Firmware-Texts, bis zum nächsten Unterstrich
    private val VERSION_FORMAT = Regex("^(\\d+(?:\\.\\d+)*)_")

    // Der Stand dieses Geräts (ändert sich nicht, solange die App läuft)
    val current: DeviceSupport by lazy { classify(Build.MODEL, Build.DISPLAY) }

    // Fähigkeiten des laufenden Geräts
    val currentModelInfo: OdinModel? by lazy { modelOf(Build.MODEL) }
    val currentUsesLightMotor: Boolean by lazy { usesLightMotor(Build.MODEL, Build.DISPLAY) }
    val currentHasBackButtons: Boolean by lazy { hasBackButtons(Build.MODEL) }
    val currentMinStickDeadzone: Float by lazy { minStickDeadzone(Build.MODEL) }
    val currentSupportsAutoSet: Boolean by lazy { supportsAutoSet(Build.MODEL) }

    // Version dieses Geräts für die Anzeige, null = unbekanntes Format
    val currentFirmware: String? get() = modelOf(Build.MODEL)?.let { firmwareVersion(it, Build.DISPLAY) }

    // Modellname dieses Geräts für die Anzeige
    val currentModel: String get() = Build.MODEL

    fun classify(model: String?, display: String?): DeviceSupport {
        val odin = modelOf(model) ?: return DeviceSupport.UNKNOWN_DEVICE
        return when {
            odin.curveModeFirmware.isEmpty() -> DeviceSupport.NO_CURVE_MODE
            firmwareVersion(odin, display) in odin.curveModeFirmware -> DeviceSupport.KNOWN
            else -> DeviceSupport.UNKNOWN_FIRMWARE
        }
    }

    fun usesLightMotor(model: String?, display: String?): Boolean =
        classify(model, display).usesLightMotor && (modelOf(model)?.lightMotorProven == true)

    fun hasBackButtons(model: String?): Boolean = modelOf(model)?.hasBackButtons ?: true

    fun minStickDeadzone(model: String?): Float = modelOf(model)?.minStickDeadzone ?: SettingLimits.DEADZONE.start

    fun supportsAutoSet(model: String?): Boolean = modelOf(model)?.supportsAutoSet ?: true

    // Version aus dem langen Firmware-Text, null = Text hat ein anderes Format
    fun firmwareVersion(model: OdinModel, display: String?): String? {
        if (display == null || !display.startsWith(model.firmwarePrefix)) return null
        return VERSION_FORMAT.find(display.removePrefix(model.firmwarePrefix))?.groupValues?.get(1)
    }

    // Nur der genaue Name zählt: Ein ähnlich benanntes neues Gerät bleibt unbekannt
    private fun modelOf(model: String?): OdinModel? = OdinModel.entries.firstOrNull { it.modelName == model }
}
