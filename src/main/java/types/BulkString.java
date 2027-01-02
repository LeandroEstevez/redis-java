package types;

import enums.BulkStringParsingStatus;
import utils.RespResult;

import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

public class BulkString implements RespResult {
    private List<Byte> byteList;
    private int currentSize = 0;
    private int length = 0;
    private String lengthStr = "";
    private Byte lastByte = null;
    private BulkStringParsingStatus status = BulkStringParsingStatus.TYPE;
    private boolean nullBulk = false;

    public BulkString() {
        this.byteList = new ArrayList<>();
    }

    public BulkString(byte[] data) {
        if (data == null) {
            this.nullBulk = true;
        } else {
            this.byteList = new ArrayList<>();

            for (int i = 0; i < data.length; i++) {
                Byte bt = data[i];
                this.byteList.add(bt);
            }
        }
    }

    public boolean parseBulkString(Deque<Byte> queue) {
        Byte poppedByte;

        while (queue.isEmpty() == false) {
            Byte newByte = queue.peekFirst();
            byte b = newByte.byteValue();

            if (this.status == BulkStringParsingStatus.TYPE) {
                this.status = BulkStringParsingStatus.LENGTH;
                poppedByte = queue.pop();
                System.out.print((char) poppedByte.byteValue());
            } else if (this.status == BulkStringParsingStatus.LENGTH) {
                if (b == '\r') {
                    this.status = BulkStringParsingStatus.TERMINATOR;
                    this.length = Integer.parseInt(this.lengthStr);
                } else {
                    char digit = (char) b;
                    this.lengthStr += digit;
                    poppedByte = queue.pop();
                    System.out.print((char) poppedByte.byteValue());
                }
            } else if (this.status == BulkStringParsingStatus.TERMINATOR) {
                if (b != '\r' && b != '\n') {
                    if ((this.currentSize != 0 && this.length != 0 ) && this.currentSize == this.length) {
                        return true;
                    } else {
                        this.status = BulkStringParsingStatus.DATA;
                    }
                } else {
                    poppedByte = queue.pop();
                    System.out.print((char) poppedByte.byteValue());
                }
            } else if (this.status == BulkStringParsingStatus.DATA) {
                poppedByte = queue.pop();
                System.out.print((char) poppedByte.byteValue());
                this.byteList.add(poppedByte);
                this.currentSize += 1;

                if (this.currentSize == this.length) {
                    this.status = BulkStringParsingStatus.TERMINATOR;
                }
            }

            this.lastByte = newByte;
        }

        return this.currentSize == this.length;
    }

    @Override
    public byte[] serialize() {
        List<Byte> result = new ArrayList<>();
        // Serialize type
        byte b = '$';
        Byte bt = b;
        result.add(bt);

        if (this.nullBulk) {
            // Serialize length of data
            String lengthStr = "-1";

            for (int i = 0; i < lengthStr.length(); i++) {
                b = (byte) lengthStr.charAt(i);
                bt = b;
                result.add(bt);
            }
        } else {
            // Serialize length of data
            int length = this.byteList.size();
            String lengthStr = String.valueOf(length);

            for (int i = 0; i < lengthStr.length(); i++) {
                b = (byte) lengthStr.charAt(i);
                bt = b;
                result.add(bt);
            }

            // Serialize terminator 1
            b = (byte) '\r';
            bt = b;
            result.add(bt);

            b = (byte) '\n';
            bt = b;
            result.add(bt);

            // Add data
            result.addAll(this.byteList);
        }

        // Serialize final terminator
        b = (byte) '\r';
        bt = b;
        result.add(bt);

        b = (byte) '\n';
        bt = b;
        result.add(bt);

        // Place everything in a byte array
        length = result.size();
        byte[] arrResult = new byte[length];

        for (int i = 0; i < result.size(); i++) {
            arrResult[i] = result.get(i).byteValue();
        }

        return arrResult;
    }

    public String getStringValue() {
        String str = "";

        for (int i = 0; i < this.byteList.size(); i++) {
            Byte bt = this.byteList.get(i);
            str += (char) bt.byteValue();
        }

        return str;
    }

    public int getIntegerValue() {
        String integerStr = this.getStringValue();

        return Integer.valueOf(integerStr);
    }

    public List<Byte> getByteList() {
        return byteList;
    }

    public byte[] getRawByteArr() {
        byte[] rawArr = new byte[this.byteList.size()];

        for (int i = 0; i < this.byteList.size(); i++) {
            rawArr[i] = this.byteList.get(i).byteValue();
        }

        return rawArr;
    }
}
