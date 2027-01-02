package parser;

import types.RespArray;

import java.util.ArrayDeque;
import java.util.Deque;

public class RespParser {
    private Deque<Byte> queue;
    private boolean parsingInProgress = false;
    private RespArray respArray;

    public RespParser() {
        this.queue = new ArrayDeque<>(1024);
        this.respArray = new RespArray(true);
    }

    public boolean parse(byte[] buffer, int bytesRead) {
        // Fill the queue with new bytes
        this.appendToQueue(buffer, bytesRead);

        return this.respArray.parseArray(this.queue);
    }

    private void appendToQueue(byte[] buffer, int bytesRead) {
        for (int i = 0; i < bytesRead; i++) {
            this.queue.add(buffer[i]);
        }
    }

    public RespArray getRespArray() {
        return respArray;
    }
}
