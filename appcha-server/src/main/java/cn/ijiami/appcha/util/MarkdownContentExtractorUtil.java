package cn.ijiami.appcha.util;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MarkdownContentExtractorUtil {
    private static final Pattern HEADING_PATTERN = Pattern.compile("^(#{1,6})\\s*(.+?)\\s*$");

    public static String extractContentBeforeHeadingInclude(String markdownText, String targetTitle) {
        if (markdownText == null || markdownText.isEmpty()) {
            return "";
        }
        String targetTitleTrim = targetTitle.trim();

        String[] lines = markdownText.split("\\n");
        List<String> resultLines = new ArrayList<>();

        boolean targetFound = false;       // 是否找到目标标题
        int targetHeadingLevel = 0;        // 目标标题的级别（1-6，如##对应2）
        boolean stopCollect = false;       // 是否停止收集内容

        for (String line : lines) {
            // 跳过空行判断（先收集空行，保证格式）
            String lineTrim = line.trim();
            if (lineTrim.isEmpty()) {
                if (!stopCollect) {
                    resultLines.add(line);
                }
                continue;
            }
            Matcher matcher = HEADING_PATTERN.matcher(lineTrim);
            if (matcher.matches()) {
                String headingLevelStr = matcher.group(1); // 如"##"
                String headingText = matcher.group(2).trim(); // 标题文本
                // 1. 找到目标标题
                if (headingText.startsWith(targetTitleTrim)&&!targetFound) {
                    targetFound = true;
                    targetHeadingLevel = headingLevelStr.length(); // 标题级别
                    resultLines.add(line); // 加入目标标题行
                    continue;
                }

                // 2. 未找到目标标题：收集所有标题行
                if (!targetFound) {
                    resultLines.add(line);
                } else {
                    if (line.equals(targetTitle)) {
                        stopCollect = true;
                        continue;
                    }
                    // 3. 找到目标标题后：遇到同级/更高级标题，停止收集
                    int currentLevel = headingLevelStr.length();
                    if (currentLevel <= targetHeadingLevel) {
                        stopCollect = true;
                        continue;
                    }
                }
            } else {
                // 非标题行（段落、列表、代码块等）：未停止则收集
                if (!stopCollect) {
                    resultLines.add(line);
                }
            }
        }

        // 拼接结果（还原换行符）
        return String.join(System.lineSeparator(), resultLines).trim();
    }
}
