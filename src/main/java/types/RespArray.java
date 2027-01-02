package types;

import enums.ArrayParsingStatus;
import utils.RespResult;

import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

public class RespArray implements RespResult {
    private List<BulkString> bulkStringList;
    private int currentSize = 0;
    private int length = 0;
    private String lengthStr = "";
    private boolean forParsing = false;
    private ArrayParsingStatus status = ArrayParsingStatus.TYPE;

    public RespArray(boolean forParsing) {
        this.bulkStringList = new ArrayList<>();

        if (forParsing) {
            this.forParsing = true;
            this.bulkStringList.add(new BulkString());
        }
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
                int last_index = this.bulkStringList.size() - 1;
                BulkString currentBulkString = this.bulkStringList.get(last_index);

                boolean done = currentBulkString.parseBulkString(queue);

                if (done) {
                    this.currentSize += 1;

                    if (this.currentSize != this.length) {
                        BulkString newBulkString = new BulkString();
                        this.bulkStringList.add(newBulkString);
                    } else {
                        this.status = ArrayParsingStatus.DONE;
                        return true;
                    }
                }
            }
        }

        for (int i = 0; i < this.bulkStringList.size(); i++) {
            System.out.print(this.bulkStringList);
        }

        return this.currentSize == this.length;
    }

    public List<BulkString> getBulkStringList() {
        return bulkStringList;
    }

    public void addBulkString(BulkString bulkString) {
        this.getBulkStringList().add(bulkString);
        this.length += 1;
    }

    @Override
    public String toString() {
        String toStr = "RespArray size: " + this.bulkStringList.size() + "\n";

        for (int i = 0; i < this.bulkStringList.size(); i++) {
            BulkString bulkString = this.bulkStringList.get(i);
            toStr += "bulkString size: " + bulkString.getByteList().size() + "\n";
        }

        return toStr;
    }

    @Override
    public byte[] serialize() {
        List<Byte> result = new ArrayList<>();
        // Serialize type
        byte b = '*';
        Byte bt = b;
        result.add(bt);

        if (this.length == 0) {
            String lengthStr = "0";

            for (int i = 0; i < lengthStr.length(); i++) {
                b = (byte) lengthStr.charAt(i);
                bt = b;
                result.add(bt);
            }

            // Serialize terminator
            b = (byte) '\r';
            bt = b;
            result.add(bt);

            b = (byte) '\n';
            bt = b;
            result.add(bt);

        } else {
            // Serialize length of data
            int length = this.bulkStringList.size();
            String lengthStr = String.valueOf(length);

            for (int i = 0; i < lengthStr.length(); i++) {
                b = (byte) lengthStr.charAt(i);
                bt = b;
                result.add(bt);
            }

            // Serialize terminator
            b = (byte) '\r';
            bt = b;
            result.add(bt);

            b = (byte) '\n';
            bt = b;
            result.add(bt);

            // Serialize the bulk strings
            for (int i = 0; i < this.bulkStringList.size(); i++) {
                byte[] byteArr = this.bulkStringList.get(i).serialize();

                for (int j = 0; j < byteArr.length; j++) {
                    result.add(byteArr[j]);
                }
            }
        }

        // Place everything in a byte array
        int length = result.size();
        byte[] arrResult = new byte[length];

        for (int i = 0; i < result.size(); i++) {
            arrResult[i] = result.get(i).byteValue();
        }

        return arrResult;
    }
}

