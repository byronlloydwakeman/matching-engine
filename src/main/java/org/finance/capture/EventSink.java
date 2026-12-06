package org.finance.capture;

import java.util.List;

public interface EventSink {
    void accept(Event event);

    List<Event> getEvents();

    // CREATE ORDER
    // After being processed by the order book
    void acceptQueueToProcessedTimeCreateOrder(long enqueueNanos);

    List<Long> getQueueToProcessedTimesCreateOrder();

    // Before being processed by the order book
    void acceptQueueToOrderBookTimeCreateOrder(long timeNanos);

    List<Long> getQueueToOrderBookTimesCreateOrder();

    // CANCEL ORDER
    // After being processed by the order book
    void acceptQueueToProcessedTimeCancelOrder(long enqueueNanos);

    List<Long> getQueueToProcessedTimesCancelOrder();

    // Before being processed by the order book
    void acceptQueueToOrderBookTimeCancelOrder(long timeNanos);

    List<Long> getQueueToOrderBookTimesCancelOrder();

    void addQueueThroughput(int size);
    List<Integer> getQueueThroughputs();
    void increaseNumberOfOrdersProducedBy(int increment);
}
