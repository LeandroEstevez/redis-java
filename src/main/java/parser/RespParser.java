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
        this.respArray = new RespArray();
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

    public Deque<Byte> getQueue() {
        return queue;
    }

    public boolean isParsingInProgress() {
        return parsingInProgress;
    }

    public RespArray getRespArray() {
        return respArray;
    }

    public void setQueue(Deque<Byte> queue) {
        this.queue = queue;
    }

    public void setParsingInProgress(boolean parsingInProgress) {
        this.parsingInProgress = parsingInProgress;
    }

    public void setRespArray(RespArray respArray) {
        this.respArray = respArray;
    }
}
