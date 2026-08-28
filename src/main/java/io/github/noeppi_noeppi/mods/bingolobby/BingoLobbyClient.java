package io.github.noeppi_noeppi.mods.bingolobby;

import io.github.noeppi_noeppi.mods.bingolobby.render.RenderOverlay;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

@OnlyIn(Dist.CLIENT)
public final class BingoLobbyClient {

    private BingoLobbyClient() {
    }

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(BingoLobbyClient::registerGuiLayers);
    }

    private static void registerGuiLayers(RegisterGuiLayersEvent event) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath("bingolobby", "lobby");
        event.registerAbove(VanillaGuiLayers.CHAT, id, RenderOverlay.INSTANCE::render);
    }
}
