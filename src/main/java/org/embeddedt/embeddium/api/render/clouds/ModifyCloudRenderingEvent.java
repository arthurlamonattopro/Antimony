package org.embeddedt.antimony.api.render.clouds;

import net.minecraft.client.Options;
import org.embeddedt.antimony.api.eventbus.AntimonyEvent;
import org.embeddedt.antimony.api.eventbus.EventHandlerRegistrar;
import org.jetbrains.annotations.ApiStatus;

/**
 * Fired to allow some control over the portions of the optimized cloud renderer Antimony uses that do not
 * delegate to vanilla logic. Other properties like cloud color may be controlled with a mixin targeting the appropriate
 * vanilla function, or an existing modloader API.
 */
public class ModifyCloudRenderingEvent extends AntimonyEvent {
    public static final EventHandlerRegistrar<ModifyCloudRenderingEvent> BUS = new EventHandlerRegistrar<>();

    private int cloudRenderDistance;

    @ApiStatus.Internal
    public ModifyCloudRenderingEvent(int cloudRenderDistance) {
        this.cloudRenderDistance = cloudRenderDistance;
    }

    public int getCloudRenderDistance() {
        return this.cloudRenderDistance;
    }

    /**
     * Set the render distance that will be used for cloud rendering. The default is to use {@link Options#getEffectiveRenderDistance()}.
     * @param distance new render distance
     */
    public void setCloudRenderDistance(int distance) {
        if (distance < 1) {
            throw new IllegalArgumentException("Distance must be positive");
        }
        this.cloudRenderDistance = distance;
    }
}