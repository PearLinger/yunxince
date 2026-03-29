package com.yunxince.intelligentsoul.common.util;

import java.util.regex.Pattern;

public class StringUtil {


    private static final Pattern ILLEGAL_CHARACTERS = Pattern.compile("[\\\\/:*?\"<>|]");

    /**
     * 校验字符串是否只包含小写字母
     *
     * @param input 待校验的字符串
     * @return 如果字符串只包含小写字母返回 true，否则返回 false
     */
    public static boolean isOkFileTypeFolder(String input) {
        if (input == null || input.isEmpty()) {
            return true;
        }
        // 定义正则表达式，用于匹配只包含小写字母的字符串
        String regex = "^[a-z]+$";
        return Pattern.matches(regex, input);
    }


    public static boolean containsIllegalCharacters(String fileName) {
        if (fileName == null) {
            return true;
        }
        return ILLEGAL_CHARACTERS.matcher(fileName).find();
    }


    // 统一路径分隔符为 Linux 风格
    public static String normalizePath(String path) {
        if (path == null) {
            return "";
        }
        return path.replace("\\", "/");
    }

}
