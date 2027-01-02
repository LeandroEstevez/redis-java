package executor;

import types.BulkString;
import types.RespArray;
import types.RespInteger;
import types.SimpleString;
import utils.ByteArrayKey;
import utils.ByteArrayValue;
import utils.RespResult;

import java.util.ArrayList;
import java.util.List;

public class Commands {

    public static RespResult ping() {
        RespResult respResult = new SimpleString("PONG");

        return respResult;
    }

    public static RespResult echo(List<BulkString> input) {
        RespResult respResult = input.get(0);

        return respResult;
    }

    public static RespResult set(List<BulkString> input) {
        RespResult respResult = new SimpleString("OK");
        BulkString key = input.get(0);
        BulkString value = input.get(1);
        BulkString expiry = null;

        if (input.size() > 3) {
            expiry = input.get(3);
        }

        ByteArrayKey map_key = new ByteArrayKey(key.getRawByteArr());
        ByteArrayValue map_value = new ByteArrayValue(value.getRawByteArr(), expiry);
        Store.set_store.put(map_key, map_value);

        return respResult;
    }

    public static RespResult get(List<BulkString> input) {
        BulkString key = input.get(0);
        ByteArrayKey map_key = new ByteArrayKey(key.getRawByteArr());
        RespResult respResult;

        if (Store.set_store.containsKey(map_key)) {
            ByteArrayValue value = Store.set_store.get(map_key);

            if (value.getExpire() && System.currentTimeMillis() >= value.getExpiresAt()) {
                respResult = new BulkString(null);
            } else {
                respResult = new BulkString(value.getData());
            }
        } else {
            respResult = new BulkString(null);
        }

        return respResult;
    }

    public static RespResult rpush(List<BulkString> input) {
        RespResult respResult;
        ByteArrayValue map_value;
        BulkString bulkStringValue;

        BulkString key = input.get(0);
        ByteArrayKey map_key = new ByteArrayKey(key.getRawByteArr());
        List<ByteArrayValue> values = new ArrayList<>();

        for (int i = 1; i < input.size(); i++) {
            bulkStringValue = input.get(i);
            map_value = new ByteArrayValue(bulkStringValue.getRawByteArr(), null);
            values.add(map_value);
        }

        if (Store.list_store.containsKey(map_key)) {
            Store.list_store.get(map_key).addAll(values);
        } else {
            Store.list_store.put(map_key, values);
        }

        int listLength = Store.list_store.get(map_key).size();
        respResult = new RespInteger(listLength);

        return respResult;
    }

    public static RespResult lrange(List<BulkString> input) {
        RespArray respResult = new RespArray(false);

        // Get the key
        BulkString key = input.get(0);
        ByteArrayKey map_key = new ByteArrayKey(key.getRawByteArr());

        // Get the start and end
        BulkString startBulkString = input.get(1);
        BulkString endBulkString = input.get(2);

        // Convert the start and end bulk strings to integers
        int start = startBulkString.getIntegerValue();
        int end = endBulkString.getIntegerValue();

        // Check if list exist
        if (Store.list_store.containsKey(map_key) == false) {
            return respResult;
        }

        // Get the list and do index validation
        List<ByteArrayValue> list = Store.list_store.get(map_key);

        if (start >= list.size() || start > end) {
            return respResult;
        }

        if (end > list.size()) {
            end = list.size() - 1;
        }

        // Grab the range of elements
        for (int i = start; i <= end; i++) {
            ByteArrayValue listValue = list.get(i);
            BulkString bulkString = new BulkString(listValue.getData());
            System.out.println("Value: " + bulkString.getStringValue());
            respResult.addBulkString(bulkString);
        }

        System.out.println("RESP Array length: " + respResult.getBulkStringList().size());

        return respResult;
    }

}
