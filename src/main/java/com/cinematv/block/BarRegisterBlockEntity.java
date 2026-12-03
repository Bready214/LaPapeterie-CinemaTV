package com.cinematv.block;

import com.cinematv.CinemaTV;
import com.cinematv.drink.Drink;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;

/** Caisse du bar : prix de chaque verre et de chaque bouteille (centimes, 0 = pas à la carte). */
public class BarRegisterBlockEntity extends ShopBlockEntity {
    public static final Drink[] MENU = Drink.values();
    public final long[] glass = new long[MENU.length], bottle = new long[MENU.length];

    public BarRegisterBlockEntity(BlockPos pos, BlockState state) {
        super(CinemaTV.BAR_REGISTER_BE.get(), pos, state);
        for (int i = 0; i < MENU.length; i++) {
            Drink d = MENU[i];
            glass[i] = d == Drink.BIERE ? 400 : d == Drink.CHAMPAGNE ? 1200 : d.alcohol ? 800 : 300;
            bottle[i] = d == Drink.BIERE ? 500 : d == Drink.CHAMPAGNE ? 8000 : d.alcohol ? 4000 : 400;
        }
    }

    /** Diluants proposés pour allonger un alcool fort. */
    public static final Drink[] MIXERS = {Drink.COLA, Drink.JUS_ORANGE, Drink.JUS_POMME, Drink.SODA_ORANGE, Drink.LIMONADE, Drink.GRENADINE};

    /** Alcool fort qu'on peut servir pur ou allongé. */
    public static boolean mixable(Drink d) {
        return d.alcohol && d != Drink.BIERE && d != Drink.CHAMPAGNE;
    }

    /** Nombre de doses d'un verre servi au comptoir. */
    public static int doses(Drink d) {
        return d.alcohol ? 2 : 4;
    }

    @Override
    protected void writeSettings(CompoundTag t) {
        for (int i = 0; i < MENU.length; i++) {
            t.putLong("G_" + MENU[i].id, glass[i]);
            t.putLong("B_" + MENU[i].id, bottle[i]);
        }
    }

    @Override
    protected void readSettings(CompoundTag t) {
        for (int i = 0; i < MENU.length; i++) {
            if (t.contains("G_" + MENU[i].id)) glass[i] = Math.max(0L, Math.min(100_000_000L, t.getLong("G_" + MENU[i].id)));
            if (t.contains("B_" + MENU[i].id)) bottle[i] = Math.max(0L, Math.min(100_000_000L, t.getLong("B_" + MENU[i].id)));
        }
    }
}
