// src/client/java/pl/verse/fireworkfixed/client/DpapiUtil.java
package pl.verse.fireworkfixed.client;

import com.sun.jna.Library;
import com.sun.jna.Native;
import com.sun.jna.Pointer;
import com.sun.jna.Structure;
import com.sun.jna.ptr.PointerByReference;

import java.util.Arrays;
import java.util.List;

public final class DpapiUtil {
    public interface Crypt32 extends Library {
        Crypt32 INSTANCE = Native.load("crypt32", Crypt32.class);
        boolean CryptUnprotectData(DATA_BLOB pDataIn, PointerByReference ppszDataDescr,
                                   DATA_BLOB pOptionalEntropy, Pointer pvReserved,
                                   Pointer pPromptStruct, int dwFlags, DATA_BLOB pDataOut);
        boolean LocalFree(Pointer hMem);
    }

    @Structure.FieldOrder({"cbData", "pbData"})
    public static class DATA_BLOB extends Structure {
        public int cbData;
        public Pointer pbData;
        public DATA_BLOB() {}
        public DATA_BLOB(byte[] data) {
            this.cbData = data.length;
            this.pbData = new com.sun.jna.Memory(data.length);
            this.pbData.write(0, data, 0, data.length);
        }
        public byte[] toBytes() {
            return pbData == null ? new byte[0] : pbData.getByteArray(0, cbData);
        }
    }

    public static byte[] unprotect(byte[] data) {
        try {
            DATA_BLOB in = new DATA_BLOB(data);
            DATA_BLOB out = new DATA_BLOB();
            PointerByReference descr = new PointerByReference();
            boolean ok = Crypt32.INSTANCE.CryptUnprotectData(in, descr, null, null, null, 0, out);
            if (!ok) return null;
            byte[] result = out.toBytes();
            if (out.pbData != null) Crypt32.INSTANCE.LocalFree(out.pbData);
            return result;
        } catch (Throwable t) {
            return null;
        }
    }

    private DpapiUtil() {}
}