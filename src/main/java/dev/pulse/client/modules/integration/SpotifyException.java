package dev.pulse.client.modules.integration;


import java.io.IOException;


final class SpotifyException extends IOException {
    enum Kind { SIGNED_OUT, PREMIUM_REQUIRED, NO_DEVICE, RATE_LIMITED, OTHER }

    final Kind kind;
    /** How long to wait, for RATE_LIMITED. */
    final long retryAfterMs;

    SpotifyException(Kind kind, String message, long retryAfterMs) {
        super(message);
        this.kind = kind;
        this.retryAfterMs = retryAfterMs;
    }

    SpotifyException(Kind kind, String message) { this(kind, message, 0); }
}
