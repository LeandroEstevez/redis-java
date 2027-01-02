package utils;

import types.BulkString;

public class ByteArrayValue {
    private final byte[] data;
    private boolean expire = false;
    private long expiresAt;
    private int expiry = 0;

    public ByteArrayValue(byte[] data, BulkString expiry) {
        this.data = data.clone();

        if (expiry != null) {
            this.expire = true;

            byte[] byteArr = expiry.getRawByteArr();

            String expiryStr = "";

            for (int i = 0; i < byteArr.length; i++) {
                byte b = byteArr[i];
                char c = (char) b;
                expiryStr += c;
            }

            this.expiry = Integer.parseInt(expiryStr);
            this.expiresAt = System.currentTimeMillis() + this.expiry;
        }
    }

    public byte[] getData() {
        return data;
    }

    public boolean getExpire() {
        return expire;
    }

    public long getExpiresAt() {
        return expiresAt;
    }

    public int getExpiry() {
        return expiry;
    }
}
