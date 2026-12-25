package com.app.model.event;

/**
 * Fired when MainActivity enters/exits Picture-in-Picture.
 * Home feed hides chrome overlays while in PiP so only the video shows.
 */
public class HomePipModeEvent {
    private final boolean inPip;

    public HomePipModeEvent(boolean inPip) {
        this.inPip = inPip;
    }

    public boolean isInPip() {
        return inPip;
    }
}
