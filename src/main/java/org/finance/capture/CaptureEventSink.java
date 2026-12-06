package org.finance.capture;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public class CaptureEventSink implements EventSink {
    // Keeps insertion order
    private final LinkedList<Event> events = new LinkedList<>();

    private final List<Long> queueToProcessedTimeForCreateOrders = new ArrayList<>();
    private final List<Long> queueToOrderBookTimeForCreateOrders = new ArrayList<>();

    private final List<Long> queueToProcessedTimeForCancelOrders = new ArrayList<>();
    private final List<Long> queueToOrderBookTimeForCancelOrders = new ArrayList<>();

    // Currently per second
    private final List<Integer> queueSizePerTimestamp = new ArrayList<>();
    private final AtomicInteger numberOfOrdersProduced = new AtomicInteger();

    @Override
    public void accept(Event event) {
        events.add(event);
    }

    @Override
    public List<Event> getEvents() {
        return events;
    }

    @Override
    public void acceptQueueToProcessedTimeCreateOrder(long enqueueNanos) {
        queueToProcessedTimeForCreateOrders.add(enqueueNanos);
    }

    @Override
    public void acceptQueueToProcessedTimeCancelOrder(long enqueueNanos) {
        queueToProcessedTimeForCancelOrders.add(enqueueNanos);
    }

    @Override
    public List<Long> getQueueToProcessedTimesCancelOrder() {
        return queueToProcessedTimeForCancelOrders;
    }

    @Override
    public void acceptQueueToOrderBookTimeCancelOrder(long timeNanos) {
        queueToOrderBookTimeForCancelOrders.add(timeNanos);
    }

    @Override
    public List<Long> getQueueToOrderBookTimesCancelOrder() {
        return queueToOrderBookTimeForCancelOrders;
    }

    @Override
    public List<Long> getQueueToProcessedTimesCreateOrder() {
        return queueToProcessedTimeForCreateOrders;
    }

    @Override
    public void acceptQueueToOrderBookTimeCreateOrder(long timeNanos) {
        queueToOrderBookTimeForCreateOrders.add(timeNanos);
    }

    @Override
    public List<Long> getQueueToOrderBookTimesCreateOrder() {
        return queueToOrderBookTimeForCreateOrders;
    }

    @Override
    public void addQueueThroughput(int size) {
        queueSizePerTimestamp.add(size);
    }

    @Override
    public List<Integer> getQueueThroughputs() {
        return queueSizePerTimestamp;
    }

    @Override
    public void increaseNumberOfOrdersProducedBy(int increment) {
        numberOfOrdersProduced.addAndGet(increment);
    }
}
