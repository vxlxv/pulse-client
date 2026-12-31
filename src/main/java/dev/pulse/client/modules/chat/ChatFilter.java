package dev.pulse.client.modules.chat;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Predicate;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

/** A named chat tab. */
final class ChatFilter {
    static final int MAX_REGEX = 100;
    private static final int MAX_CUSTOM = 6;

    final String name;
    private final Predicate<String> rule;

    ChatFilter(String name, Predicate<String> rule) {
        this.name = name;
        this.rule = rule;
    }

    boolean accepts(String plain) { return rule.test(plain); }

    /**
     * Parses "Guild = Guild >; Trade = /wts|wtb/". Text between slashes is a regular expression, anything else is
     * matched literally, ignoring case. Unusable entries are left out.
     */
    static List<ChatFilter> parse(String definitions) {
        List<ChatFilter> filters = new ArrayList<>();
        for (String definition : definitions.split(";")) {
            int split = definition.indexOf('=');
            if (split < 0 || filters.size() == MAX_CUSTOM) continue;
            String name = definition.substring(0, split).trim();
            Predicate<String> rule = rule(definition.substring(split + 1).trim());
            if (!name.isEmpty() && name.length() <= 16 && rule != null) filters.add(new ChatFilter(name, rule));
        }
        return filters;
    }

    /** Null if the text is unusable. */
    static Predicate<String> rule(String text) {
        if (text.isEmpty()) return null;
        if (text.length() < 3 || !text.startsWith("/") || !text.endsWith("/")) {
            String literal = text.toLowerCase(Locale.ROOT);
            return plain -> plain.toLowerCase(Locale.ROOT).contains(literal);
        }
        if (text.length() > MAX_REGEX) return null;
        try {
            Pattern pattern = Pattern.compile(text.substring(1, text.length() - 1), Pattern.CASE_INSENSITIVE);
            return plain -> pattern.matcher(plain).find();
        } catch (PatternSyntaxException e) {
            return null;
        }
    }
}
