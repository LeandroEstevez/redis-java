package types;

import utils.RespResult;

import java.util.ArrayList;
import java.util.List;

public class SimpleString implements RespResult {
    private String data;

    public SimpleString(String data) {
        this.data = data;
    }

    public SimpleString() {
    }

    @Override
    public byte[] serialize() {
        List<Byte> result = new ArrayList<>();
        byte b = '+';
        Byte bt = b;
        result.add(bt);

        for (int i = 0; i < this.data.length(); i++) {
            b = (byte) this.data.charAt(i);
            bt = b;
            result.add(bt);
        }

        b = (byte) '\r';
        bt = b;
        result.add(bt);

        b = (byte) '\n';
        bt = b;
        result.add(bt);

        int length = result.size();
        byte[] arrResult = new byte[length];

        for (int i = 0; i < result.size(); i++) {
            arrResult[i] = result.get(i).byteValue();
        }

        return arrResult;
    }

    public String getData() {
        return data;
    }

    public void setData(String data) {
        this.data = data;
    }
}
