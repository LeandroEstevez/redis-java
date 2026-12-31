package executor;

import types.BulkString;
import types.RespInteger;
import types.SimpleString;
import utils.ByteArrayKey;
import utils.ByteArrayValue;
import utils.RespResult;

import java.util.ArrayList;
import java.util.List;

public class Commands {

    public static RespResult ping() {
        RespResult simpleString = new SimpleString("PONG");

        return simpleString;
    }

    public static RespResult echo(List<BulkString> input) {
        RespResult bulkString = input.get(0);

        return bulkString;
    }

    public static RespResult set(List<BulkString> input) {
        RespResult simpleString = new SimpleString("OK");
        BulkString key = input.get(0);
        BulkString value = input.get(1);
        BulkString expiry = null;

        if (input.size() > 3) {
            expiry = input.get(3);
        }

        ByteArrayKey map_key = new ByteArrayKey(key.getRawArr());
        ByteArrayValue map_value = new ByteArrayValue(value.getRawArr(), expiry);
        Store.set_store.put(map_key, map_value);

        return simpleString;
    }

    public static RespResult get(List<BulkString> input) {
        BulkString key = input.get(0);
        ByteArrayKey map_key = new ByteArrayKey(key.getRawArr());
        RespResult bulkString;

        if (Store.set_store.containsKey(map_key)) {
            ByteArrayValue value = Store.set_store.get(map_key);

            if (value.getExpire() && System.currentTimeMillis() >= value.getExpiresAt()) {
                bulkString = new BulkString(null);
            } else {
                bulkString = new BulkString(value.getData());
            }
        } else {
            bulkString = new BulkString(null);
        }

        return bulkString;
    }

    public static RespResult rpush(List<BulkString> input) {
        RespResult bulkString;
        ByteArrayValue map_value;
        BulkString bulkStringValue;

        BulkString key = input.get(0);
        ByteArrayKey map_key = new ByteArrayKey(key.getRawArr());
        List<ByteArrayValue> values = new ArrayList<>();

        for (int i = 1; i < input.size(); i++) {
            bulkStringValue = input.get(i);
            map_value = new ByteArrayValue(bulkStringValue.getRawArr(), null);
            values.add(map_value);
        }

        if (Store.list_store.containsKey(map_key)) {
            Store.list_store.get(map_key).addAll(values);
        } else {
            Store.list_store.put(map_key, values);
        }

        int listLength = Store.list_store.get(map_key).size();
        bulkString = new RespInteger(listLength);

        return bulkString;
    }

}
