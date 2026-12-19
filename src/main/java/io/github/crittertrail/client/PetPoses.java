package io.github.crittertrail.client;

import io.github.crittertrail.PetSpecies;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/** Pet poses shared between renderer APIs. All inputs are for the current render only. */
final class PetPoses {
    private static final String[] SIDES = {"l", "r"};
    private static final float JERBOA_STANCE = .60F;
    private static final float JERBOA_LEG_SEGMENT = 3F; // Matches the thigh and shin pivots in the mesh.
    private static final float JERBOA_ANKLE_Y = 23F;
    private final PetSpecies species;
    private final ModelPart root;
    private final ModelPart body;

    PetPoses(ModelPart root, PetSpecies species) {
        this.root = root;
        this.body = root.getChild("body");
        this.species = species;
    }

    void apply(float stride, float amount, float age, float yaw, float pitch, boolean sitting, float stage,
               float warningProgress, float strikeProgress) {
        root.getAllParts().forEach(ModelPart::resetPose);
        float play = Mth.sin(Mth.PI * stage);
        float bounce = Mth.sin(stage * Mth.TWO_PI * 2F) * play;
        float gait = sitting ? 0 : Math.min(amount, 1F);
        yaw = Math.clamp(yaw, -47F, 47F) * Mth.DEG_TO_RAD;
        pitch = Math.clamp(pitch, -25F, 25F) * Mth.DEG_TO_RAD;
        switch (species) {
            case CRAB -> crab(stride, gait, age, yaw, play, bounce, sitting);
            case DEER -> deer(stride, gait, age, yaw, pitch, play, bounce, sitting);
            case HAMSTER -> hamster(stride, gait, age, yaw, pitch, play, bounce, sitting);
            case CHAMELEON -> chameleon(stride, gait, age, yaw, pitch, play, bounce, sitting);
            case SNAKE -> snake(stride, gait, age, yaw, pitch, play, sitting,
                    Mth.sin(Mth.PI * warningProgress), Mth.sin(Mth.PI * strikeProgress));
            case KILNCREST_JERBOA -> jerboa(stride, gait, age, yaw, pitch, play, bounce, sitting);
            case RED_PANDA, DEWBACK_SHREW, FROSTCLAW_BADGER ->
                    newCompanion(stride, gait, age, yaw, pitch, play, bounce, sitting);
        }
    }

    private void newCompanion(float stride, float gait, float age, float yaw, float pitch, float play, float bounce, boolean sitting) {
        boolean shrew = species == PetSpecies.DEWBACK_SHREW;
        boolean badger = species == PetSpecies.FROSTCLAW_BADGER;
        float phase = stride * (shrew ? 1.35F : .83F);
        float hop = Math.max(0, Mth.cos(phase)) * gait;
        var head = body.getChild("head");
        var tail = body.getChild("tail");
        body.y += sitting ? 1.1F : -hop * .53F;
        body.y -= play * .4F + Math.abs(bounce) * .26F;
        body.xRot += sitting && species == PetSpecies.RED_PANDA ? -.16F : gait * Mth.sin(phase) * .035F;
        head.yRot += yaw * (shrew ? .86F : .72F);
        head.xRot += pitch + (badger ? play * .28F : -bounce * .23F);
        tail.yRot += Mth.sin(age * (shrew ? .22F : .12F)) * (.12F + .2F * gait + .2F * play);
        tail.xRot += sitting ? .19F : -.21F * hop;
        if (species == PetSpecies.RED_PANDA) tail.getChild("tail_tip").yRot += Mth.sin(age * .13F - .45F) * .22F;
        for (int side = 0; side < 2; side++) {
            String id = SIDES[side];
            float step = Mth.cos(phase + side * Mth.PI) * gait;
            var fore = body.getChild("fore_" + id);
            var hind = body.getChild("hind_" + id);
            head.getChild("ear_" + id).zRot += Mth.sin(age * .14F + side * 2) * .075F + bounce * .14F;
            fore.xRot += (sitting ? -.48F : step * (shrew ? .62F : .5F)) - play * (badger ? .35F : .19F);
            hind.xRot += sitting ? .68F : -step * .51F;
            if (badger) fore.xRot -= bounce * (side == 0 ? .7F : -.7F);
        }
    }

    private void jerboa(float stride, float gait, float age, float yaw, float pitch, float play, float bounce, boolean sitting) {
        float cycle = stride * .83F / Mth.TWO_PI;
        float phase = cycle * Mth.TWO_PI;
        body.y += sitting ? 1.6F : -.19F * Mth.cos(phase * 2) * gait;
        body.y -= .42F * play;
        body.x += .20F * Mth.sin(phase) * gait;
        var head = body.getChild("head");
        head.yRot += yaw * .78F;
        head.xRot += pitch + .05F * Mth.sin(phase * 2 - .4F) * gait - .24F * bounce;
        head.zRot += .05F * Mth.sin(phase - .35F) * gait;
        var tail = body.getChild("tail");
        tail.yRot += -.19F * Mth.sin(phase - .42F) * gait + .09F * Mth.sin(age * .11F);
        tail.xRot += sitting ? -.28F : -.13F * play;
        tail.getChild("tail_tip").yRot += -.16F * Mth.sin(phase - .9F) * gait + .16F * bounce;

        for (int side = 0; side < 2; side++) {
            String id = SIDES[side];
            float footCycle = Mth.frac(cycle + .5F * side);
            float foreSwing = Mth.cos(phase + side * Mth.PI) * gait;
            body.getChild("fore_" + id).xRot += foreSwing * .22F - (sitting ? .26F : 0) - .52F * play;
            head.getChild("ear_" + id).xRot += .075F * Mth.sin(phase * 2 - .6F) * gait + .25F * bounce;
            head.getChild("ear_" + id).zRot += .08F * Mth.sin(age * .15F + side * 2);
            var thigh = body.getChild("hind_" + id);
            poseJerboaFoot(thigh, id, footCycle, gait);
        }
    }

    private void poseJerboaFoot(ModelPart thigh, String side, float cycle, float gait) {
        float swing = Math.max(0, (cycle - JERBOA_STANCE) / (1 - JERBOA_STANCE));
        float lift = Mth.sin(Mth.PI * swing);
        float reach = cycle < JERBOA_STANCE ? -1F + 2F * cycle / JERBOA_STANCE
                : 1F - 2F * swing * swing * (3F - 2F * swing);
        float z = -.35F + reach * 1.65F * gait;
        float y = JERBOA_ANKLE_Y - body.y - thigh.y - 1.55F * gait * lift * lift;

        // Solve for the ankle in model space; on stance it stays at ground height even as the body bobs.
        float bend = 2F * (float)Math.acos(Math.clamp((float)Math.hypot(y, z) / (2F * JERBOA_LEG_SEGMENT), 0, 1));
        var shin = thigh.getChild("shin_" + side);
        thigh.xRot = (float)Math.atan2(z, y) - bend * .5F;
        shin.xRot = bend;
        shin.getChild("foot_" + side).xRot = -(thigh.xRot + shin.xRot) - .14F * gait * Mth.sin(Mth.TWO_PI * swing) * lift;
    }

    private void crab(float stride, float gait, float age, float yaw, float play, float bounce, boolean sitting) {
        body.y += sitting ? .8F : -Math.abs(Mth.sin(stride * .9F)) * gait * .55F;
        body.zRot += bounce * .14F;
        for (int side = 0; side < 2; side++) {
            String s = SIDES[side];
            int sign = 2 * side - 1;
            var arm = body.getChild("arm_" + s);
            arm.yRot += sign * (.05F * Mth.sin(age * .12F) + .48F * play);
            arm.xRot -= .45F * play + bounce * .28F;
            arm.getChild("claw_" + s).xRot -= bounce * .3F;
            body.getChild("eye_" + s).yRot += yaw * .75F;
            for (int i = 0; i < 4; i++) {
                var leg = body.getChild("leg_" + s + i);
                float step = stride * 1.05F + (i + side) * Mth.PI;
                leg.yRot += sign * Mth.cos(step) * gait * .52F;
                leg.zRot += sign * (Math.max(0, Mth.sin(step)) * gait * .45F - (sitting ? .15F : 0));
            }
        }
    }

    private void deer(float stride, float gait, float age, float yaw, float pitch, float play, float bounce, boolean sitting) {
        var neck = body.getChild("neck");
        var head = neck.getChild("head");
        neck.yRot += yaw * .30F;
        head.yRot += yaw * .70F;
        head.xRot += pitch + .28F * bounce;
        body.getChild("tail").yRot += Mth.sin(age * .16F) * (.12F + .65F * play);
        body.y += sitting ? 7.5F : -Math.abs(Mth.sin(stride * .62F)) * gait * .8F - play * 1.5F;
        for (int side = 0; side < 2; side++) {
            String s = SIDES[side];
            head.getChild("ear_" + s).yRot += Mth.sin(age * .10F + side) * .20F + bounce * .22F;
            float step = Mth.cos(stride * .70F + side * Mth.PI) * gait * .84F;
            var front = body.getChild("fore_" + s);
            var back = body.getChild("hind_" + s);
            front.xRot += sitting ? -1.24F : step - play * .35F;
            back.xRot += sitting ? .97F : -step + play * .3F;
            front.getChild("hoof_fore_" + s).xRot += sitting ? 1.56F : Math.max(0, step) * .34F;
            back.getChild("hoof_hind_" + s).xRot += sitting ? -1.2F : Math.max(0, -step) * .44F;
        }
    }

    private void chameleon(float stride, float gait, float age, float yaw, float pitch, float play, float bounce, boolean sitting) {
        var head = body.getChild("head");
        var tail = body.getChild("tail_base");
        head.yRot += yaw * .58F;
        head.xRot += pitch * .55F - play * .24F;
        body.y += sitting ? 1.15F : Mth.sin(stride * .85F) * gait * .35F - play * .55F;
        body.zRot += Mth.cos(stride * .83F) * gait * .075F + bounce * .09F;
        tail.yRot += Mth.sin(age * .095F) * (.12F + gait * .17F);
        tail.xRot += play * .28F;
        tail.getChild("tail_arc").yRot += Mth.sin(age * .095F - .6F) * .14F;
        for (int side = 0; side < 2; side++) {
            String s = SIDES[side];
            var eye = head.getChild("eye_" + s);
            eye.yRot += Mth.sin(age * .07F + side * 2.6F) * .32F + yaw * .4F;
            eye.xRot += Mth.cos(age * .06F + side) * .13F;
            float step = Mth.sin(stride * .88F + side * Mth.PI) * gait;
            var front = body.getChild("fore_" + s);
            var back = body.getChild("hind_" + s);
            front.xRot += step * .65F - play * .35F;
            back.xRot -= step * .62F;
            if (sitting) {
                float fold = side == 0 ? .24F : -.24F;
                front.zRot -= fold;
                back.zRot -= fold;
            }
        }
    }

    private void snake(float stride, float gait, float age, float yaw, float pitch, float play, boolean sitting, float warning, float strike) {
        var neck = body.getChild("neck");
        var head = neck.getChild("head");
        float sway = Mth.sin(stride * 1.1F);
        body.x += sway * gait * 1.05F;
        body.yRot += sway * gait * .16F;
        neck.xRot += (sitting ? -.23F : 0F) - .33F * warning + .39F * strike - play * .22F;
        neck.yRot += yaw * .34F - sway * gait * .22F;
        neck.z -= strike * 2.05F;
        head.xRot += pitch * .42F + .18F * warning - .32F * strike;
        head.yRot += yaw * .66F;
        head.getChild("jaw").xRot += .34F * warning + .66F * strike;
        ModelPart link = body;
        for (int i = 0; i < 7; i++) {
            link = link.getChild("link_" + i);
            if (sitting) link.yRot = i == 0 ? .65F : 1.08F;
            else link.yRot += Mth.sin(stride * 1.1F - i * .79F) * gait * (.52F + i * .028F);
            link.yRot += play * Mth.sin(age * .31F - i * .9F) * .20F;
        }
        link.xRot -= .26F * warning + play * .37F;
    }

    private void hamster(float stride, float gait, float age, float yaw, float pitch, float play, float bounce, boolean sitting) {
        var head = body.getChild("head");
        float scurry = Mth.sin(stride * 1.35F);
        body.y += sitting ? .35F : -Math.abs(scurry) * gait * .85F;
        body.y -= play * 1.8F;
        body.xRot += (sitting ? -.12F : scurry * gait * .08F) - play * .35F;
        head.yRot += yaw;
        head.xRot += pitch + Mth.sin(age * .28F) * .05F + .18F * play;
        for (int side = 0; side < 2; side++) {
            String s = SIDES[side];
            float step = Mth.cos(stride * 1.35F + side * Mth.PI) * gait;
            body.getChild("fore_" + s).xRot += step - play * .7F + bounce * .26F;
            body.getChild("hind_" + s).xRot -= step;
            head.getChild("ear_" + s).zRot += Mth.sin(age * .18F + side) * .045F + bounce * .22F;
            head.getChild("cheek_" + s).xScale = 1F + play * .18F;
        }
    }
}
