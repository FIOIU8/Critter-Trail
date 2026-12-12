package io.github.crittertrail.client;

import io.github.crittertrail.CritterTrail;
import io.github.crittertrail.PetSpecies;
import io.github.crittertrail.TrailPet;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.ResourceLocation;

final class PetRenderer extends MobRenderer<TrailPet, PetRenderer.State, PetModel> {
    private final PetSpecies species;
    private final ResourceLocation texture;

    PetRenderer(EntityRendererProvider.Context context, PetSpecies species) {
        super(context, new PetModel(context.bakeLayer(PetClient.layer(species)), species), species.shadow);
        this.species = species;
        texture = CritterTrail.id("textures/entity/" + species.id + ".png");
    }

    @Override
    public State createRenderState() { return new State(); }

    @Override
    public void extractRenderState(TrailPet pet, State state, float partialTick) {
        super.extractRenderState(pet, state, partialTick);
        // The renderer reuses this state; overwrite every custom field for each entity.
        state.sitting = pet.isInSittingPose();
        state.play = pet.playProgress(partialTick);
        state.warning = pet.snakeWarningProgress(partialTick);
        state.strike = pet.snakeStrikeProgress(partialTick);
        state.tint = species == PetSpecies.CHAMELEON ? pet.camouflageColor(partialTick) : -1;
    }

    @Override
    public ResourceLocation getTextureLocation(State state) { return texture; }

    @Override
    protected int getModelTint(State state) { return state.tint; }

    static final class State extends LivingEntityRenderState {
        boolean sitting;
        float play, warning, strike;
        int tint = -1;
    }
}
