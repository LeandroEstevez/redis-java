package executor;

import types.BulkString;
import types.RespArray;

import java.util.*;
import java.util.function.Function;

public class Executor {

    private RespArray respArray;
    private Set<String> commandsKeywordSet = new HashSet<>(
            Set.of("PING", "ECHO", "GET", "SET")
    );
    Map<String, Function<String, String>> commandFunctions = new HashMap<>();

    public Executor(RespArray respArray) {
        this.respArray = respArray;
        this.commandFunctions.put("PING", input -> "PONG");
        this.commandFunctions.put("ECHO", input -> input);
    }

    public Executor() {
        this.commandFunctions.put("PING", input -> "PONG");
        this.commandFunctions.put("ECHO", input -> input);
    }

    public String[] execute() {
        String resultType;

        List<BulkString> respArr = this.respArray.getArr();
        String commandStr;
        String argument;

        BulkString bulkString = respArr.get(0);
        String asciiValue = bulkString.getStringValue();
        String upperAsciiValue = asciiValue.toUpperCase(Locale.ROOT);
        commandStr = upperAsciiValue;

        if (respArr.size() > 1) {
            bulkString = respArr.get(1);
            asciiValue = bulkString.getStringValue();
            argument = asciiValue;
            resultType = "$";
        } else {
            argument = "PONG";
            resultType = "+";
        }

        String result[] = {resultType, this.commandFunctions.get(commandStr).apply(argument)};

        return result;
    }

    public void setRespArray(RespArray respArray) {
        this.respArray = respArray;
    }
}
