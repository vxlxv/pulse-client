package dev.pulse.client.modules.hosting;

final class PortMappingException extends Exception {
    enum Reason { NO_ROUTER, REFUSED, PORT_TAKEN, PROTOCOL }

    private final Reason reason;

    PortMappingException(Reason reason, String message) { this(reason, message, null); }

    PortMappingException(Reason reason, String message, Throwable cause) {
        super(message, cause);
        this.reason = reason;
    }

    Reason reason() { return reason; }
}
