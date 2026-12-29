package dev.pulse.client.modules.integration;

import com.sun.jna.Function;
import com.sun.jna.Memory;
import com.sun.jna.Native;
import com.sun.jna.NativeLibrary;
import com.sun.jna.Pointer;
import org.apache.logging.log4j.LogManager;


/** Encrypts data for the current Windows user with DPAPI, through the JNA library that Minecraft ships. */
final class DataProtection {
    private static final int NO_PROMPTS = 1;

    private DataProtection() { }

    /** Returns null when encryption is not available, e.g. on another operating system. */
    static byte[] encrypt(byte[] plain) { return call("CryptProtectData", plain); }

    /** Returns null when the data was damaged or belongs to another user. */
    static byte[] decrypt(byte[] encrypted) { return call("CryptUnprotectData", encrypted); }

    private static byte[] call(String function, byte[] input) {
        if (input.length == 0 || !System.getProperty("os.name").startsWith("Windows")) return null;
        try {
            // struct DATA_BLOB { DWORD size; BYTE* data; }, where the pointer is aligned to its own size.
            int pointerAt = Native.POINTER_SIZE;
            Memory data = new Memory(input.length);
            data.write(0, input, 0, input.length);
            Memory source = new Memory(pointerAt * 2);
            source.clear();
            source.setInt(0, input.length);
            source.setPointer(pointerAt, data);
            Memory result = new Memory(pointerAt * 2);
            result.clear();
            Function crypt = NativeLibrary.getInstance("Crypt32").getFunction(function, Function.ALT_CONVENTION);
            boolean ok = crypt.invokeInt(new Object[] {source, null, null, null, null, NO_PROMPTS, result}) != 0;
            data.clear();
            if (!ok) return null;
            Pointer output = result.getPointer(pointerAt);
            byte[] bytes = output.getByteArray(0, result.getInt(0));
            NativeLibrary.getInstance("Kernel32").getFunction("LocalFree", Function.ALT_CONVENTION).invokePointer(new Object[] {output});
            return bytes;
        } catch (RuntimeException | LinkageError e) {
            LogManager.getLogger("Pulse/Spotify").warn("Windows data protection is not available: {}", e.toString());
            return null;
        }
    }
}
