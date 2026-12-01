package com.cinematv.client.gui;

import com.cinematv.block.TicketMachineBlockEntity;
import com.cinematv.network.ModNetwork;
import com.cinematv.network.TicketMachinePacket;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;

import java.time.LocalDate;

/** Réglages du distributeur de tickets (ouvert avec l'outil de réglage) et impression de tickets personnalisés. */
public class TicketMachineScreen extends Screen {
    private final BlockPos pos;
    private EditBox event, price, days, holder, from, until;

    public TicketMachineScreen(BlockPos pos) {
        super(Component.literal("Distributeur de tickets"));
        this.pos = pos;
    }

    private TicketMachineBlockEntity be() {
        return minecraft.level.getBlockEntity(pos) instanceof TicketMachineBlockEntity m ? m : null;
    }

    private EditBox box(int x, int y, int w, String hint, String value, int max) {
        EditBox b = new EditBox(font, x, y, w, 18, Component.literal(hint));
        b.setMaxLength(max);
        b.setHint(Component.literal(hint));
        b.setValue(value);
        return addRenderableWidget(b);
    }

    @Override
    protected void init() {
        TicketMachineBlockEntity m = be();
        if (m == null) {
            onClose();
            return;
        }
        int cx = width / 2, w = 240, x = cx - w / 2, y = 40;
        event = box(x, y, w, "Nom de la soirée (ex. : Soirée Mousse)", m.event, 32);
        y += 30;
        price = box(x, y, 115, "Prix (pépites d'or)", String.valueOf(m.price), 3);
        days = box(x + 125, y, 115, "Validité (jours)", String.valueOf(m.days), 3);
        y += 24;
        addRenderableWidget(Button.builder(Component.literal("Enregistrer les réglages"), b -> {
            ModNetwork.CHANNEL.sendToServer(new TicketMachinePacket(pos, 0, event.getValue(), parse(price, 5), parse(days, 1), "", "", ""));
            m.configure(event.getValue(), parse(price, 5), parse(days, 1));
        }).bounds(x, y, w, 20).build());
        y += 40;
        holder = box(x, y, w, "Titulaire du ticket (pseudo ou nom)", "", 32);
        y += 24;
        String today = LocalDate.now().toString();
        from = box(x, y, 115, "Du (AAAA-MM-JJ)", today, 10);
        until = box(x + 125, y, 115, "Au (AAAA-MM-JJ)", today, 10);
        y += 24;
        addRenderableWidget(Button.builder(Component.literal("Imprimer ce ticket (gratuit)"), b ->
                ModNetwork.CHANNEL.sendToServer(new TicketMachinePacket(pos, 1, event.getValue(), 0, 0,
                        holder.getValue(), from.getValue().trim(), until.getValue().trim()))).bounds(x, y, w, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Terminé"), b -> onClose()).bounds(cx - 50, height - 28, 100, 20).build());
    }

    private static int parse(EditBox b, int def) {
        try {
            return Integer.parseInt(b.getValue().trim());
        } catch (NumberFormatException e) {
            return def;
        }
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        g.fill(0, 0, width, height, 0xCC000000);
        g.drawCenteredString(font, "DISTRIBUTEUR DE TICKETS", width / 2, 14, 0xFFFFD54F);
        g.drawCenteredString(font, "Les joueurs paient en pépites d'or et reçoivent un ticket daté du jour", width / 2, 26, 0xFF888888);
        g.drawCenteredString(font, "Ticket personnalisé (pour le staff, les invités…)", width / 2, 122, 0xFFAAAAAA);
        super.render(g, mx, my, pt);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
