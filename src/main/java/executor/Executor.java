package executor;

import types.BulkString;
import types.RespArray;
import utils.RespResult;

import java.util.*;
import java.util.function.Function;

public class Executor {

    private RespArray respArray;
    Map<String, Function<List<BulkString>, RespResult>> commandFunctions = new HashMap<>();

    public Executor(RespArray respArray) {
        this.respArray = respArray;
        this.populateCommandSet();
    }

    public Executor() {
        this.populateCommandSet();
    }

    public RespResult execute() {
        List<BulkString> respArr = this.respArray.getBulkStringList();
        String commandStr;

        BulkString bulkString = respArr.get(0);
        String asciiValue = bulkString.getStringValue();
        String upperAsciiValue = asciiValue.toUpperCase(Locale.ROOT);
        commandStr = upperAsciiValue;
        List<BulkString> args = respArr.subList(1, respArr.size());

        if (commandStr.equals("PING")) {
            return this.commandFunctions.get(commandStr).apply(null);
        } else {
            return this.commandFunctions.get(commandStr).apply(args);
        }
    }

    public void setRespArray(RespArray respArray) {
        this.respArray = respArray;
    }

    private void populateCommandSet() {
        this.commandFunctions.put("PING", input -> {
            return Commands.ping();
        });
        this.commandFunctions.put("ECHO", input -> {
            return Commands.echo(input);
        });
        this.commandFunctions.put("SET", (input) -> {
            return Commands.set(input);
        });
        this.commandFunctions.put("GET", (input) -> {
            return Commands.get(input);
        });
        this.commandFunctions.put("RPUSH", (input) -> {
            return Commands.rpush(input);
        });
        this.commandFunctions.put("LRANGE", (input) -> {
            return Commands.lrange(input);
        });
    }
}
