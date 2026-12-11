package com.example.safedisconnect;

import com.example.safedisconnect.mixin.ButtonWidgetAccessor;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.gui.screen.ConfirmScreen;
import net.minecraft.client.gui.screen.GameMenuScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableTextContent;

import java.util.ArrayList;
import java.util.List;

/**
 * Mod de cliente (Fabric, Minecraft 1.21.11, mappings Yarn).
 * En el menu de pausa (Esc), al tocar Disconnect / Guardar y salir,
 * pide una confirmacion antes de salir.
 */
public class SafeDisconnectMod implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            if (!(screen instanceof GameMenuScreen)) return;

            // 1) Buscar los botones de salir
            List<ButtonWidget> targets = new ArrayList<>();
            for (ClickableWidget widget : Screens.getButtons(screen)) {
                if (!(widget instanceof ButtonWidget button)) continue;
                if (!(button.getMessage().getContent() instanceof TranslatableTextContent content)) continue;

                String key = content.getKey();
                // Multijugador: "menu.disconnect" / Un jugador: "menu.returnToMenu"
                if (key.equals("menu.disconnect") || key.equals("menu.returnToMenu")) {
                    targets.add(button);
                }
            }

            // 2) Poner encima un boton igual que pide confirmacion
            for (ButtonWidget original : targets) {
                ButtonWidget.PressAction realAction =
                        ((ButtonWidgetAccessor) original).safedisconnect$getOnPress();

                // Ocultar y desactivar el original para que no reciba clics
                original.visible = false;
                original.active = false;

                ButtonWidget confirmButton = ButtonWidget.builder(original.getMessage(), b ->
                        client.setScreen(new ConfirmScreen(
                                yes -> {
                                    if (yes) {
                                        realAction.onPress(original); // salir de verdad
                                    } else {
                                        client.setScreen(screen);     // volver al menu de pausa
                                    }
                                },
                                Text.literal("¿Seguro que quieres salir?"),
                                Text.literal("Se va a cerrar tu conexión."),
                                Text.literal("Sí, salir"),
                                Text.literal("No, volver")
                        ))
                ).dimensions(original.getX(), original.getY(), original.getWidth(), original.getHeight())
                 .build();

                Screens.getButtons(screen).add(confirmButton);
            }
        });
    }
}
