package com.ruoyi.activiti.util;

import com.ruoyi.common.utils.StringUtils;

import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 流程标题表达式解析工具
 * 将 {发起人}-{部门}-{日期} 等占位符替换为实际值
 */
public class TitleExpressionUtil {

    private static final Pattern PLACEHOLDER = Pattern.compile("\\{([^}]+)\\}");

    /**
     * 解析标题表达式
     * @param expression 表达式，如 "{发起人}-{部门}的{流程名}"
     * @param context    上下文变量，key为占位符名称
     * @return 解析后的标题
     */
    public static String evaluate(String expression, Map<String, String> context) {
        if (StringUtils.isEmpty(expression) || context == null) {
            return expression;
        }
        Matcher matcher = PLACEHOLDER.matcher(expression);
        StringBuffer sb = new StringBuffer();
        while (matcher.find()) {
            String key = matcher.group(1);
            String value = context.getOrDefault(key, "");
            matcher.appendReplacement(sb, Matcher.quoteReplacement(value));
        }
        matcher.appendTail(sb);
        return sb.toString();
    }
}
