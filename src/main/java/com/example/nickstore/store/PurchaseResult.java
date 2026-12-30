package com.example.nickstore.store;

import com.example.nickstore.economy.WalletBridge;
import java.util.UUID;

public final class PurchaseResult {
    public enum Status { OK, WALLET_UNAVAILABLE, INSUFFICIENT_FUNDS, INVALID_ITEM }

    private final Status status;
    private final long charged;

    private PurchaseResult(Status status, long charged) {
        this.status = status;
        this.charged = charged;
    }

    public static PurchaseResult ok(long charged) { return new PurchaseResult(Status.OK, charged); }
    public static PurchaseResult fail(Status status) { return new PurchaseResult(status, 0L); }

    public Status status() { return status; }
    public long charged() { return charged; }
}
