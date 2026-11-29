package com.buildervillager.network;

import com.buildervillager.entity.BuilderVillagerEntity;
import com.buildervillager.world.BuilderPlan;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class BuildStructurePacket {
    private final int entityId;
    private final BuilderPlan plan;

    public BuildStructurePacket(int entityId, BuilderPlan plan) {
        this.entityId = entityId;
        this.plan = plan;
    }

    public static void encode(BuildStructurePacket msg, FriendlyByteBuf buf) {
        buf.writeInt(msg.entityId);
        buf.writeEnum(msg.plan);
    }

    public static BuildStructurePacket decode(FriendlyByteBuf buf) {
        return new BuildStructurePacket(buf.readInt(), buf.readEnum(BuilderPlan.class));
    }

    public static void handle(BuildStructurePacket msg, Supplier<NetworkEvent.Context> ctx) {
        NetworkEvent.Context context = ctx.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player != null) {
                Entity entity = player.level().getEntity(msg.entityId);
                if (entity instanceof BuilderVillagerEntity builder) {
                    builder.executeBuild(player, msg.plan);
                }
            }
        });
        context.setPacketHandled(true);
    }
}
