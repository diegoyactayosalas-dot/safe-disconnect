package com.example.safedisconnect.mixin;

import net.minecraft.client.gui.widget.ButtonWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Permite leer la accion original de un boton para poder ejecutarla despues de confirmar. */
@Mixin(ButtonWidget.class)
public interface ButtonWidgetAccessor {
    @Accessor("onPress")
    ButtonWidget.PressAction safedisconnect$getOnPress();
}
