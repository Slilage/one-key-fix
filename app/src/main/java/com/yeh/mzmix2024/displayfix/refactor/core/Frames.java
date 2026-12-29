package com.yeh.mzmix2024.displayfix.refactor.core;

/** Byte-frame helpers shared by the BLE layer. */
public final class Frames {
    private Frames() {}
    public static byte[] concat(byte[]... values) {
        int length = 0;
        for (byte[] v : values) length += v.length;
        byte[] out = new byte[length];
        int offset = 0;
        for (byte[] v : values) {
            System.arraycopy(v, 0, out, offset, v.length);
            offset += v.length;
        }
        return out;
    }
    public static byte[] hex(String value) {
        byte[] out = new byte[value.length() / 2];
        for (int i = 0; i < out.length; i++) {
            out[i] = (byte) Integer.parseInt(value.substring(i * 2, i * 2 + 2), 16);
        }
        return out;
    }
}
