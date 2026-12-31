package org.embeddedt.antimony.impl.gametest.tests;

import org.embeddedt.antimony.api.service.FlawlessFramesService;
import org.embeddedt.antimony.impl.gametest.content.TestRegistry;

import java.util.function.Consumer;
import java.util.function.Function;

public class TestFlawlessFramesService implements FlawlessFramesService {
    @Override
    public void acceptController(Function<String, Consumer<Boolean>> controller) {
        if (TestRegistry.IS_AUTOMATED_TEST_RUN) {
            controller.apply("antimony").accept(true);
        }
    }
}
