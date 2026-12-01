package com.cinematv.client;

import com.cinematv.item.MicrophoneItem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

/** Animation du micro : le bras ramène le micro devant la bouche (vue extérieure et première personne). */
public final class MicClient {

    /** Bras plié, main devant la bouche, qui suit la tête. */
    public static final HumanoidModel.ArmPose MIC_POSE = HumanoidModel.ArmPose.create("CINEMATV_MIC", false,
            (model, entity, arm) -> {
                if (arm == HumanoidArm.RIGHT) {
                    model.rightArm.xRot = model.head.xRot - 1.95f;
                    model.rightArm.yRot = model.head.yRot - 0.55f;
                    model.rightArm.zRot = 0.1f;
                } else {
                    model.leftArm.xRot = model.head.xRot - 1.95f;
                    model.leftArm.yRot = model.head.yRot + 0.55f;
                    model.leftArm.zRot = -0.1f;
                }
            });

    public static final IClientItemExtensions EXTENSIONS = new IClientItemExtensions() {
        @Override
        public HumanoidModel.ArmPose getArmPose(LivingEntity entity, InteractionHand hand, ItemStack stack) {
            return MicrophoneItem.talking(entity) && entity.getUsedItemHand() == hand ? MIC_POSE : null;
        }

        @Override
        public boolean applyForgeHandTransform(PoseStack pose, LocalPlayer player, HumanoidArm arm, ItemStack stack,
                                               float partialTick, float equipProcess, float swingProcess) {
            if (!MicrophoneItem.talking(player)) return false;
            int side = arm == HumanoidArm.RIGHT ? 1 : -1;
            // Micro remonté au centre, juste sous la caméra, tête tournée vers la bouche
            float t = Math.min(1f, (player.getTicksUsingItem() + partialTick) / 5f);
            pose.translate(side * (0.56f - 0.42f * t), -0.52f + 0.22f * t, -0.72f + 0.2f * t);
            pose.mulPose(Axis.XP.rotationDegrees(-25 * t));
            pose.mulPose(Axis.YP.rotationDegrees(side * 12 * t));
            return true;
        }
    };

    private MicClient() {}
}
