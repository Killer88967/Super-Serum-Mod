package com.superhero.superserummod.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.superhero.superserummod.SuperSerumMod;
import com.superhero.superserummod.block.HydraulicPressBlock;
import com.superhero.superserummod.block.entity.HydraulicPressBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.data.ModelData;

public class HydraulicPressRenderer
  implements BlockEntityRenderer<HydraulicPressBlockEntity>
{
  public static final ModelResourceLocation HEAD_MODEL =
    ModelResourceLocation.standalone(
      ResourceLocation.fromNamespaceAndPath(
        SuperSerumMod.MODID,
        "block/hydraulic_press_head"
      )
    );

  private static final float TRAVEL = 4f / 16f; // 4 pixels

  private final BlockRenderDispatcher blockRenderer;

  public HydraulicPressRenderer(BlockEntityRendererProvider.Context context) {
    this.blockRenderer = context.getBlockRenderDispatcher();
  }

  @Override
  public void render(
    HydraulicPressBlockEntity press,
    float partialTick,
    PoseStack poseStack,
    MultiBufferSource buffer,
    int packedLight,
    int packedOverlay
  ) {
    BakedModel head = Minecraft.getInstance()
      .getModelManager()
      .getModel(HEAD_MODEL);
    BlockState state = press.getBlockState();
    float facing = state.getValue(HydraulicPressBlock.FACING).toYRot();

    poseStack.pushPose();
    poseStack.translate(0.5, 0, 0.5);
    poseStack.mulPose(Axis.YP.rotationDegrees(180 - facing)); // same rotation the blockstate gives the base
    poseStack.translate(
      -0.5,
      -press.getPressAmount(partialTick) * TRAVEL,
      -0.5
    );

    blockRenderer
      .getModelRenderer()
      .renderModel(
        poseStack.last(),
        buffer.getBuffer(RenderType.cutout()),
        state,
        head,
        1f,
        1f,
        1f,
        packedLight,
        packedOverlay,
        ModelData.EMPTY,
        RenderType.cutout()
      );

    poseStack.popPose();
  }
}
