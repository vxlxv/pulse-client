package dev.pulse.client.modules.gameplay;


import java.util.regex.Pattern;


/** Recognises disconnect reasons after which reconnecting is unwelcome or pointless. */
final class BanDetection {
    private static final Pattern FINAL = Pattern.compile("\\b(?:ban|bans|banned|banning|tempban(?:ned)?|blacklist(?:ed)?|suspended|gebannt|gesperrt|verbannt)\\b"
            + "|white-?\\s?list|not_whitelisted|logged in from another|duplicate_login|invalid session|not authenticated|failed to login"
            + "|outdated (?:client|server)|outdated_(?:client|server)|banned", Pattern.CASE_INSENSITIVE);

    private BanDetection() { }

    /** @param reason text shown to the player together with any translation keys */
    static boolean isFinal(String reason) { return FINAL.matcher(reason).find(); }
}
