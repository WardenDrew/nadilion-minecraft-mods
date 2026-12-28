package com.nadilion.xpstorage.item;

import java.util.Objects;

public final class XpGemHold {
    private boolean started;
    private boolean sneaking;
    private boolean cancelled;
    private String lastFeedback;

    public void start(boolean sneakMode) {
        started = true;
        sneaking = sneakMode;
        cancelled = false;
        lastFeedback = null;
    }

    public boolean checkMode(boolean sneakMode) {
        if (started && sneaking != sneakMode) {
            cancelled = true;
        }
        return !cancelled;
    }

    public void reset() {
        started = false;
        cancelled = false;
        lastFeedback = null;
    }

    public boolean shouldShowFeedback(String feedback) {
        boolean changed = !Objects.equals(lastFeedback, feedback);
        lastFeedback = feedback;
        return changed;
    }

    public interface Access {
        XpGemHold ndln_xpstorage$getXpGemHold();
    }
}
