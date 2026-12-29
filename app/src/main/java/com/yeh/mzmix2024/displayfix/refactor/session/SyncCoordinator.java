package com.yeh.mzmix2024.displayfix.refactor.session;

/**
 * Pure desired-state decisions, kept apart from I/O so the sync rules
 * can be reasoned about (and tested) without a vehicle.
 */
public final class SyncCoordinator {
    public enum Next { APPLY_DESIRED, READ_STATE }
    private SyncCoordinator() {}
    /** After pairing: skip the pre-read when a target is pending. */
    public static Next afterPair(boolean pending, boolean desiredKnown) {
        return pending && desiredKnown ? Next.APPLY_DESIRED : Next.READ_STATE;
    }
}
