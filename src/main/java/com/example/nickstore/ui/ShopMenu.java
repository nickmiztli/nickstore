package com.example.nickstore.ui;

import com.example.nickstore.economy.WalletBridge;
import com.example.nickstore.store.PurchaseResult;
import com.example.nickstore.store.StoreService;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Supplier;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.potion.PotionType;

public final class ShopMenu implements Listener {

    private static final int SIZE = 45;
    private static final int EMERALD_SLOT = 4;
    private static final int BALANCE_SLOT = 40;
    private static final int CLOSE_SLOT = 44;

    private final StoreService storeService;
    private final WalletBridge walletBridge;
    private final Map<Integer, Offer> offersBySlot = new HashMap<>();

    private record Offer(
            String displayName,
            int amount,
            long price,
            Supplier<ItemStack> displayIcon,
            Supplier<ItemStack> rewardFactory
    ) {}

    private static final class ShopHolder implements InventoryHolder {
        private Inventory inventory;

        @Override
        public Inventory getInventory() {
            return inventory;
        }
    }

    public ShopMenu(StoreService storeService, WalletBridge walletBridge) {
        this.storeService = storeService;
        this.walletBridge = walletBridge;
        registerOffers();
    }

    private void registerOffers() {
        // Fila 1 (slots 11..15)
        offersBySlot.put(11, new Offer(
                "Ojos de Araña", 5, 5L,
                () -> new ItemStack(Material.SPIDER_EYE, 1),
                () -> new ItemStack(Material.SPIDER_EYE, 5)
        ));
        offersBySlot.put(12, new Offer(
                "Vara de Blaze", 1, 60L,
                () -> new ItemStack(Material.BLAZE_ROD, 1),
                () -> new ItemStack(Material.BLAZE_ROD, 1)
        ));
        offersBySlot.put(13, new Offer(
                "Espada Magica De Nick", 1, 1000L,
                ShopMenu::createSpecialSword,
                ShopMenu::createSpecialSword
        ));
        offersBySlot.put(14, new Offer(
                "Perla de Ender", 1, 10L,
                () -> new ItemStack(Material.ENDER_PEARL, 1),
                () -> new ItemStack(Material.ENDER_PEARL, 1)
        ));
        offersBySlot.put(15, new Offer(
                "Poción de Regeneración II", 1, 50L,
                () -> createPotion(PotionType.STRONG_REGENERATION),
                () -> createPotion(PotionType.STRONG_REGENERATION)
        ));

        // Fila 2 (slots 20..24)
        offersBySlot.put(20, new Offer(
                "Poción de Fuerza II", 1, 50L,
                () -> createPotion(PotionType.STRONG_STRENGTH),
                () -> createPotion(PotionType.STRONG_STRENGTH)
        ));
        offersBySlot.put(21, new Offer(
                "Poción de Velocidad II", 1, 50L,
                () -> createPotion(PotionType.STRONG_SWIFTNESS),
                () -> createPotion(PotionType.STRONG_SWIFTNESS)
        ));
        offersBySlot.put(22, new Offer(
                "Manzana Dorada", 1, 100L,
                () -> new ItemStack(Material.GOLDEN_APPLE, 1),
                () -> new ItemStack(Material.GOLDEN_APPLE, 1)
        ));
        offersBySlot.put(23, new Offer(
                "Verrugas del Nether", 5, 100L,
                () -> new ItemStack(Material.NETHER_WART, 1),
                () -> new ItemStack(Material.NETHER_WART, 5)
        ));
        offersBySlot.put(24, new Offer(
                "Botellas de Cristal", 10, 10L,
                () -> new ItemStack(Material.GLASS_BOTTLE, 1),
                () -> new ItemStack(Material.GLASS_BOTTLE, 10)
        ));
    }

    public void open(Player player) {
        ShopHolder holder = new ShopHolder();
        Inventory inv = Bukkit.createInventory(holder, SIZE, buildStoreTitle());
        holder.inventory = inv;

        ItemStack filler = createGlassFiller();
        for (int i = 0; i < SIZE; i++) {
            inv.setItem(i, filler);
        }

        // Esmeralda superior con título
        inv.setItem(EMERALD_SLOT, createEmeraldHeader());

        // Los 10 ítems de muestra (siempre cantidad 1)
        for (Map.Entry<Integer, Offer> entry : offersBySlot.entrySet()) {
            inv.setItem(entry.getKey(), createDisplayItem(entry.getValue()));
        }

        // Saldo actual y botón de cerrar
        inv.setItem(BALANCE_SLOT, createBalanceItem(player.getUniqueId()));
        inv.setItem(CLOSE_SLOT, createCloseButton());

        player.openInventory(inv);
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (!(event.getInventory().getHolder() instanceof ShopHolder)) {
            return;
        }
        event.setCancelled(true);

        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }

        int slot = event.getRawSlot();
        if (slot < 0 || slot >= SIZE) {
            return;
        }

        if (slot == CLOSE_SLOT) {
            player.closeInventory();
            return;
        }

        Offer offer = offersBySlot.get(slot);
        if (offer == null) {
            return;
        }

        ItemStack reward = offer.rewardFactory().get();
        if (!hasRoomFor(player, reward)) {
            player.sendMessage(Component.text("No tienes espacio suficiente en tu inventario.", NamedTextColor.RED));
            return;
        }

        PurchaseResult result = storeService.beginPurchase(player.getUniqueId(), offer.price());
        if (result.status() != PurchaseResult.Status.OK) {
            String msg = (result.status() == PurchaseResult.Status.INSUFFICIENT_FUNDS)
                    ? "No tienes suficientes Pepitas Oscuras."
                    : "No se pudo completar la compra: " + result.status();
            player.sendMessage(Component.text(msg, NamedTextColor.RED));
            return;
        }

        Map<Integer, ItemStack> overflow = player.getInventory().addItem(reward);
        if (!overflow.isEmpty()) {
            storeService.refund(player.getUniqueId(), offer.price());
            player.sendMessage(Component.text("Inventario lleno; se reembolsaron tus pepitas.", NamedTextColor.YELLOW));
            return;
        }

        // Actualizar saldo en vivo dentro de la misma GUI
        event.getInventory().setItem(BALANCE_SLOT, createBalanceItem(player.getUniqueId()));

        player.sendMessage(
                Component.text("Compraste ", NamedTextColor.GREEN)
                        .append(Component.text(offer.displayName(), NamedTextColor.YELLOW, TextDecoration.BOLD))
                        .append(Component.text(" x" + offer.amount(), NamedTextColor.LIGHT_PURPLE, TextDecoration.BOLD))
                        .append(Component.text(" por " + offer.price() + " Pepitas.", NamedTextColor.GREEN))
        );
    }

    @EventHandler
    public void onDrag(InventoryDragEvent event) {
        if (event.getInventory().getHolder() instanceof ShopHolder) {
            event.setCancelled(true);
        }
    }

    private Component buildStoreTitle() {
        return Component.text("Tienda Magica ", NamedTextColor.DARK_PURPLE, TextDecoration.BOLD)

                .append(Component.text("de Nick", NamedTextColor.LIGHT_PURPLE, TextDecoration.BOLD)
                        );
    }

    private ItemStack createGlassFiller() {
        ItemStack pane = new ItemStack(Material.WHITE_STAINED_GLASS_PANE, 1);
        ItemMeta meta = pane.getItemMeta();
        if (meta != null) {
            meta.displayName(Component.empty());
            meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES);
            pane.setItemMeta(meta);
        }
        return pane;
    }

    private ItemStack createEmeraldHeader() {
        ItemStack emerald = new ItemStack(Material.EMERALD, 1);
        ItemMeta meta = emerald.getItemMeta();
        if (meta != null) {
            meta.displayName(buildStoreTitle());
            emerald.setItemMeta(meta);
        }
        return emerald;
    }

    private ItemStack createDisplayItem(Offer offer) {
        ItemStack item = offer.displayIcon().get();
        item.setAmount(1); // Nunca mostrar stack en la GUI

        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.displayName(
                    Component.text(offer.displayName(), NamedTextColor.YELLOW, TextDecoration.BOLD)
                            .decoration(TextDecoration.ITALIC, false)
            );
            meta.lore(List.of(
                    Component.text("Cantidad: x" + offer.amount(), NamedTextColor.LIGHT_PURPLE, TextDecoration.BOLD)
                            .decoration(TextDecoration.ITALIC, false),
                    Component.text("Precio: " + offer.price() + " Pepitas", NamedTextColor.GREEN, TextDecoration.BOLD)
                            .decoration(TextDecoration.ITALIC, false)
            ));
            item.setItemMeta(meta);
        }
        return item;
    }

    private ItemStack createBalanceItem(UUID playerId) {
        ItemStack nugget = new ItemStack(Material.GOLD_NUGGET, 1);
        ItemMeta meta = nugget.getItemMeta();
        if (meta != null) {
            String formatted = walletBridge.isAvailable()
                    ? walletBridge.format(walletBridge.getBalance(playerId))
                    : "0";

            Component title = Component.text("Saldo actual: ", NamedTextColor.DARK_PURPLE, TextDecoration.BOLD)
                    .decoration(TextDecoration.ITALIC, false)
                    .append(Component.text(formatted + " Pepitas", NamedTextColor.LIGHT_PURPLE, TextDecoration.BOLD)
                            .decoration(TextDecoration.ITALIC, false));

            meta.displayName(title);
            nugget.setItemMeta(meta);
        }
        return nugget;
    }

    private ItemStack createCloseButton() {
        ItemStack arrow = new ItemStack(Material.ARROW, 1);
        ItemMeta meta = arrow.getItemMeta();
        if (meta != null) {
            meta.displayName(
                    Component.text("Cerrar", NamedTextColor.RED, TextDecoration.BOLD)
                            .decoration(TextDecoration.ITALIC, false)
            );
            arrow.setItemMeta(meta);
        }
        return arrow;
    }

    private static ItemStack createPotion(PotionType type) {
        ItemStack potion = new ItemStack(Material.POTION, 1);
        ItemMeta rawMeta = potion.getItemMeta();
        if (rawMeta instanceof PotionMeta potionMeta) {
            potionMeta.setBasePotionType(type);
            potion.setItemMeta(potionMeta);
        }
        return potion;
    }

    private static ItemStack createSpecialSword() {
        ItemStack sword = new ItemStack(Material.DIAMOND_SWORD, 1);
        sword.addUnsafeEnchantment(Enchantment.SHARPNESS, 10);
        sword.addUnsafeEnchantment(Enchantment.FIRE_ASPECT, 2);
        sword.addUnsafeEnchantment(Enchantment.MENDING, 1);
        return sword;
    }

    private boolean hasRoomFor(Player player, ItemStack item) {
        int needed = item.getAmount();
        for (ItemStack slot : player.getInventory().getStorageContents()) {
            if (slot == null || slot.getType().isAir()) {
                return true;
            }
            if (slot.isSimilar(item) && slot.getAmount() < slot.getMaxStackSize()) {
                needed -= (slot.getMaxStackSize() - slot.getAmount());
                if (needed <= 0) {
                    return true;
                }
            }
        }
        return false;
    }
}
