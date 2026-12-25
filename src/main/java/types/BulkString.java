package types;

import enums.BulkStringParsingStatus;

import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

public class BulkString {
    private List<Byte> arr;
    private int currentSize = 0;
    private int length = 0;
    private String lengthStr = "";
    private Byte lastByte = null;
    private BulkStringParsingStatus status = BulkStringParsingStatus.TYPE;

    public BulkString() {
        this.arr = new ArrayList<>();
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
                this.arr.add(poppedByte);
                this.currentSize += 1;

                if (this.currentSize == this.length) {
                    this.status = BulkStringParsingStatus.TERMINATOR;
                }
            }

            this.lastByte = newByte;
        }

        return this.currentSize == this.length;
    }

    public byte[] serialize(String data) {
        List<Byte> result = new ArrayList<>();
        byte b = '$';
        Byte bt = b;
        result.add(bt);

        int length = data.length();
        String lengthStr = String.valueOf(length);

        for (int i = 0; i < lengthStr.length(); i++) {
            b = (byte) lengthStr.charAt(i);
            bt = b;
            result.add(bt);
        }

        b = (byte) '\r';
        bt = b;
        result.add(bt);

        b = (byte) '\n';
        bt = b;
        result.add(bt);

        for (int i = 0; i < data.length(); i++) {
            b = (byte) data.charAt(i);
            bt = b;
            result.add(bt);
        }

        b = (byte) '\r';
        bt = b;
        result.add(bt);

        b = (byte) '\n';
        bt = b;
        result.add(bt);

        length = result.size();
        byte[] arrResult = new byte[length];

        for (int i = 0; i < result.size(); i++) {
            arrResult[i] = result.get(i).byteValue();
        }

        return arrResult;
    }

    public String getStringValue() {
        String str = "";

        for (int i = 0; i < this.arr.size(); i++) {
            Byte bt = this.arr.get(i);
            str += (char) bt.byteValue();
        }

        return str;
    }

    public List<Byte> getArr() {
        return arr;
    }
}
