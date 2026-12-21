package gg.keffzye.client.mixin;

import gg.keffzye.client.ModuleRegistry;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.BlockQuadOutput;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ModelBlockRenderer.class)
public abstract class XrayBlockRenderMixin {
    @Inject(method = "tesselateBlock", at = @At("HEAD"), cancellable = true)
    private void keffzye$hideNonOreBlocks(
        BlockQuadOutput output, float x, float y, float z,
        BlockAndTintGetter level, BlockPos pos, BlockState state,
        BlockStateModel model, long seed, CallbackInfo ci
    ) {
        if (!ModuleRegistry.enabled("xray")) return;
        if (state.is(BlockTags.ORES) || state.is(Blocks.BEDROCK) || state.is(Blocks.ANCIENT_DEBRIS)) return;
        ci.cancel();
    }

    @Inject(method = "shouldRenderFace", at = @At("HEAD"), cancellable = true)
    private void keffzye$showOreFaces(
        BlockAndTintGetter level, BlockState state,
        Direction direction, BlockPos neighborPos,
        CallbackInfoReturnable<Boolean> cir
    ) {
        if (ModuleRegistry.enabled("xray")
            && (state.is(BlockTags.ORES) || state.is(Blocks.ANCIENT_DEBRIS))) {
            cir.setReturnValue(true);
        }
    }
}
