package io.github.crittertrail.client;

import io.github.crittertrail.CritterTrail;
import io.github.crittertrail.PetSpecies;
import io.github.crittertrail.TrailPet;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

final class PetRenderer extends MobRenderer<TrailPet, PetModel> {
    private final ResourceLocation texture;

    PetRenderer(EntityRendererProvider.Context context, PetSpecies species) {
        super(context, new PetModel(context.bakeLayer(PetClient.layer(species)), species), species.shadow);
        texture = CritterTrail.id("textures/entity/" + species.id + ".png");
    }

    @Override
    public ResourceLocation getTextureLocation(TrailPet pet) { return texture; }
}
