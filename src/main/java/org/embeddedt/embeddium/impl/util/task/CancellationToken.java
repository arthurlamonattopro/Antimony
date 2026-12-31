package org.embeddedt.antimony.impl.util.task;

public interface CancellationToken {
    boolean isCancelled();

    void setCancelled();
}
