package com.ruoyi.activiti.util;

import java.util.regex.Pattern;

public class XssCleanUtil {
    private static final Pattern SCRIPT_PATTERN = Pattern.compile(
            "<script[^>]*>.*?</script>", Pattern.CASE_INSENSITIVE | Pattern.DOTALL);
    private static final Pattern TAG_PATTERN = Pattern.compile(
            "<(?!/?(b|i|u|br|p|span)\\b)[^>]*>", Pattern.CASE_INSENSITIVE);

    public static String clean(String input) {
        if (input == null) return null;
        String result = SCRIPT_PATTERN.matcher(input).replaceAll("");
        result = TAG_PATTERN.matcher(result).replaceAll("");
        return result;
    }
}
