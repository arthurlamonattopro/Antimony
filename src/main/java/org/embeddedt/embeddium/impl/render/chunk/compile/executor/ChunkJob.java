package org.embeddedt.antimony.impl.render.chunk.compile.executor;

import org.embeddedt.antimony.impl.render.chunk.compile.ChunkBuildContext;
import org.embeddedt.antimony.impl.util.task.CancellationToken;

public interface ChunkJob extends CancellationToken {
    void execute(ChunkBuildContext context);

    boolean isStarted();
}
