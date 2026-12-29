package utils;

import java.util.Arrays;

public class ByteArrayKey {
    private final byte[] data;

    public ByteArrayKey(byte[] data) {
        this.data = data.clone();
    }

    @Override
    public boolean equals(Object obj) {
        if (obj instanceof ByteArrayKey other) {
            return Arrays.equals(data, other.data);
        }

        return false;
    }

    @Override
    public int hashCode() {
        return Arrays.hashCode(data);
    }
}
