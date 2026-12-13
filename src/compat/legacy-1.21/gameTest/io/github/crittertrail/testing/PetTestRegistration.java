package io.github.crittertrail.testing;

import io.github.crittertrail.CritterTrail;
import io.github.crittertrail.PetCompat;
import java.util.List;
import net.minecraft.gametest.framework.GameTestGenerator;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestFunction;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.gametest.GameTestHolder;

@Mod("crittertrail_tests")
@GameTestHolder(CritterTrail.ID)
public final class PetTestRegistration {
    @GameTestGenerator
    public static List<TestFunction> tests() {
        return PetTestCases.ALL.stream().map(test -> new TestFunction("defaultBatch", test.id(),
                PetCompat.id("care_pen").toString(), test.timeout(), 0, true, test.run())).toList();
    }

    static void assertTrue(GameTestHelper test, boolean condition, String message) {
        test.assertTrue(condition, message);
    }
}
