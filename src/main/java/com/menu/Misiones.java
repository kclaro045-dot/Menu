package com.menu;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import java.util.List;

/** Para cambiar las misiones, editá estas listas. */
public class Misiones {
    public record Mision(String texto, Item item, int cantidad, int premio) {}

    public static final List<Mision> DIARIAS = List.of(
            new Mision("Juntá 32 troncos de roble", Items.OAK_LOG, 32, 3),
            new Mision("Juntá 64 de piedra labrada", Items.COBBLESTONE, 64, 3),
            new Mision("Entregá 8 panes", Items.BREAD, 8, 4),
            new Mision("Entregá 16 carbones", Items.COAL, 16, 3),
            new Mision("Cosechá 24 de trigo", Items.WHEAT, 24, 4),
            new Mision("Fundí 8 lingotes de hierro", Items.IRON_INGOT, 8, 5));

    public static final List<Mision> SECUNDARIAS = List.of(
            new Mision("Conseguí 3 diamantes", Items.DIAMOND, 3, 15),
            new Mision("Entregá 10 lingotes de oro", Items.GOLD_INGOT, 10, 10),
            new Mision("Conseguí 4 perlas de ender", Items.ENDER_PEARL, 4, 20));

    /** Números 0-2: diarias. Números 3-5: secundarias. */
    public static Mision get(int n, int dia) {
        return n < 3 ? DIARIAS.get(Math.floorMod(dia + n, DIARIAS.size())) : SECUNDARIAS.get(n - 3);
    }

    public static String clave(int n, int dia) {
        return n < 3 ? "D" + dia + ":" + n : "S" + n;
    }
}
