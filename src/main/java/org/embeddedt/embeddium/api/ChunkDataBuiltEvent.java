package org.embeddedt.antimony.api;

import org.embeddedt.antimony.api.eventbus.AntimonyEvent;
import org.embeddedt.antimony.api.eventbus.EventHandlerRegistrar;
import org.embeddedt.antimony.api.render.chunk.SectionInfoBuilder;

/**
 * This event is fired to allow some control over the chunk render data before it is finalized.
 */
public class ChunkDataBuiltEvent extends AntimonyEvent {
    public static final EventHandlerRegistrar<ChunkDataBuiltEvent> BUS = new EventHandlerRegistrar<>();
    private final SectionInfoBuilder dataBuilder;

    public ChunkDataBuiltEvent(SectionInfoBuilder dataBuilder) {
        this.dataBuilder = dataBuilder;
    }

    public SectionInfoBuilder getDataBuilder() {
        return this.dataBuilder;
    }
}
