package com.menu;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.Arrays;

public class PantallaMenu extends Screen {
    private Estado estado;
    private boolean crafteos;

    public PantallaMenu(Estado estado) {
        super(Component.literal("Menú"));
        this.estado = estado;
    }

    public void actualizar(Estado nuevo) {
        estado = nuevo;
        rebuildWidgets();
    }

    @Override
    protected void init() {
        int x = width / 2 - 150, y = height / 2 - 100;
        boton("Misiones", x, y, 148, () -> { crafteos = false; rebuildWidgets(); });
        boton("Crafteos", x + 152, y, 148, () -> { crafteos = true; rebuildWidgets(); });
        if (crafteos) return;
        for (int n = 0; n < 6; n++) {
            int numero = n;
            boolean hecha = Arrays.asList(estado.hechas().split(",")).contains(Misiones.clave(n, estado.dia()));
            Button b = boton(hecha ? "Hecha" : "Entregar", x + 232, fila(n), 68,
                    () -> ClientPlayNetworking.send(new Accion(numero)));
            b.active = !hecha;
        }
    }

    private Button boton(String texto, int x, int y, int ancho, Runnable accion) {
        return addRenderableWidget(Button.builder(Component.literal(texto), b -> accion.run())
                .bounds(x, y, ancho, 20).build());
    }

    private int fila(int n) {
        return height / 2 - 62 + n * 24 + (n >= 3 ? 14 : 0);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g) {
        int x = width / 2 - 150, y = height / 2 - 100;
        g.fill(x - 8, y - 8, x + 308, y + 200, 0xE0101018);
        super.extractRenderState(g);
        if (crafteos) {
            dibujarCandado(g);
            return;
        }
        g.centeredText(font, Component.literal("Diarias"), width / 2, fila(0) - 11, 0xFFFFD050);
        g.centeredText(font, Component.literal("Secundarias"), width / 2, fila(3) - 11, 0xFF60D0FF);
        for (int n = 0; n < 6; n++) {
            Misiones.Mision m = Misiones.get(n, estado.dia());
            g.item(new ItemStack(m.item()), x, fila(n) + 2);
            g.centeredText(font, Component.literal(m.texto() + "  (+" + m.premio() + ")"),
                    x + 126, fila(n) + 6, 0xFFFFFFFF);
        }
    }

    private void dibujarCandado(GuiGraphicsExtractor g) {
        int x = width / 2 - 60, y = height / 2 - 40;
        g.centeredText(font, Component.literal("Candado"), width / 2, y - 20, 0xFFFFD050);
        String[] receta = {" I ", "I I", "III"};
        for (int f = 0; f < 3; f++) {
            for (int c = 0; c < 3; c++) {
                g.fill(x + c * 20, y + f * 20, x + c * 20 + 18, y + f * 20 + 18, 0xFF555566);
                if (receta[f].charAt(c) == 'I') {
                    g.item(new ItemStack(Items.IRON_INGOT), x + c * 20 + 1, y + f * 20 + 1);
                }
            }
        }
        g.centeredText(font, Component.literal("->"), x + 76, y + 25, 0xFFFFFFFF);
        BuiltInRegistries.ITEM.getOptional(Identifier.fromNamespaceAndPath("candado", "candado"))
                .ifPresent(candado -> g.item(new ItemStack(candado), x + 96, y + 21));
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
