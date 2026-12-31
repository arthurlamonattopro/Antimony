package org.embeddedt.antimony.impl.bootstrap;

import java.lang.reflect.Method;

/**
 * This is the class you should run to launch Antimony on top of the Phi platform.
 */
public class AntimonyPhiBootstrap {
    public static void main(String[] args) throws Throwable {
        Class<?> phiBootstrap = Class.forName("org.embeddedt.phi.PhiBootstrap");
        Method mainMethod = phiBootstrap.getDeclaredMethod("main", String[].class);
        mainMethod.invoke(null, (Object)args);
    }
}
