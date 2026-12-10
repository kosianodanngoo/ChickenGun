package io.github.kosianodangoo.chickengun.item;

import io.github.kosianodangoo.chickengun.ChickenGun;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrownEgg;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.jetbrains.annotations.NotNull;


@Mod.EventBusSubscriber(modid = ChickenGun.MODID)
public class ChickenGunItem extends Item {
    public ChickenGunItem(Properties p_41383_) {
        super(p_41383_);
    }

    @Override
    @NotNull
    public InteractionResultHolder<ItemStack> use(@NotNull Level level, @NotNull Player player, @NotNull InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public void onUseTick(@NotNull Level level, @NotNull LivingEntity entity, @NotNull ItemStack stack, int ticks) {
        level.playSound(null, entity.getX(), entity.getY(), entity.getZ(), SoundEvents.CHICKEN_EGG, SoundSource.PLAYERS, 0.5F, 0.4F / (level.getRandom().nextFloat() * 0.4F + 0.8F));
        if (!level.isClientSide) {
            for (int i = 0; i < 5; i++) {
                ThrownEgg thrownegg = new ThrownEgg(level, entity);
                thrownegg.shootFromRotation(entity, entity.getXRot(), entity.getYRot(), 0.0F, 1.5F, 15.0F);
                level.addFreshEntity(thrownegg);
            }
        }

        super.onUseTick(level, entity, stack, ticks);
    }

    @Override
    public int getUseDuration(@NotNull ItemStack stack) {
        return Integer.MAX_VALUE;
    }

    @SubscribeEvent
    public static void onInteractEntity(PlayerInteractEvent.EntityInteract event) {
        Entity entity = event.getTarget();
        Player player = event.getEntity();
        if (!entity.level().isClientSide && entity instanceof Chicken chicken && !chicken.isBaby() && player.isShiftKeyDown() && player.getMainHandItem().isEmpty()) {
            entity.discard();
            player.addItem(ChickenGun.CHICKEN_GUN.get().getDefaultInstance());
            event.setCancellationResult(InteractionResult.SUCCESS);
        }
    }
}
