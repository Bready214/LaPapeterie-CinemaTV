package com.cinematv.client.gui;

import com.cinematv.block.BarRegisterBlockEntity;
import com.cinematv.compat.Eco;
import com.cinematv.drink.Drink;
import com.cinematv.network.ModNetwork;
import com.cinematv.network.ShopPacket;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;

/** Réglages de la caisse du bar : entreprise, prix de chaque verre et de chaque bouteille (vide ou 0 = pas à la carte). */
public class BarRegisterScreen extends Screen {
    private final Screen parent;
    private final BlockPos pos;
    private EditBox company;
    private final EditBox[] glass = new EditBox[BarRegisterBlockEntity.MENU.length], bottle = new EditBox[BarRegisterBlockEntity.MENU.length];
    private int top;

    public BarRegisterScreen(Screen parent, BlockPos pos) {
        super(Component.literal("Caisse du bar"));
        this.parent = parent;
        this.pos = pos;
    }

    private BarRegisterBlockEntity be() {
        return minecraft.level.getBlockEntity(pos) instanceof BarRegisterBlockEntity r ? r : null;
    }

    private EditBox box(int x, int y, int w, String hint, String value) {
        EditBox b = new EditBox(font, x, y, w, 16, Component.literal(hint));
        b.setMaxLength(10);
        b.setHint(Component.literal(hint));
        b.setValue(value);
        return addRenderableWidget(b);
    }

    @Override
    protected void init() {
        BarRegisterBlockEntity r = be();
        if (r == null) {
            onClose();
            return;
        }
        company = new EditBox(font, width / 2 - 100, 30, 200, 18, Component.literal("Nom de l'entreprise"));
        company.setMaxLength(32);
        company.setHint(Component.literal("Nom de l'entreprise"));
        company.setValue(r.company);
        addRenderableWidget(company);
        top = 66;
        int n = BarRegisterBlockEntity.MENU.length, half = (n + 1) / 2, colW = 210, x0 = width / 2 - colW;
        for (int i = 0; i < n; i++) {
            int x = x0 + (i / half) * colW, y = top + (i % half) * 19;
            glass[i] = box(x + 100, y, 48, "Verre", r.glass[i] > 0 ? Eco.edit(r.glass[i]) : "");
            bottle[i] = box(x + 152, y, 48, "Bout.", r.bottle[i] > 0 ? Eco.edit(r.bottle[i]) : "");
        }
        addRenderableWidget(Button.builder(Component.literal("Enregistrer"), b -> save()).bounds(width / 2 - 105, height - 26, 100, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Terminé"), b -> onClose()).bounds(width / 2 + 5, height - 26, 100, 20).build());
    }

    private void save() {
        CompoundTag t = new CompoundTag();
        t.putString("Company", company.getValue());
        for (int i = 0; i < BarRegisterBlockEntity.MENU.length; i++) {
            String id = BarRegisterBlockEntity.MENU[i].id;
            t.putLong("G_" + id, Math.max(0, Eco.parse(glass[i].getValue())));
            t.putLong("B_" + id, Math.max(0, Eco.parse(bottle[i].getValue())));
        }
        ModNetwork.CHANNEL.sendToServer(ShopPacket.settings(pos, t));
    }

    @Override
    public void onClose() {
        minecraft.setScreen(parent);
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        g.fill(0, 0, width, height, 0xCC000000);
        g.drawCenteredString(font, "CAISSE DU BAR · PRIX (€)", width / 2, 12, 0xFFFFD54F);
        int n = BarRegisterBlockEntity.MENU.length, half = (n + 1) / 2, colW = 210, x0 = width / 2 - colW;
        for (int c = 0; c < 2; c++) {
            g.drawString(font, "Verre", x0 + c * colW + 100, top - 11, 0xFFAAAAAA);
            g.drawString(font, "Bouteille", x0 + c * colW + 152, top - 11, 0xFFAAAAAA);
        }
        for (int i = 0; i < n; i++) {
            Drink d = BarRegisterBlockEntity.MENU[i];
            int x = x0 + (i / half) * colW, y = top + (i % half) * 19;
            g.drawString(font, ShopScreen.Clip.fit(font, d.name + (d.alcohol ? " " + d.degree + "°" : ""), 95), x, y + 4, 0xFFFFFFFF);
        }
        g.drawCenteredString(font, "Case vide = pas à la carte · un verre servi = 2 doses d'alcool ou 4 de diluant", width / 2, height - 40, 0xFF667788);
        super.render(g, mx, my, pt);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
