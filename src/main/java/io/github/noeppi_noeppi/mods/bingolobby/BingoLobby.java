package io.github.noeppi_noeppi.mods.bingolobby;

import io.github.noeppi_noeppi.mods.bingolobby.commands.LobbyCommands;
import io.github.noeppi_noeppi.mods.bingolobby.compat.SkyblockIntegration;
import io.github.noeppi_noeppi.mods.bingolobby.datagen.BingoLobbyBiomes;
import io.github.noeppi_noeppi.mods.bingolobby.datagen.BingoLobbyDimensionTypes;
import io.github.noeppi_noeppi.mods.bingolobby.datagen.BingoLobbyDimensions;
import io.github.noeppi_noeppi.mods.bingolobby.network.LobbyNetwork;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import org.moddingx.libx.datagen.DatagenSystem;
import org.moddingx.libx.mod.ModXRegistration;
import org.moddingx.libx.registration.RegistrationBuilder;

import javax.annotation.Nonnull;

@Mod("bingolobby")
public final class BingoLobby extends ModXRegistration {
    
    private static BingoLobby instance;
    private static LobbyNetwork network;
    
    public BingoLobby(IEventBus modEventBus) {
        instance = this;
        network = new LobbyNetwork(this);

        this.addRegistrationHandler(ModDimensions::init);

        if (FMLEnvironment.dist == Dist.CLIENT) {
            BingoLobbyClient.init(modEventBus);
        }
        
        NeoForge.EVENT_BUS.addListener(LobbyCommands::register);
        NeoForge.EVENT_BUS.register(new DestinationControlEvents());
        NeoForge.EVENT_BUS.register(new LobbyEvents());
        NeoForge.EVENT_BUS.register(new BongoEvents());
        NeoForge.EVENT_BUS.register(new EventListener());

        DatagenSystem.create(this, system -> {
            system.addRegistryProvider(BingoLobbyBiomes::new);
            system.addRegistryProvider(BingoLobbyDimensionTypes::new);
            system.addExtensionProvider(BingoLobbyDimensions::new);
        });
    }
    
    @Nonnull
    public static BingoLobby getInstance() {
        return instance;
    }

    public static LobbyNetwork getNetwork() {
        return network;
    }

    @Override
    protected void initRegistration(RegistrationBuilder builder) {
        //
    }

    @Override
    protected void setup(FMLCommonSetupEvent event) {
        if (ModList.get().isLoaded("skyblockbuilder")) {
            SkyblockIntegration.setup();
        }
    }

    @Override
    protected void clientSetup(FMLClientSetupEvent event) {
        // Client-only listeners are installed by BingoLobbyClient.
    }
}
