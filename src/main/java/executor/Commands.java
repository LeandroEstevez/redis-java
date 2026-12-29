package executor;

import types.BulkString;
import types.SimpleString;
import utils.ByteArrayKey;
import utils.RespResult;

import java.net.Socket;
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
        BulkString key = input.get(0);
        BulkString value = input.get(1);

        RespResult simpleString = new SimpleString("OK");

        ByteArrayKey map_key = new ByteArrayKey(key.getRawArr());
        Store.store.put(map_key, value.getRawArr());

        return simpleString;
    }

    public static RespResult get(List<BulkString> input) {
        BulkString key = input.get(0);
        ByteArrayKey map_key = new ByteArrayKey(key.getRawArr());
        RespResult bulkString;

        if (Store.store.containsKey(map_key)) {
            byte[] value = Store.store.get(map_key);
            bulkString = new BulkString(value);
        } else {
            bulkString = new BulkString(null);
        }

        return bulkString;
    }

}
