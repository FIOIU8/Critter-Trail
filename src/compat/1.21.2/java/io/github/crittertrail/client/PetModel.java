package io.github.crittertrail.client;

import io.github.crittertrail.PetSpecies;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;

final class PetModel extends EntityModel<PetRenderer.State> {
    private final PetPoses poses;

    PetModel(ModelPart root, PetSpecies species) {
        super(root);
        this.poses = new PetPoses(root, species);
    }

    @Override
    public void setupAnim(PetRenderer.State state) {
        poses.apply(state.walkAnimationPos, state.walkAnimationSpeed, state.ageInTicks, state.yRot, state.xRot,
                state.sitting, state.play, state.warning, state.strike);
    }
}
