package com.cinematv.shop;

import com.cinematv.CinemaTV;
import com.cinematv.block.BarRegisterBlockEntity;
import com.cinematv.block.ShopBlockEntity;
import com.cinematv.block.TicketMachineBlockEntity;
import com.cinematv.compat.Cal;
import com.cinematv.compat.Eco;
import com.cinematv.drink.Drink;
import com.cinematv.drink.GlassContents;
import com.cinematv.drink.GlassItem;
import com.cinematv.item.TicketItem;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;

/** Achats côté serveur : tickets et abonnements au distributeur, verres et bouteilles à la caisse du bar. */
public final class Sales {
    private Sales() {}

    public static void buy(ServerPlayer p, ShopBlockEntity shop, int index, boolean card, String pin) {
        if (shop instanceof TicketMachineBlockEntity m) ticket(p, m, index, card, pin);
        else if (shop instanceof BarRegisterBlockEntity r) bar(p, r, index, card, pin);
    }

    private static boolean pay(ServerPlayer p, ShopBlockEntity shop, long price, boolean card, String pin, String label) {
        String err = Eco.pay(p, price, card, pin, shop.company() + " · " + label);
        if (err != null) {
            p.displayClientMessage(Component.literal("§c✖ " + err), true);
            p.level().playSound(null, shop.getBlockPos(), SoundEvents.NOTE_BLOCK_BASS.value(), SoundSource.BLOCKS, 1f, 0.5f);
            return false;
        }
        if (!p.getAbilities().instabuild) Eco.credit(shop.owner, shop.ownerName, price, label + " (" + p.getName().getString() + ")");
        p.level().playSound(null, shop.getBlockPos(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.BLOCKS, 0.6f, 1.6f);
        return true;
    }

    private static void give(ServerPlayer p, ItemStack s) {
        if (!p.addItem(s)) p.drop(s, false);
    }

    private static void ticket(ServerPlayer p, TicketMachineBlockEntity m, int i, boolean card, String pin) {
        if (i < 0 || i > 2 || !m.enabled[i]) return;
        if (!pay(p, m, m.price[i], card, pin, TicketMachineBlockEntity.NAMES[i])) return;
        long now = p.level().getDayTime(), until = now + m.days[i] * 24000L;
        ItemStack s;
        if (i == TicketMachineBlockEntity.SUB) {
            var sub = Subscriptions.get(p.server).create(p, m.owner, m.ownerName, m.company(), m.price[i], m.days[i], now);
            s = TicketItem.make(CinemaTV.SUB_CARD.get(), p.getName().getString(), m.company(), m.event, i, now, sub.paidUntil);
            s.getTag().putString("SubId", sub.id);
            s.getTag().putLong("Price", m.price[i]);
            s.getTag().putInt("Days", m.days[i]);
            p.displayClientMessage(Component.literal("§b💳 Abonné à " + m.company() + " : " + Eco.format(m.price[i]) + " prélevés automatiquement tous les "
                    + Cal.span(m.days[i]) + " sur ton compte. Accroupi + clic droit sur la carte pour résilier."), false);
        } else {
            s = TicketItem.make(CinemaTV.ENTRY_TICKET.get(), p.getName().getString(), m.company(), m.event, i, now, until);
        }
        give(p, s);
        p.level().playSound(null, m.getBlockPos(), SoundEvents.UI_CARTOGRAPHY_TABLE_TAKE_RESULT, SoundSource.BLOCKS, 1f, 1.2f);
        p.displayClientMessage(Component.literal("§aTicket imprimé le " + Cal.full(now) + " · valable jusqu'au " + Cal.full(until)), true);
    }

    private static void bar(ServerPlayer p, BarRegisterBlockEntity r, int i, boolean card, String pin) {
        int n = BarRegisterBlockEntity.MENU.length;
        int mix = i / 1000 - 1;
        i %= 1000;
        if (i < 0 || i >= 2 * n) return;
        boolean bottle = i >= n;
        Drink d = BarRegisterBlockEntity.MENU[i % n];
        long price = bottle ? r.bottle[i % n] : r.glass[i % n];
        if (price <= 0) return;
        String label = (bottle ? "Bouteille de " : d == Drink.CHAMPAGNE ? "Coupe de " : "Verre de ") + d.name;
        if (!pay(p, r, price, card, pin, label)) return;
        ItemStack s;
        if (bottle) s = new ItemStack(CinemaTV.BOTTLES.get(d).get());
        else {
            s = new ItemStack(d == Drink.CHAMPAGNE ? CinemaTV.FLUTE_ITEM.get() : CinemaTV.GLASS_ITEM.get());
            GlassContents c = new GlassContents();
            if (mix >= 0 && mix < BarRegisterBlockEntity.MIXERS.length && BarRegisterBlockEntity.mixable(d)) {
                c.doses.add(d);
                for (int k = 0; k < 3; k++) c.doses.add(BarRegisterBlockEntity.MIXERS[mix]);
                label += " · " + BarRegisterBlockEntity.MIXERS[mix].name;
            } else for (int k = 0; k < BarRegisterBlockEntity.doses(d); k++) c.doses.add(d);
            GlassItem.setContents(s, c);
        }
        give(p, s);
        p.displayClientMessage(Component.literal("§a" + label + " servi · " + Eco.format(price)), true);
    }
}
