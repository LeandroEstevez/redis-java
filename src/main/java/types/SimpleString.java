package types;

import java.util.ArrayList;
import java.util.List;

public class SimpleString {

    public byte[] serialize(String data) {
        List<Byte> result = new ArrayList<>();
        byte b = '+';
        Byte bt = b;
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

        int length = result.size();
        byte[] arrResult = new byte[length];

        for (int i = 0; i < result.size(); i++) {
            arrResult[i] = result.get(i).byteValue();
        }

        return arrResult;
    }
}
