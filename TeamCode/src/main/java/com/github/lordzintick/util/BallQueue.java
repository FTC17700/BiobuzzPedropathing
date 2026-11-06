package com.github.lordzintick.util;

import java.util.ArrayList;
import java.util.Queue;

public class BallQueue {
    public final int capacity;
    private final ArrayList<BallQueueItem> queue;

    public BallQueue(int capacity) {
        this.capacity = capacity;
        this.queue = new ArrayList<>(capacity);
    }

    public boolean checkFull() {
        return queue.size() >= capacity;
    }

    public int getAmount() {
        return queue.size();
    }

    public int getPollen() {
        return Math.toIntExact(queue.stream().filter(i -> i.type == BallQueueItem.Type.POLLEN)
                .count());
    }

    public int getBlueNectar() {
        return Math.toIntExact(queue.stream().filter(i -> i.type == BallQueueItem.Type.NECTAR_BLUE)
                .count());
    }

    public int getRedNectar() {
        return Math.toIntExact(queue.stream().filter(i -> i.type == BallQueueItem.Type.NECTAR_RED)
                .count());
    }

    public void pushPollen() {
        if (checkFull()) return;

        queue.add(new BallQueueItem(BallQueueItem.Type.POLLEN));
    }

    public void pushNectar(boolean blue) {
        if (checkFull()) return;

        queue.add(new BallQueueItem(blue ? BallQueueItem.Type.NECTAR_BLUE : BallQueueItem.Type.NECTAR_RED));
    }

    public BallQueueItem pop() {
        return queue.remove(0);
    }
}
