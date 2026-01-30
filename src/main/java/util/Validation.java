package util;

import java.util.regex.Pattern;

public class Validation {

    private static final Pattern DNI = Pattern.compile("^\\d{8}[A-Za-z]$");
    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]{2,}$");
    private static final Pattern TEL_9 = Pattern.compile("^\\d{9}$");
    private static final Pattern TEL_INT = Pattern.compile("^\\+\\d{10,14}$");
    private static final Pattern PIN = Pattern.compile("^\\d{6}$");

    public static boolean dniOk(String v) {
        return v != null && DNI.matcher(v.trim()).matches();
    }

    public static boolean emailOk(String v) {
        return v != null && EMAIL.matcher(v.trim()).matches();
    }

    public static boolean telOk(String v) {
        if (v == null) return false;
        String t = v.trim();
        return TEL_9.matcher(t).matches() || TEL_INT.matcher(t).matches();
    }

    public static boolean pinOk(String v) {
        return v != null && PIN.matcher(v.trim()).matches();
    }

    public static boolean notBlank(String v) {
        return v != null && !v.trim().isEmpty();
    }

    public static boolean numberPositive(String v) {
        try {
            double n = Double.parseDouble(v.replace(",", ".").trim());
            return n >= 0;
        } catch (Exception e) {
            return false;
        }
    }

    public static boolean intAtLeast(String v, int min) {
        try {
            int n = Integer.parseInt(v.trim());
            return n >= min;
        } catch (Exception e) {
            return false;
        }
    }
}
