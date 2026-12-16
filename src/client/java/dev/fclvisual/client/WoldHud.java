package dev.fclvisual.client;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.phys.EntityHitResult;

public final class WoldHud {
    private WoldHud() {}

    public static void register() {
        HudElementRegistry.addLast(
                Identifier.fromNamespaceAndPath(FclVisualClient.MOD_ID, "wolf_hud"),
                (graphics, deltaTracker) -> {
                    Minecraft client = Minecraft.getInstance();
                    if (client.player == null || client.level == null || client.options.hideGui) return;
                    if (!WoldModules.interfaceHud && !WoldModules.armorHud && !WoldModules.potionHud) return;

                    int x = 8;
                    int y = 8;
                    if (WoldModules.interfaceHud) {
                        graphics.fill(x - 3, y - 3, x + 124, y + 43, 0x990D0D0D);
                        graphics.fill(x - 3, y - 3, x + 124, y - 2, 0xFF777777);
                        graphics.drawString(client.font, "WOLFDLC", x, y, 0xFFE0E0E0, false);
                        graphics.drawString(client.font,
                                "HP " + String.format(java.util.Locale.ROOT, "%.1f", client.player.getHealth()),
                                x, y + 12, 0xFFFFFFFF, false);
                        graphics.drawString(client.font,
                                "XYZ " + client.player.blockPosition().getX() + " "
                                        + client.player.blockPosition().getY() + " "
                                        + client.player.blockPosition().getZ(),
                                x, y + 24, 0xFFBDBDBD, false);
                    }

                    if (WoldModules.potionHud) {
                        int effects = client.player.getActiveEffects().size();
                        int top = WoldModules.interfaceHud ? y + 50 : y;
                        graphics.fill(x - 3, top - 3, x + 124, top + 17, 0x990D0D0D);
                        graphics.drawString(client.font, "EFFECTS " + effects, x, top + 3, 0xFFE0E0E0, false);
                    }

                    if (WoldModules.armorHud) {
                        int left = 8;
                        int top = client.getWindow().getGuiScaledHeight() - 38;
                        graphics.fill(left - 3, top - 3, left + 145, top + 30, 0x990D0D0D);
                        int index = 0;
                        for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
                            ItemStack stack = client.player.getItemBySlot(slot);
                            if (!stack.isEmpty()) {
                                int remaining = stack.isDamageableItem()
                                        ? stack.getMaxDamage() - stack.getDamageValue() : 0;
                                graphics.drawString(client.font,
                                        stack.getHoverName().getString() + " " + remaining,
                                        left, top + index * 10, 0xFFD0D0D0, false);
                                index++;
                            }
                        }
                        if (index == 0) graphics.drawString(client.font, "ARMOR: EMPTY", left, top + 5, 0xFFAAAAAA, false);
                    }

                    if (client.hitResult instanceof EntityHitResult hit
                            && hit.getEntity() instanceof LivingEntity target
                            && target != client.player && target.isAlive()) {
                        int right = client.getWindow().getGuiScaledWidth() - 118;
                        graphics.fill(right - 4, 8, right + 112, 30, 0x990D0D0D);
                        graphics.drawString(client.font, target.getName().getString(), right, 11, 0xFFE0E0E0, false);
                        graphics.drawString(client.font,
                                String.format(java.util.Locale.ROOT, "%.1f HP", target.getHealth()),
                                right, 20, 0xFFCCCCCC, false);
                    }
                }
        );
    }
}
