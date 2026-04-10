package com.example.volante;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Static utility methods for use inside CartridgeMapper implementations.
 *
 * <p>Import statically for cleaner mapper code:
 * <pre>
 *   import static com.example.volante.TransformFunctions.*;
 *   target.setAmount(toMoney(source.getPymtAmt()));
 * </pre>
 */
public final class TransformFunctions {

    private TransformFunctions() {}

    /** Returns first non-blank value from the provided candidates, or null. */
    public static String firstNonBlank(String... values) {
        if (values == null) return null;
        for (String v : values) {
            if (v != null && !v.isBlank()) return v;
        }
        return null;
    }

    /** Returns the first element of a List as a String, or the value itself if not a List. */
    public static String firstElement(Object v) {
        if (v == null) return null;
        if (v instanceof java.util.List<?> list) {
            return list.isEmpty() ? null : asString(list.get(0));
        }
        return asString(v);
    }

    /** Converts any value to its String representation. */
    public static String asString(Object v) {
        return v == null ? null : v.toString();
    }

    /** Converts any value to Integer (null-safe). */
    public static Integer toInteger(Object v) {
        if (v == null) return null;
        if (v instanceof Integer i) return i;
        if (v instanceof Number n)  return n.intValue();
        try { return Integer.parseInt(v.toString().trim()); }
        catch (NumberFormatException e) { return null; }
    }

    /** Converts any value to Long (null-safe). */
    public static Long toLong(Object v) {
        if (v == null) return null;
        if (v instanceof Long l)   return l;
        if (v instanceof Number n) return n.longValue();
        try { return Long.parseLong(v.toString().trim()); }
        catch (NumberFormatException e) { return null; }
    }

    /** Converts any value to BigDecimal (null-safe). */
    public static BigDecimal toBigDecimal(Object v) {
        if (v == null) return null;
        if (v instanceof BigDecimal bd) return bd;
        if (v instanceof Number n)      return BigDecimal.valueOf(n.doubleValue());
        try { return new BigDecimal(v.toString().trim()); }
        catch (NumberFormatException e) { return null; }
    }

    /** Converts any value to a monetary Double rounded to 2 decimal places (null-safe). */
    public static Double toMoney(Object v) {
        BigDecimal bd = toBigDecimal(v);
        return bd == null ? null : bd.setScale(2, RoundingMode.HALF_UP).doubleValue();
    }
}
