package types;

import utils.RespResult;

import java.util.ArrayList;
import java.util.List;

public class RespInteger implements RespResult {
    private List<Byte> arr;
    private int integerValue;

    public RespInteger(int integerValue) {
        this.arr = new ArrayList<>();
        this.integerValue = integerValue;

        // Set type
        Byte bt = ':';
        this.arr.add(bt);

        // Set sign
        if (integerValue < 0) {
            bt = '-';
        } else {
            bt = '+';
        }
        this.arr.add(bt);

        // Set the data
        String integerStr = String.valueOf(integerValue);
        for (int i = 0; i < integerStr.length(); i++) {
            char c = integerStr.charAt(i);
            byte b = (byte) c;
            bt = b;

            this.arr.add(bt);
        }

        // Serialize final terminator
        byte b = (byte) '\r';
        bt = b;
        this.arr.add(bt);

        b = (byte) '\n';
        bt = b;
        this.arr.add(bt);

    }

    public List<Byte> getArr() {
        return arr;
    }

    public void setArr(List<Byte> arr) {
        this.arr = arr;
    }

    public int getIntegerValue() {
        return integerValue;
    }

    public void setIntegerValue(int integerValue) {
        this.integerValue = integerValue;
    }

    @Override
    public byte[] serialize() {
        int length = this.arr.size();
        byte[] arrResult = new byte[length];

        for (int i = 0; i < this.arr.size(); i++) {
            arrResult[i] = this.arr.get(i).byteValue();
        }

        return arrResult;
    }
}
