package org.finance.capture;

import org.finance.command.Command;

import java.util.concurrent.BlockingQueue;

public class CaptureQueueThroughput implements Runnable {
    private final EventSink eventSink;
    private final BlockingQueue<Command> queue;
    private boolean running = true;

    public CaptureQueueThroughput(EventSink eventSink, BlockingQueue<Command> queue) {
        this.eventSink = eventSink;
        this.queue = queue;
    }

    public void setIsRunning(final boolean running) {
        this.running = running;
    }

    @Override
    public void run() {
        while (running) {
            try {
                eventSink.addQueueThroughput(queue.size());
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }
    }
}
