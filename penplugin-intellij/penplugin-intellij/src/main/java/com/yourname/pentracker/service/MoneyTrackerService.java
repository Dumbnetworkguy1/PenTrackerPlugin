package com.yourname.pentracker.service;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class MoneyTrackerService {

    private static final long ONE_HOUR_MS = 3_600_000L;
    private final Map<UUID, Deque<Entry>> sellsByPlayer = new HashMap<>();

    public void recordSell(UUID uuid, double amount) {
        if (amount <= 0) return;
        Deque<Entry> deque = sellsByPlayer.computeIfAbsent(uuid, k -> new ArrayDeque<>());
        deque.addLast(new Entry(System.currentTimeMillis(), amount));
        purgeOld(deque);
    }

    public double getHourlyTotal(UUID uuid) {
        Deque<Entry> deque = sellsByPlayer.computeIfAbsent(uuid, k -> new ArrayDeque<>());
        purgeOld(deque);
        double total = 0;
        for (Entry entry : deque) total += entry.amount();
        return total;
    }

    public int getSellCount(UUID uuid) {
        Deque<Entry> deque = sellsByPlayer.computeIfAbsent(uuid, k -> new ArrayDeque<>());
        purgeOld(deque);
        return deque.size();
    }

    public void clear(UUID uuid) {
        sellsByPlayer.remove(uuid);
    }

    private void purgeOld(Deque<Entry> deque) {
        long cutoff = System.currentTimeMillis() - ONE_HOUR_MS;
        while (!deque.isEmpty() && deque.peekFirst().time() < cutoff) {
            deque.pollFirst();
        }
    }

    private record Entry(long time, double amount) {}
}
