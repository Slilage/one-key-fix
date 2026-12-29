package com.yeh.mzmix2024.displayfix.refactor.core;

import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Existing Encryption2 stream framing, shared with JVM fragmentation checks. */
public final class EncryptedNotificationBuffer {
    private final ByteArrayOutputStream buffer = new ByteArrayOutputStream();

    public void reset() { buffer.reset(); }

    public List<byte[]> append(byte[] value) {
        buffer.write(value, 0, value.length);
        byte[] all = buffer.toByteArray();
        List<byte[]> frames = new ArrayList<>();
        int offset = 0;
        while (all.length - offset >= 3) {
            if (all[offset] != 0x5A || all[offset + 1] != (byte) 0xA5) { offset++; continue; }
            int wireLength = (all[offset + 2] & 255) + 13;
            if (all.length - offset < wireLength) break;
            frames.add(Arrays.copyOfRange(all, offset, offset + wireLength));
            offset += wireLength;
        }
        buffer.reset();
        if (offset < all.length) buffer.write(all, offset, all.length - offset);
        return frames;
    }
}
