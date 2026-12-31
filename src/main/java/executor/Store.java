package executor;

import utils.ByteArrayKey;
import utils.ByteArrayValue;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Store {
    public static final Map<ByteArrayKey, ByteArrayValue> set_store = new HashMap<>();
    public static final Map<ByteArrayKey, List<ByteArrayValue>> list_store = new HashMap<>();
}
