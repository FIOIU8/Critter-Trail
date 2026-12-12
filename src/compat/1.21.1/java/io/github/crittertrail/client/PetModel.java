package io.github.crittertrail.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import io.github.crittertrail.PetSpecies;
import io.github.crittertrail.TrailPet;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;

final class PetModel extends HierarchicalModel<TrailPet> {
    private final PetSpecies species;
    private final ModelPart root;
    private final PetPoses poses;
    private int tint = -1;

    PetModel(ModelPart root, PetSpecies species) {
        this.root = root;
        this.species = species;
        this.poses = new PetPoses(root, species);
    }

    @Override
    public ModelPart root() { return root; }

    @Override
    public void renderToBuffer(PoseStack pose, VertexConsumer vertices, int light, int overlay, int color) {
        super.renderToBuffer(pose, vertices, light, overlay, FastColor.ARGB32.multiply(color, tint));
    }

    @Override
    public void setupAnim(TrailPet pet, float stride, float amount, float age, float yaw, float pitch) {
        float frame = Mth.clamp(age - pet.tickCount, 0F, 1F);
        tint = species == PetSpecies.CHAMELEON ? pet.camouflageColor(frame) : -1;
        poses.apply(stride, amount, age, yaw, pitch, pet.isInSittingPose(), pet.playProgress(age - pet.tickCount),
                pet.snakeWarningProgress(frame), pet.snakeStrikeProgress(frame));
    }
}
