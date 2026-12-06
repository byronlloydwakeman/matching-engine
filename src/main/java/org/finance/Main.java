package org.finance;

import org.HdrHistogram.Histogram;
import org.finance.capture.CaptureEventSink;
import org.finance.capture.CaptureQueueThroughput;
import org.finance.capture.EventSink;
import org.finance.command.Command;
import org.finance.command.Shutdown;
import org.finance.ingestion.CommandFactory;
import org.finance.ingestion.MockOrderGenerator;

import java.util.Random;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicLong;

public class Main {
//    private static final Logger log = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) throws InterruptedException {
        // Generate mock orders

        // The matching engine takes these mock orders

        // The matching engine with the order book to match the orders

        // Blocking queue so that the matching engine can process the orders in a thread-safe manner
        EventSink eventSink = new CaptureEventSink();

        try {
            BlockingQueue<Command> queue = new ArrayBlockingQueue<>(147_483_647);
            final var captureQueueThroughput = new CaptureQueueThroughput(eventSink, queue);
            Thread throughputMonitoringThread = new Thread(captureQueueThroughput);
            throughputMonitoringThread.start();

            OrderBook book = new OrderBook();

            // A single thread for the matching engine
            Thread engineThread = new Thread(new MatchingEngine(queue, book, eventSink), "matching-engine");
            engineThread.start();

            AtomicLong idSource = new AtomicLong();

            // Create the threads that produce the data input
            ExecutorService producers = Executors.newFixedThreadPool(4);
            for (int i = 0; i < 4; i++) {
                CommandFactory cf = new CommandFactory(new Random(), idSource);
                producers.submit(new MockOrderGenerator(queue, 1_000_000L, cf, 10, eventSink));
            }

            producers.shutdown();
            final boolean hasProducedTimedOut = producers.awaitTermination(1, TimeUnit.MINUTES);
            queue.put(new Shutdown());       // after all producers are done
            captureQueueThroughput.setIsRunning(false);
            throughputMonitoringThread.join();
            engineThread.join();
        } catch (Throwable t) {
            throw new RuntimeException(t);
        }

        // Compile stats
        Histogram queueToProcessedHistogram = new Histogram(3_600_000_000L, 3);
        Histogram queueToOrderBookHistogram = new Histogram(3_600_000_000L, 3);

        // Compile metrics from event sink
        for (long enqueueTime : eventSink.getQueueToProcessedTimesCreateOrder()) {
            queueToProcessedHistogram.recordValue(enqueueTime);
        }

        for (long time : eventSink.getQueueToOrderBookTimesCreateOrder()) {
            queueToOrderBookHistogram.recordValue(time);
         }
    }
}