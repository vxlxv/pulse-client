package dev.pulse.client.modules.chat;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;

/** Works out sums such as "3 * (4 + 1.5)". */
final class Calculator {
    private static final int DEPTH = 50;

    private final String text;
    private int at;
    private int depth;

    private Calculator(String text) { this.text = text; }

    /** The result, or NaN if the text is not a complete sum. */
    static double evaluate(String text) {
        Calculator calculator = new Calculator(text.replace(" ", "").replace(',', '.').toLowerCase(Locale.ROOT));
        double result = calculator.sum();
        return calculator.at == calculator.text.length() && !Double.isInfinite(result) ? result : Double.NaN;
    }

    static String format(double value) {
        if (Math.abs(value) >= 1e15) return String.format(Locale.ROOT, "%.6g", value);
        return new BigDecimal(value).setScale(6, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString();
    }

    private boolean next(char expected) {
        if (at >= text.length() || text.charAt(at) != expected) return false;
        at++;
        return true;
    }

    private double sum() {
        double value = product();
        while (true) {
            if (next('+')) value += product();
            else if (next('-')) value -= product();
            else return value;
        }
    }

    private double product() {
        double value = power();
        while (true) {
            if (next('*') || next('x')) value *= power();
            else if (next('/')) value /= power();
            else if (next('%')) value %= power();
            else return value;
        }
    }

    private double power() {
        if (++depth > DEPTH) return Double.NaN;
        double value;
        if (next('-')) {
            value = -power();
        } else {
            value = atom();
            if (next('^')) value = Math.pow(value, power());
        }
        depth--;
        return value;
    }

    private double atom() {
        if (next('(')) {
            double value = sum();
            return next(')') ? value : Double.NaN;
        }
        int start = at;
        while (at < text.length() && (Character.isDigit(text.charAt(at)) || text.charAt(at) == '.')) at++;
        double value;
        try {
            value = Double.parseDouble(text.substring(start, at));
        } catch (NumberFormatException e) {
            return Double.NaN;
        }
        if (next('k')) value *= 1000;
        // Items in a stack, so "3s + 12" counts items.
        else if (next('s')) value *= 64;
        return value;
    }
}
