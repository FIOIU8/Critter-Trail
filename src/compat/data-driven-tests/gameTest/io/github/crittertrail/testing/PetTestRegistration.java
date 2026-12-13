package io.github.crittertrail.testing;

import io.github.crittertrail.CritterTrail;
import io.github.crittertrail.PetCompat;
import java.util.function.Consumer;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod("crittertrail_tests")
public final class PetTestRegistration {
    public PetTestRegistration(IEventBus bus) {
        var functions = DeferredRegister.<Consumer<GameTestHelper>>create(Registries.TEST_FUNCTION, CritterTrail.ID);
        for (var test : PetTestCases.ALL) functions.register(test.id(), test::run);
        functions.register(bus);
        bus.addListener(PetTestRegistration::registerTests);
    }

    private static void registerTests(RegisterGameTestsEvent event) {
        var environment = event.registerEnvironment(PetCompat.id("pets"));
        for (var test : PetTestCases.ALL) {
            var id = PetCompat.id(test.id());
            var function = ResourceKey.create(Registries.TEST_FUNCTION, id);
            event.registerTest(id, new FunctionGameTestInstance(function,
                    new TestData<>(environment, PetCompat.id("care_pen"), test.timeout(), 0, true)));
        }
    }

    static void assertTrue(GameTestHelper test, boolean condition, String message) {
        test.assertTrue(condition, Component.literal(message));
    }
}
