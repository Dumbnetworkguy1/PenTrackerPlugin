package com.yourname.pentracker.service;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ShardTrackerService {

    private static final long ONE_HOUR_MS = 3_600_000L;
    private final Map<UUID, Double> balances = new HashMap<>();
    private final Map<UUID, Deque<Entry>> gainsByPlayer = new HashMap<>();

    public void setBalance(UUID uuid, double balance) {
        balances.put(uuid, Math.max(0, balance));
    }

    public double getBalance(UUID uuid) {
        return balances.getOrDefault(uuid, 0.0);
    }

    public void recordShardGain(UUID uuid, double amount) {
        if (amount <= 0) return;
        balances.put(uuid, getBalance(uuid) + amount);
        Deque<Entry> deque = gainsByPlayer.computeIfAbsent(uuid, k -> new ArrayDeque<>());
        deque.addLast(new Entry(System.currentTimeMillis(), amount));
        purgeOld(deque);
    }

    public double getHourlyTotal(UUID uuid) {
        Deque<Entry> deque = gainsByPlayer.computeIfAbsent(uuid, k -> new ArrayDeque<>());
        purgeOld(deque);
        double total = 0;
        for (Entry entry : deque) total += entry.amount();
        return total;
    }

    public void clear(UUID uuid) {
        gainsByPlayer.remove(uuid);
        balances.remove(uuid);
    }

    private void purgeOld(Deque<Entry> deque) {
        long cutoff = System.currentTimeMillis() - ONE_HOUR_MS;
        while (!deque.isEmpty() && deque.peekFirst().time() < cutoff) {
            deque.pollFirst();
        }
    }

    private record Entry(long time, double amount) {}
}
