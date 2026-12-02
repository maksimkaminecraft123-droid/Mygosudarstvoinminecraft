package com.newstate.item;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

public class StateFlagItem extends Item {
    public StateFlagItem(Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity player, Hand hand) {
        ItemStack stack = player.getStackInHand(hand);
        if (world.isClient) {
            // Шаг 2: здесь будем открывать окно (название + флаг)
            player.sendMessage(Text.translatable("message.newstate.flag_second_click"), true);
        }
        return TypedActionResult.success(stack, world.isClient);
    }
}
