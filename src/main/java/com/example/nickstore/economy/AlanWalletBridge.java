    package com.example.nickstore.economy;


    import com.alanstouch.AlansTouchPlugin;
    import com.alanstouch.economy.PepitaWallet;

    import java.util.Objects;
    import java.util.UUID;

    public final class AlanWalletBridge implements WalletBridge {
        private final PepitaWallet wallet;

        public AlanWalletBridge() {
            AlansTouchPlugin plugin = AlansTouchPlugin.getInstance();
            this.wallet = (plugin != null) ? plugin.getPepitaWallet() : null;
        }

        @Override
        public boolean isAvailable() {
            return wallet  != null;
        }

        @Override
        public long getBalance(UUID playerId) {
            requireReady();
            return wallet.get(Objects.requireNonNull(playerId));
        }

        @Override
        public boolean hasBalance(UUID playerId, long amount) {
            requireReady();
            validatePositive(amount);
            return wallet.has(playerId, amount);
        }

        @Override
        public boolean charge(UUID playerId, long amount) {
            requireReady();
            validatePositive(amount);
            return wallet.tryRemove(playerId, amount);
        }

        @Override
        public void deposit(UUID playerId, long amount) {
            requireReady();
            validatePositive(amount);
            wallet.add(playerId, amount);
        }

        @Override
        public String format(long amount) {
            return PepitaWallet.format(amount);
        }

        @Override
        public void notifyPlayer(UUID playerId, String message) {
            if (wallet != null && playerId != null && message != null) {
                wallet.queueMessage(playerId, message);
            }
        }
        private void requireReady(){
            if(wallet == null) {
                throw new IllegalStateException("PepitaWallet De AlansTouch No disponible");
            }
        }
        private void validatePositive(long amount) {
            if (amount <= 0L ) {
                throw new IllegalArgumentException("El monto debe ser mayor que 0;" + amount);
            }
        }
    }