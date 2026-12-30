package com.example.nickstore.economy;

import java.util.UUID;

public interface WalletBridge {
    boolean isAvailable();
    long getBalance(UUID playerId);
    boolean hasBalance(UUID playerId, long amount);
    boolean charge(UUID playerId, long amount);
    void deposit(UUID playerId, long amount);
    String format(long amount);
    void notifyPlayer(UUID playerId, String message);
}
