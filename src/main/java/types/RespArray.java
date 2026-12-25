package types;

import enums.ArrayParsingStatus;

import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

public class RespArray {
    private List<BulkString> arr;
    private int currentSize = 0;
    private int length = 0;
    private String lengthStr = "";
    private Byte lastByte = null;
    private ArrayParsingStatus status = ArrayParsingStatus.TYPE;

    public RespArray() {
        this.arr = new ArrayList<>();
        this.arr.add(new BulkString());
    }

    public boolean parseArray(Deque<Byte> queue) {
        Byte poppedByte;

        while (queue.isEmpty() == false) {
            Byte newByte = queue.peekFirst();
            byte b = newByte.byteValue();

            if (this.status == ArrayParsingStatus.TYPE) {
                this.status = ArrayParsingStatus.LENGTH;
                poppedByte = queue.pop();
                System.out.print((char) poppedByte.byteValue());
            } else if (this.status == ArrayParsingStatus.LENGTH) {
                if (b == '\r') {
                    this.status = ArrayParsingStatus.TERMINATOR;
                    this.length = Integer.parseInt(this.lengthStr);
                } else {
                    char digit = (char) b;
                    this.lengthStr += digit;
                    poppedByte = queue.pop();
                    System.out.print((char) poppedByte.byteValue());
                }
            } else if (this.status == ArrayParsingStatus.TERMINATOR) {
                if (b != '\r' && b != '\n') {
                    this.status = ArrayParsingStatus.ELEMENT;
                } else {
                    poppedByte = queue.pop();
                    System.out.print((char) poppedByte.byteValue());
                }
            } else if (this.status == ArrayParsingStatus.ELEMENT) {
                int last_index = this.arr.size() - 1;
                BulkString currentBulkString = this.arr.get(last_index);

                boolean done = currentBulkString.parseBulkString(queue);

                if (done) {
                    this.currentSize += 1;

                    if (this.currentSize != this.length) {
                        BulkString newBulkString = new BulkString();
                        this.arr.add(newBulkString);
                    } else {
                        this.status = ArrayParsingStatus.DONE;
                        return true;
                    }
                }
            }

            this.lastByte = newByte;
        }

        for (int i = 0; i < this.arr.size(); i++) {
            System.out.print(this.arr);
        }

        return this.currentSize == this.length;
    }

    public byte[] serializeRespArray() {
        return new byte['0'];
    }

    public List<BulkString> getArr() {
        return arr;
    }

    @Override
    public String toString() {
        String toStr = "RespArray size: " + this.arr.size() + "\n";

        for (int i = 0; i < this.arr.size(); i++) {
            BulkString bulkString = this.arr.get(i);
            toStr += "bulkString size: " + bulkString.getArr().size() + "\n";
        }

        return toStr;
    }
}

