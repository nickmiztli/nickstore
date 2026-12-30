package com.example.nickstore.store;

import com.example.nickstore.economy.WalletBridge;
import java.util.UUID;

public final class StoreService {

    private final WalletBridge wallet;

    public StoreService(WalletBridge wallet) {
        this.wallet = wallet;
    }

    public PurchaseResult beginPurchase(UUID playerId, long price) {
        if (wallet == null || !wallet.isAvailable()) {
            return PurchaseResult.fail(PurchaseResult.Status.WALLET_UNAVAILABLE);
        }
        if (price <= 0L) {
            return PurchaseResult.fail(PurchaseResult.Status.INVALID_ITEM);
        }
        if (!wallet.hasBalance(playerId, price)) {
            return PurchaseResult.fail(PurchaseResult.Status.INSUFFICIENT_FUNDS);
        }
        if (!wallet.charge(playerId, price)) {
            return PurchaseResult.fail(PurchaseResult.Status.INSUFFICIENT_FUNDS);
        }
        return PurchaseResult.ok(price);
    }

    public void refund(UUID playerId, long amount) {
        if (wallet != null && wallet.isAvailable() && amount > 0L) {
            wallet.deposit(playerId, amount);
        }
    }
}
