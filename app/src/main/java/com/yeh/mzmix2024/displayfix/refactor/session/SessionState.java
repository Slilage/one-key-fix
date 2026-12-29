package com.yeh.mzmix2024.displayfix.refactor.session;

/** Explicit session state machine states (tile subtitle text is separate). */
public enum SessionState {
    IDLE, SCANNING, CONNECTING, PAIRING, SYNCING
}
