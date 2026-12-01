package com.cinematv.client;

import com.cinematv.item.MicrophoneItem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

/**
 * Animations du micro : clic droit maintenu = micro à la bouche ; clic gauche maintenu = bras tendu vers la foule
 * (vue extérieure et première personne).
 */
public final class MicClient {

    /** Bras tendu vers l'avant, main sous le menton : la grille du micro arrive devant la bouche. */
    public static final HumanoidModel.ArmPose MIC_POSE = HumanoidModel.ArmPose.create("CINEMATV_MIC", false,
            (model, entity, arm) -> {
                if (arm == HumanoidArm.RIGHT) {
                    model.rightArm.xRot = model.head.xRot * 0.6f - 1.45f;
                    model.rightArm.yRot = model.head.yRot - 0.55f;
                    model.rightArm.zRot = 0.1f;
                } else {
                    model.leftArm.xRot = model.head.xRot * 0.6f - 1.45f;
                    model.leftArm.yRot = model.head.yRot + 0.55f;
                    model.leftArm.zRot = -0.1f;
                }
            });

    /** Bras tendu haut vers la foule, micro pointé vers elle. */
    public static final HumanoidModel.ArmPose CROWD_POSE = HumanoidModel.ArmPose.create("CINEMATV_MIC_CROWD", false,
            (model, entity, arm) -> {
                if (arm == HumanoidArm.RIGHT) {
                    model.rightArm.xRot = model.head.xRot - 1.9f;
                    model.rightArm.yRot = model.head.yRot - 0.15f;
                    model.rightArm.zRot = 0f;
                } else {
                    model.leftArm.xRot = model.head.xRot - 1.9f;
                    model.leftArm.yRot = model.head.yRot + 0.15f;
                    model.leftArm.zRot = 0f;
                }
            });

    public static final IClientItemExtensions EXTENSIONS = new IClientItemExtensions() {
        @Override
        public HumanoidModel.ArmPose getArmPose(LivingEntity entity, InteractionHand hand, ItemStack stack) {
            if (MicrophoneItem.talking(entity) && entity.getUsedItemHand() == hand) return MIC_POSE;
            if (MicrophoneItem.crowd(entity) && hand == InteractionHand.MAIN_HAND) return CROWD_POSE;
            return null;
        }

        @Override
        public boolean applyForgeHandTransform(PoseStack pose, LocalPlayer player, HumanoidArm arm, ItemStack stack,
                                               float partialTick, float equipProcess, float swingProcess) {
            int side = arm == HumanoidArm.RIGHT ? 1 : -1;
            if (MicrophoneItem.talking(player)) {
                // Micro sous le menton, grille tournée vers la bouche (vers la caméra), manche qui part vers le bas
                float t = Math.min(1f, (player.getTicksUsingItem() + partialTick) / 4f);
                pose.translate(side * (0.56f - 0.5f * t), -0.52f - 0.08f * t, -0.72f + 0.3f * t);
                pose.mulPose(Axis.XP.rotationDegrees(70 * t));
                pose.mulPose(Axis.ZP.rotationDegrees(-side * 8 * t));
                return true;
            }
            if (MicrophoneItem.crowd(player) && player.getMainHandItem() == stack) {
                // Bras tendu : le micro s'éloigne et pointe vers la foule
                float t = Math.min(1f, (CROWD_TICKS + partialTick) / 4f);
                pose.translate(side * (0.56f - 0.2f * t), -0.52f + 0.25f * t, -0.72f - 0.35f * t);
                pose.mulPose(Axis.XP.rotationDegrees(-55 * t));
                return true;
            }
            return false;
        }
    };

    /** Ticks depuis le début du geste "vers la foule" (pour l'animation en première personne). */
    static int CROWD_TICKS;

    /** Appelé à chaque tick client : clic gauche maintenu avec le micro en main = micro tendu vers la foule. */
    public static void tick() {
        Minecraft mc = Minecraft.getInstance();
        var p = mc.player;
        if (p == null) return;
        boolean want = mc.screen == null && p.getMainHandItem().getItem() instanceof MicrophoneItem
                && mc.options.keyAttack.isDown() && !p.isUsingItem();
        boolean now = MicrophoneItem.CROWD.contains(p.getUUID());
        CROWD_TICKS = want ? CROWD_TICKS + 1 : 0;
        if (want != now) {
            if (want) MicrophoneItem.CROWD.add(p.getUUID());
            else MicrophoneItem.CROWD.remove(p.getUUID());
            com.cinematv.network.ModNetwork.CHANNEL.sendToServer(new com.cinematv.network.MicCrowdPacket(p.getUUID(), want));
        }
    }

    private MicClient() {}
}
