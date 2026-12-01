package com.cinematv.item;

import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/** Ticket d'entrée : nom du titulaire, nom de la soirée, date de fin de validité (incluse). */
public class TicketItem extends Item {
    public static final DateTimeFormatter FR = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public TicketItem(Properties props) {
        super(props);
    }

    public static ItemStack make(Item item, String holder, String event, LocalDate from, LocalDate until) {
        ItemStack s = new ItemStack(item);
        CompoundTag t = s.getOrCreateTag();
        t.putString("Holder", holder == null ? "" : holder);
        t.putString("Event", event == null ? "" : event);
        t.putString("From", from.toString());
        t.putString("Until", until.toString());
        return s;
    }

    public static LocalDate until(ItemStack s) {
        try {
            return s.hasTag() ? LocalDate.parse(s.getTag().getString("Until")) : null;
        } catch (Exception e) {
            return null;
        }
    }

    public static LocalDate from(ItemStack s) {
        try {
            return s.hasTag() && s.getTag().contains("From") ? LocalDate.parse(s.getTag().getString("From")) : null;
        } catch (Exception e) {
            return null;
        }
    }

    public static String holder(ItemStack s) {
        return s.hasTag() ? s.getTag().getString("Holder") : "";
    }

    public static String event(ItemStack s) {
        return s.hasTag() ? s.getTag().getString("Event") : "";
    }

    /** Valide aujourd'hui (date réelle du serveur). */
    public static boolean valid(ItemStack s, LocalDate today) {
        LocalDate u = until(s), f = from(s);
        return u != null && !today.isAfter(u) && (f == null || !today.isBefore(f));
    }

    @Override
    public Component getName(ItemStack s) {
        String ev = event(s);
        return Component.literal(ev.isEmpty() ? "Ticket d'entrée" : "Ticket · " + ev);
    }

    @Override
    public void appendHoverText(ItemStack s, Level level, List<Component> tip, TooltipFlag flag) {
        String h = holder(s);
        if (!h.isEmpty()) tip.add(Component.literal("Titulaire : " + h).withStyle(ChatFormatting.GRAY));
        LocalDate u = until(s), f = from(s);
        if (u == null) {
            tip.add(Component.literal("Ticket vierge").withStyle(ChatFormatting.DARK_GRAY));
            return;
        }
        String range = f != null && !f.equals(u) ? "Du " + f.format(FR) + " au " + u.format(FR) : "Valable le " + u.format(FR);
        boolean ok = valid(s, LocalDate.now());
        tip.add(Component.literal(range).withStyle(ok ? ChatFormatting.GREEN : ChatFormatting.RED));
        if (!ok) tip.add(Component.literal(LocalDate.now().isAfter(u) ? "Expiré" : "Pas encore valable").withStyle(ChatFormatting.RED));
    }

    @Override
    public boolean isFoil(ItemStack s) {
        return valid(s, LocalDate.now());
    }
}
