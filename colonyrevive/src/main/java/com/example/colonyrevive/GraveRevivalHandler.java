package com.example.colonyrevive;

import com.minecolonies.api.colony.ICitizenData;
import com.minecolonies.api.colony.IColony;
import com.minecolonies.api.colony.IColonyManager;
import com.minecolonies.api.colony.IGraveData;
import com.minecolonies.api.colony.permissions.Action;
import com.minecolonies.api.tileentities.AbstractTileEntityGrave;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

@EventBusSubscriber(modid = ColonyRevive.MOD_ID)
public final class GraveRevivalHandler {
    /** Itens aceitos: data/colonyrevive/tags/item/revival_items.json */
    private static final TagKey<Item> REVIVAL_ITEMS = TagKey.create(
            Registries.ITEM,
            ResourceLocation.fromNamespaceAndPath(ColonyRevive.MOD_ID, "revival_items"));

    private GraveRevivalHandler() {
    }

    @SubscribeEvent
    public static void onRightClickBlock(final PlayerInteractEvent.RightClickBlock event) {
        final ItemStack stack = event.getItemStack();
        if (event.getHand() != InteractionHand.MAIN_HAND || !stack.is(REVIVAL_ITEMS)) {
            return;
        }
        if (!(event.getLevel().getBlockEntity(event.getPos()) instanceof AbstractTileEntityGrave grave)) {
            return;
        }

        // Impede que o clique tambem abra o inventario do tumulo.
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);

        if (event.getLevel() instanceof ServerLevel level) {
            revive(level, event.getPos().immutable(), event.getEntity(), stack, grave);
        }
    }

    private static void revive(final ServerLevel level, final BlockPos pos, final Player player,
                               final ItemStack stack, final AbstractTileEntityGrave grave) {
        final IColony colony = IColonyManager.getInstance().getColonyByPosFromWorld(level, pos);
        if (colony == null || !colony.getGraveManager().getGraves().containsKey(pos)) {
            tell(player, "no_colony");
            return;
        }
        if (!colony.getPermissions().hasPermission(player, Action.ACCESS_HUTS)) {
            tell(player, "no_permission");
            return;
        }

        final IGraveData data = grave.getGraveData();
        if (data == null || data.getCitizenDataNBT() == null) {
            tell(player, "no_data");
            return;
        }

        final ICitizenData citizen;
        try {
            // true = gera um ID livre, como faz o coveiro do MineColonies.
            citizen = colony.getCitizenManager()
                    .resurrectCivilianData(data.getCitizenDataNBT().copy(), true, level, pos);
        } catch (final RuntimeException e) {
            ColonyRevive.LOGGER.error("Could not revive citizen from grave at {}", pos, e);
            tell(player, "failed");
            return;
        }

        // Esvazia e remove o tumulo para que o colono nao seja revivido duas vezes.
        // Ao ser removido, o proprio bloco derruba os itens guardados.
        grave.setGraveData(null);
        colony.getGraveManager().removeGrave(pos);
        level.removeBlock(pos, false);

        colony.getCitizenManager().updateCitizenMourn(citizen, false);
        stack.consume(1, player);

        level.sendParticles(ParticleTypes.TOTEM_OF_UNDYING,
                pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, 60, 0.4, 0.6, 0.4, 0.3);
        level.playSound(null, pos, SoundEvents.TOTEM_USE, SoundSource.PLAYERS, 1.0F, 1.0F);
        tell(player, "success", citizen.getName());
    }

    private static void tell(final Player player, final String key, final Object... args) {
        player.displayClientMessage(
                Component.translatable("message." + ColonyRevive.MOD_ID + "." + key, args), true);
    }
}
