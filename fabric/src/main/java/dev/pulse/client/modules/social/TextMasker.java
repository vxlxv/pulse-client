package dev.pulse.client.modules.social;

import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Replaces names and addresses inside text that may contain formatting codes. Results are cached, because the same
 * strings are drawn every frame.
 */
final class TextMasker {
    static final String HIDDEN_ADDRESS = "hidden address";
    private static final int CACHE_SIZE = 1024;
    private static final String IPV4 = "(?<![\\d.])(?:\\d{1,3}\\.){3}\\d{1,3}(?::\\d{1,5})?(?![\\d.])";
    /** Codes and symbols that servers put between letters of scoreboard lines. */
    private static final String NOISE = "(?:\u00a7.|[^\\x00-\\xFF])*";

    private final Map<String, String> aliases = new HashMap<>();
    private final Pattern names;
    private final Pattern addresses;
    private final Map<String, String> cache = Collections.synchronizedMap(new LinkedHashMap<String, String>(256, 0.75f, true) {
        @Override protected boolean removeEldestEntry(Map.Entry<String, String> eldest) { return size() > CACHE_SIZE; }
    });

    /**
     * @param aliasByName replacement for each name
     * @param server address to hide, or null
     * @param hideAddresses whether to hide the server address and anything that looks like an IPv4 address
     */
    TextMasker(Map<String, String> aliasByName, String server, boolean hideAddresses) {
        StringBuilder alternatives = new StringBuilder();
        for (Map.Entry<String, String> entry : aliasByName.entrySet()) {
            if (entry.getKey().isEmpty()) continue;
            aliases.put(entry.getKey().toLowerCase(Locale.ROOT), entry.getValue());
            if (alternatives.length() > 0) alternatives.append('|');
            alternatives.append(Pattern.quote(entry.getKey()));
        }
        // A name may directly follow a formatting code, whose letter would otherwise count as part of the word.
        names = alternatives.length() == 0 ? null
                : Pattern.compile("(?:(?<=\u00a7.)|(?<![A-Za-z0-9_\u00a7]))(" + alternatives + ")(?![A-Za-z0-9_])", Pattern.CASE_INSENSITIVE);
        String domain = hideAddresses && server != null ? baseDomain(server) : null;
        addresses = !hideAddresses ? null
                : Pattern.compile(domain == null ? IPV4 : IPV4 + "|(?<!\u00a7)(?:[A-Za-z0-9-]+\\.)*" + spread(domain) + "(?::\\d{1,5})?", Pattern.CASE_INSENSITIVE);
    }

    String mask(String text) {
        if (text == null || text.isEmpty() || names == null && addresses == null) return text;
        String cached = cache.get(text);
        if (cached == null) {
            cached = replace(text);
            cache.put(text, cached);
        }
        return cached;
    }

    private String replace(String text) {
        String result = addresses == null ? text : addresses.matcher(text).replaceAll(HIDDEN_ADDRESS);
        if (names == null) return result;
        Matcher matcher = names.matcher(result);
        StringBuffer out = new StringBuffer();
        while (matcher.find()) matcher.appendReplacement(out, Matcher.quoteReplacement(aliases.get(matcher.group(1).toLowerCase(Locale.ROOT))));
        return matcher.appendTail(out).toString();
    }

    /** "mc.example.net:25565" becomes "example.net"; null for bare IPs and local names. */
    static String baseDomain(String server) {
        String host = server.trim().toLowerCase(Locale.ROOT).replaceAll(":\\d+$", "").replaceAll("\\.$", "");
        String[] labels = host.split("\\.");
        if (labels.length < 2 || host.matches("[\\d.]+")) return null;
        boolean secondLevel = labels.length > 2 && labels[labels.length - 1].length() == 2 && labels[labels.length - 2].length() <= 3;
        int keep = secondLevel ? 3 : 2;
        StringBuilder base = new StringBuilder();
        for (int i = labels.length - keep; i < labels.length; i++) base.append(base.length() > 0 ? "." : "").append(labels[i]);
        return base.toString();
    }

    private static String spread(String domain) {
        StringBuilder pattern = new StringBuilder();
        for (int i = 0; i < domain.length(); i++) {
            if (i > 0) pattern.append(NOISE);
            pattern.append(Pattern.quote(String.valueOf(domain.charAt(i))));
        }
        return pattern.toString();
    }
}
