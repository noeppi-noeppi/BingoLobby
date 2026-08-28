package io.github.noeppi_noeppi.mods.bingolobby.network;

import io.github.noeppi_noeppi.mods.bingolobby.Lobby;
import io.github.noeppi_noeppi.mods.bongo.network.BongoMessageType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.moddingx.libx.network.PacketHandler;

import java.util.Objects;

public record LobbyUpdateMessage(Lobby lobby, BongoMessageType messageType) implements CustomPacketPayload {

    public static final Type<LobbyUpdateMessage> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("bingolobby", "update"));
    public static final StreamCodec<RegistryFriendlyByteBuf, LobbyUpdateMessage> STREAM_CODEC = StreamCodec.of(
            LobbyUpdateMessage::encode, LobbyUpdateMessage::decode
    );

    public LobbyUpdateMessage(Lobby lobby) {
        this(lobby, BongoMessageType.GENERIC);
    }

    private static void encode(RegistryFriendlyByteBuf buffer, LobbyUpdateMessage message) {
        buffer.writeNbt(message.lobby.save(new CompoundTag(), buffer.registryAccess()));
        buffer.writeEnum(message.messageType);
    }

    private static LobbyUpdateMessage decode(RegistryFriendlyByteBuf buffer) {
        Lobby lobby = new Lobby();
        lobby.load(Objects.requireNonNull(buffer.readNbt()), buffer.registryAccess());
        return new LobbyUpdateMessage(lobby, buffer.readEnum(BongoMessageType.class));
    }

    @Override
    public Type<LobbyUpdateMessage> type() {
        return TYPE;
    }

    public static class Handler extends PacketHandler<LobbyUpdateMessage> {

        public Handler() {
            super(PacketFlow.CLIENTBOUND, STREAM_CODEC, TYPE);
        }

        @Override
        public void handle(LobbyUpdateMessage message, IPayloadContext context) {
            Lobby.updateClient(message.lobby, message.messageType);
        }
    }
}
