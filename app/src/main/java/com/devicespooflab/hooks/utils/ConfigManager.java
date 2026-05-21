package com.devicespooflab.hooks.utils;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.util.HashMap;
import java.util.Map;

/**
 * Manages configuration for spoofed values.
 * Reads from standalone config file or uses embedded Pixel 7 Pro defaults.
 * No Magisk dependency - works as standalone LSPosed module.
 */
public class ConfigManager {

    // Config file paths (tried in order)
    // NOTE: Using different paths from Magisk module (/data/adb/modules/devicespooflab)
    // to avoid conflicts. This LSPosed module is standalone.
    private static final String[] CONFIG_PATHS = {
        "/data/data/com.devicespooflab.hooks/files/device_profile.conf",  // App's private storage
        "/sdcard/DeviceSpoofLab-Hooks/device_profile.conf"                 // SD card fallback
    };

    // Cached configuration
    private static Map<String, String> allProperties = null;

    // Legacy cached identifiers (for backward compatibility)
    private static String cachedIMEI = null;
    private static String cachedMEID = null;
    private static String cachedIMSI = null;
    private static String cachedICCID = null;
    private static String cachedPhoneNumber = null;
    private static String cachedSerial = null;
    private static String cachedGAID = null;
    private static String cachedGSFId = null;
    private static String cachedAndroidId = null;
    private static byte[] cachedMediaDrmId = null;
    private static String cachedAppSetId = null;

    public static void init() {
        allProperties = readConfigFile();
    }

    private static Map<String, String> readConfigFile() {
        Map<String, String> config = new HashMap<>();

        // Try each config path in order
        for (String configPath : CONFIG_PATHS) {
            File configFile = new File(configPath);
            if (configFile.exists() && configFile.canRead()) {
                try (BufferedReader reader = new BufferedReader(new FileReader(configFile))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        line = line.trim();

                        if (line.isEmpty() || line.startsWith("#")) {
                            continue;
                        }

                        int equalIndex = line.indexOf('=');
                        if (equalIndex > 0) {
                            String key = line.substring(0, equalIndex).trim();
                            String value = line.substring(equalIndex + 1).trim();

                            if (value.startsWith("\"") && value.endsWith("\"")) {
                                value = value.substring(1, value.length() - 1);
                            }

                            config.put(key, value);
                        }
                    }
                    // Successfully read config, return it
                    return config;
                } catch (Exception e) {
                    // Failed to read this config, try next path
                }
            }
        }

        // No config file found, use embedded defaults
        return getEmbeddedDefaults();
    }

    /**
     * Get embedded defaults — Awesomeree Pixel 6a stealth fleet profile_e
     * (Redmi Note 13 Pro 5G / garnet / Android 14 / U Mobile MY).
     * Used when no external config file is readable (the /data/data path
     * is owner-only mode 700, unreachable from hooked processes — embedded
     * defaults are the actual config in practice).
     */
    private static Map<String, String> getEmbeddedDefaults() {
        Map<String, String> defaults = new HashMap<>();

        // === TELEPHONY IDENTIFIERS (read by patched getters via hasConfigValue) ===
        defaults.put("IMEI", "869871067435218");
        defaults.put("IMSI", "502181234567890");
        defaults.put("MEID", "A0123456789ABC");
        defaults.put("ICCID", "8960181234567890123");
        defaults.put("PHONE_NUMBER", "+60189876543");

        // === Device Identity (Redmi Note 13 Pro 5G / garnet) ===
        defaults.put("ro.product.brand", "Redmi");
        defaults.put("ro.product.manufacturer", "Xiaomi");
        defaults.put("ro.product.model", "23117RA68G");
        defaults.put("ro.product.name", "garnet_global");
        defaults.put("ro.product.device", "garnet");
        defaults.put("ro.product.board", "garnet");
        defaults.put("ro.hardware", "mt6886");
        defaults.put("ro.board.platform", "mt6886");

        // Partition-specific (8 partitions × 5 props)
        String[] partitions = {"product", "system", "system_ext", "vendor", "vendor_dlkm", "odm", "bootimage", "system_dlkm"};
        for (String partition : partitions) {
            defaults.put("ro.product." + partition + ".brand", "Redmi");
            defaults.put("ro.product." + partition + ".manufacturer", "Xiaomi");
            defaults.put("ro.product." + partition + ".model", "23117RA68G");
            defaults.put("ro.product." + partition + ".name", "garnet_global");
            defaults.put("ro.product." + partition + ".device", "garnet");
        }

        // === Build Info (Redmi/garnet:14/UKQ1.230917.001/V816.0.5.0.UNNMIXM) ===
        String fingerprint = "Redmi/garnet_global/garnet:14/UKQ1.230917.001/V816.0.5.0.UNNMIXM:user/release-keys";
        defaults.put("ro.build.fingerprint", fingerprint);
        defaults.put("ro.build.id", "UKQ1.230917.001");
        defaults.put("ro.build.display.id", "UKQ1.230917.001");
        defaults.put("ro.build.version.incremental", "V816.0.5.0.UNNMIXM");
        defaults.put("ro.build.type", "user");
        defaults.put("ro.build.tags", "release-keys");
        defaults.put("ro.build.description", "garnet_global-user 14 UKQ1.230917.001 V816.0.5.0.UNNMIXM release-keys");
        defaults.put("ro.build.product", "garnet_global");
        defaults.put("ro.build.device", "garnet");
        defaults.put("ro.build.characteristics", "nosdcard");
        defaults.put("ro.build.flavor", "garnet_global-user");

        defaults.put("ro.build.version.release", "14");
        defaults.put("ro.build.version.release_or_codename", "14");
        defaults.put("ro.build.version.release_or_preview_display", "14");
        defaults.put("ro.build.version.sdk", "34");
        defaults.put("ro.build.version.codename", "REL");
        defaults.put("ro.build.version.security_patch", "2024-09-01");

        // Partition build fingerprints
        defaults.put("ro.product.build.fingerprint", fingerprint);
        defaults.put("ro.product.build.id", "UKQ1.230917.001");
        defaults.put("ro.product.build.tags", "release-keys");
        defaults.put("ro.product.build.type", "user");
        defaults.put("ro.product.build.version.incremental", "V816.0.5.0.UNNMIXM");
        defaults.put("ro.product.build.version.release", "14");
        defaults.put("ro.product.build.version.release_or_codename", "14");
        defaults.put("ro.product.build.version.sdk", "34");

        defaults.put("ro.system.build.fingerprint", fingerprint);
        defaults.put("ro.system_ext.build.fingerprint", fingerprint);
        defaults.put("ro.vendor.build.fingerprint", fingerprint);
        defaults.put("ro.odm.build.fingerprint", fingerprint);
        defaults.put("ro.bootimage.build.fingerprint", fingerprint);
        defaults.put("ro.system_dlkm.build.fingerprint", fingerprint);
        defaults.put("ro.vendor_dlkm.build.fingerprint", fingerprint);

        defaults.put("ro.vendor.build.version.release", "14");
        defaults.put("ro.vendor.build.version.release_or_codename", "14");
        defaults.put("ro.vendor_dlkm.build.version.release", "14");
        defaults.put("ro.vendor_dlkm.build.version.release_or_codename", "14");
        defaults.put("ro.odm.build.version.release", "14");
        defaults.put("ro.odm.build.version.release_or_codename", "14");
        defaults.put("ro.bootimage.build.version.release", "14");
        defaults.put("ro.bootimage.build.version.release_or_codename", "14");
        defaults.put("ro.system_dlkm.build.version.release", "14");
        defaults.put("ro.system_dlkm.build.version.release_or_codename", "14");

        // Security (13 properties)
        defaults.put("ro.debuggable", "0");
        defaults.put("ro.secure", "1");
        defaults.put("ro.adb.secure", "1");
        defaults.put("ro.build.selinux", "0");
        defaults.put("ro.boot.verifiedbootstate", "green");
        defaults.put("ro.boot.flash.locked", "1");
        defaults.put("ro.boot.vbmeta.device_state", "locked");
        defaults.put("ro.boot.warranty_bit", "0");
        defaults.put("sys.oem_unlock_allowed", "0");
        defaults.put("ro.boot.veritymode", "enforcing");
        defaults.put("ro.crypto.state", "encrypted");
        defaults.put("ro.kernel.qemu", "0");
        defaults.put("ro.boot.qemu", "0");

        // Anti-emulator detection - hide all qemu/ranchu/goldfish properties
        defaults.put("ro.boot.qemu.avd_name", "");
        defaults.put("ro.boot.qemu.camera_hq_edge_processing", "0");
        defaults.put("ro.boot.qemu.camera_protocol_ver", "0");
        defaults.put("ro.boot.qemu.cpuvulkan.version", "0");
        defaults.put("ro.boot.qemu.gltransport.drawFlushInterval", "0");
        defaults.put("ro.boot.qemu.gltransport.name", "");
        defaults.put("ro.boot.qemu.hwcodec.avcdec", "0");
        defaults.put("ro.boot.qemu.hwcodec.hevcdec", "0");
        defaults.put("ro.boot.qemu.hwcodec.vpxdec", "0");
        defaults.put("ro.boot.qemu.settings.system.screen_off_timeout", "0");
        defaults.put("ro.boot.qemu.virtiowifi", "0");
        defaults.put("ro.boot.qemu.vsync", "0");

        // === Hardware (Mediatek Dimensity 7200 Ultra / mt6886) ===
        defaults.put("ro.boot.hardware", "mt6886");
        defaults.put("ro.boot.hardware.vulkan", "mali");
        defaults.put("ro.boot.hardware.gltransport", "");
        defaults.put("ro.boot.mode", "normal");
        defaults.put("ro.product.cpu.abi", "arm64-v8a");
        defaults.put("ro.product.cpu.abilist", "arm64-v8a,armeabi-v7a,armeabi");
        defaults.put("ro.product.cpu.abilist64", "arm64-v8a");
        defaults.put("ro.product.cpu.abilist32", "armeabi-v7a,armeabi");
        defaults.put("ro.arch", "arm64");
        defaults.put("ro.sf.lcd_density", "440");
        defaults.put("ro.treble.enabled", "true");

        defaults.put("ro.hardware.vulkan", "mali");
        defaults.put("ro.hardware.gralloc", "mt6886");
        defaults.put("ro.hardware.power", "mt6886-power");
        defaults.put("ro.hardware.egl", "mali");
        defaults.put("ro.soc.model", "mt6886");
        defaults.put("ro.soc.manufacturer", "Mediatek");

        // Screen — Redmi Note 13 Pro 5G (1220 x 2712 @ 440dpi)
        defaults.put("screen.width", "1220");
        defaults.put("screen.height", "2712");
        defaults.put("screen.density", "440");

        // CPU/Memory hardware specs (Pixel 7 Pro: Tensor G2, 12GB RAM)
        defaults.put("dalvik.vm.heapsize", "576m");
        defaults.put("dalvik.vm.heapgrowthlimit", "256m");
        defaults.put("dalvik.vm.heapmaxfree", "8m");
        defaults.put("dalvik.vm.heapminfree", "512k");
        defaults.put("dalvik.vm.heapstartsize", "8m");
        defaults.put("dalvik.vm.heaptargetutilization", "0.75");

        // === Carrier/GSM (U Mobile MY — MCC 502, MNC 18) ===
        defaults.put("gsm.operator.alpha", "U Mobile");
        defaults.put("gsm.operator.numeric", "50218");
        defaults.put("gsm.operator.iso-country", "my");
        defaults.put("gsm.sim.operator.alpha", "U Mobile");
        defaults.put("gsm.sim.operator.numeric", "50218");
        defaults.put("gsm.sim.operator.iso-country", "my");
        defaults.put("persist.sys.timezone", "Asia/Kuala_Lumpur");
        defaults.put("persist.sys.usb.config", "none");

        // === Serial / ANDROID_ID (match profile_e — also spoofed by MHPC at boot) ===
        defaults.put("ro.serialno", "c71f65068cd7d587");
        defaults.put("ro.boot.serialno", "c71f65068cd7d587");

        // WebView UA (Redmi Note 13 Pro 5G on Android 14)
        defaults.put("webview.user_agent", "Mozilla/5.0 (Linux; Android 14; 23117RA68G) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36");

        return defaults;
    }

    private static String getConfigValue(String key) {
        if (allProperties == null) {
            init();
        }
        return allProperties.get(key);
    }

    private static boolean hasConfigValue(String key) {
        String value = getConfigValue(key);
        return value != null && !value.isEmpty();
    }

    /**
     * Generic system property accessor
     * Returns spoofed value for the given property key
     */
    public static String getSystemProperty(String key, String defaultValue) {
        String value = getConfigValue(key);
        return (value != null) ? value : defaultValue;
    }

    public static String getIMEI() {
        if (cachedIMEI == null) {
            if (hasConfigValue("IMEI")) {
                cachedIMEI = getConfigValue("IMEI");
            } else {
                cachedIMEI = RandomGenerator.generateIMEI();
            }
        }
        return cachedIMEI;
    }

    public static String getMEID() {
        if (cachedMEID == null) {
            if (hasConfigValue("MEID")) {
                cachedMEID = getConfigValue("MEID");
            } else {
                cachedMEID = RandomGenerator.generateMEID();
            }
        }
        return cachedMEID;
    }

    public static String getIMSI() {
        if (cachedIMSI == null) {
            if (hasConfigValue("IMSI")) {
                cachedIMSI = getConfigValue("IMSI");
            } else {
                cachedIMSI = RandomGenerator.generateIMSI();
            }
        }
        return cachedIMSI;
    }

    public static String getICCID() {
        if (cachedICCID == null) {
            if (hasConfigValue("ICCID")) {
                cachedICCID = getConfigValue("ICCID");
            } else {
                cachedICCID = RandomGenerator.generateICCID();
            }
        }
        return cachedICCID;
    }

    public static String getPhoneNumber() {
        if (cachedPhoneNumber == null) {
            if (hasConfigValue("PHONE_NUMBER")) {
                cachedPhoneNumber = getConfigValue("PHONE_NUMBER");
            } else {
                cachedPhoneNumber = RandomGenerator.generatePhoneNumber();
            }
        }
        return cachedPhoneNumber;
    }

    public static String getSerial() {
        if (cachedSerial == null) {
            if (hasConfigValue("SERIAL_NUMBER")) {
                cachedSerial = getConfigValue("SERIAL_NUMBER");
            } else {
                cachedSerial = RandomGenerator.generateSerial();
            }
        }
        return cachedSerial;
    }

    public static String getGAID() {
        if (cachedGAID == null) {
            cachedGAID = RandomGenerator.generateGAID();
        }
        return cachedGAID;
    }

    public static String getGSFId() {
        if (cachedGSFId == null) {
            cachedGSFId = RandomGenerator.generateGSFId();
        }
        return cachedGSFId;
    }

    public static String getAndroidId() {
        if (cachedAndroidId == null) {
            if (hasConfigValue("ANDROID_ID")) {
                cachedAndroidId = getConfigValue("ANDROID_ID");
            } else {
                cachedAndroidId = RandomGenerator.generateAndroidId();
            }
        }
        return cachedAndroidId;
    }

    public static byte[] getMediaDrmId() {
        if (cachedMediaDrmId == null) {
            cachedMediaDrmId = RandomGenerator.generateMediaDrmId();
        }
        return cachedMediaDrmId;
    }

    public static String getAppSetId() {
        if (cachedAppSetId == null) {
            cachedAppSetId = RandomGenerator.generateGAID(); // Same UUID format
        }
        return cachedAppSetId;
    }

    public static boolean isConfigAvailable() {
        if (allProperties == null) {
            init();
        }
        return !allProperties.isEmpty();
    }

    // ==================== Build Field Accessors ====================

    public static String getBuildFingerprint() {
        return getConfigValue("ro.build.fingerprint");
    }

    public static String getBuildModel() {
        return getConfigValue("ro.product.model");
    }

    public static String getBuildDevice() {
        return getConfigValue("ro.product.device");
    }

    public static String getBuildManufacturer() {
        return getConfigValue("ro.product.manufacturer");
    }

    public static String getBuildBrand() {
        return getConfigValue("ro.product.brand");
    }

    public static String getBuildProduct() {
        return getConfigValue("ro.product.name");
    }

    public static String getBuildBoard() {
        return getConfigValue("ro.product.board");
    }

    public static String getBuildHardware() {
        return getConfigValue("ro.hardware");
    }

    public static String getBuildBootloader() {
        String bootloader = getConfigValue("ro.bootloader");
        // If not in config, generate random one
        if (bootloader == null || bootloader.isEmpty()) {
            bootloader = RandomGenerator.generateBootloader();
        }
        return bootloader;
    }

    public static String getBuildId() {
        return getConfigValue("ro.build.id");
    }

    public static String getBuildDisplay() {
        return getConfigValue("ro.build.display.id");
    }

    public static String getBuildTags() {
        return getConfigValue("ro.build.tags");
    }

    public static String getBuildType() {
        return getConfigValue("ro.build.type");
    }

    public static String getBuildVersionRelease() {
        return getConfigValue("ro.build.version.release");
    }

    public static int getBuildVersionSdk() {
        String sdk = getConfigValue("ro.build.version.sdk");
        try {
            return Integer.parseInt(sdk);
        } catch (Exception e) {
            return 35; // Default to Android 15
        }
    }

    public static String getBuildVersionSecurityPatch() {
        return getConfigValue("ro.build.version.security_patch");
    }

    public static String getBuildVersionIncremental() {
        return getConfigValue("ro.build.version.incremental");
    }

    public static String getBuildVersionCodename() {
        return getConfigValue("ro.build.version.codename");
    }

    public static String getBuildDescription() {
        return getConfigValue("ro.build.description");
    }

    public static String getBuildCharacteristics() {
        return getConfigValue("ro.build.characteristics");
    }

    public static String getBuildFlavor() {
        return getConfigValue("ro.build.flavor");
    }

    public static String getWebViewUserAgent() {
        return getConfigValue("webview.user_agent");
    }

    // CPU/ABI accessors
    public static String getCpuAbi() {
        return getConfigValue("ro.product.cpu.abi");
    }

    public static String getCpuAbiList() {
        return getConfigValue("ro.product.cpu.abilist");
    }

    public static String getCpuAbiList64() {
        return getConfigValue("ro.product.cpu.abilist64");
    }

    public static String getCpuAbiList32() {
        return getConfigValue("ro.product.cpu.abilist32");
    }
}
