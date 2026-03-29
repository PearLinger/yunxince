package com.yunxince.intelligentsoul.common.util;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

public class TimeUtil {
    static String pattern = "yyyy-MM-dd'T'HH:mm:ss'Z'";
    static DateTimeFormatter formatter = DateTimeFormatter.ofPattern(pattern);

    /**
     * 2024-01-01 00:00:00
     */
    static Long BASE_MILLI_SECOND = 1704038400000L;

    /**
     * 2024-01-01 00:00:00
     */
    public static Long BASE_SECOND = 1704038400L;

    /**
     * 2050-01-01 00:00:00
     */
    public static Long MAX_SECOND = 2524579200L;


    public static Long getFullSecond(Long t) {
        return BASE_SECOND + t;
    }

    public static Long getFullSecond(Integer t) {
        return BASE_SECOND + t;
    }

    /**
     * @param timeStr
     * @return {@link Long}
     */
    public static Long timeStrToTimestampMs(String timeStr) {
        LocalDateTime dateTime = LocalDateTime.parse(timeStr, formatter);
        return dateTime.toInstant(ZoneOffset.ofHours(0)).toEpochMilli();
    }

    /**
     * 获取当前季度
     *
     * @return {@link Long}
     */
    public static Long getCurrentQuarter() {
        long timestamp = System.currentTimeMillis() / 1000; // 当前时间戳（秒）
        LocalDateTime dateTime = LocalDateTime.ofEpochSecond(timestamp, 0, ZoneOffset.UTC);
        Month month = dateTime.getMonth();
        int quarter = (month.getValue() - 1) / 3 + 1; // 计算季度

        LocalDateTime startOfQuarter = LocalDateTime.of(dateTime.getYear(), (quarter - 1) * 3 + 1, 1, 0, 0, 0);
        return startOfQuarter.toEpochSecond(ZoneOffset.UTC);
    }


    public static Long yearQuarterToTime(Integer year, Integer quarter) {
        // 创建一个LocalDateTime对象，并设置为指定年的1月1日 00:00:00
        LocalDateTime dateTime = LocalDateTime.of(year, (quarter - 1) * 3 + 1, 1, 0, 0, 0);
        // 获取时间戳毫秒数
        return dateTime.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
    }


    /**
     * 获取给定时间上个季度
     *
     * @param
     * @return long
     */
    public static Long getPreviousQuarterStartSecond(Long timeSecond) {
        LocalDateTime dateTime = LocalDateTime.ofEpochSecond(timeSecond, 0, ZoneOffset.ofHours(8));
        Month month = dateTime.getMonth();
        int quarter = (month.getValue() - 1) / 3 + 1; // 当前季度
        int previousQuarter = quarter - 1;
        int previousYear = dateTime.getYear();
        if (previousQuarter == 0) {
            previousQuarter = 4; // 如果当前是第一季度，上个季度为去年的第四季度
            previousYear--;
        }
        int previousQuarterStartMonth = (previousQuarter - 1) * 3 + 1;
        LocalDateTime previousQuarterStart = LocalDateTime.of(previousYear, previousQuarterStartMonth, 1, 0, 0, 0);
        return previousQuarterStart.toEpochSecond(ZoneOffset.UTC);
    }


    public static Integer timeStrToBaseSecond(String timeStr) {
        LocalDateTime dateTime = LocalDateTime.parse(timeStr, formatter);
        return Long.valueOf((dateTime.toInstant(ZoneOffset.ofHours(0)).toEpochMilli() - BASE_MILLI_SECOND) / 1000).intValue();
    }

    public static Long localDateTimeToTimestamp(LocalDateTime dateTime) {
        return dateTime.toInstant(ZoneOffset.ofHours(0)).toEpochMilli();
    }

    public static Long roundUpToAnLong(Long time) {
        return (time + 14 * 1000) / 15000 * 15000;
    }

    public static Integer roundUpToAnInteger(Integer time) {
        return (time + 14) / 15 * 15;
    }

    /**
     * 是否是周末
     *
     * @param time
     * @return {@link Boolean}
     */
    public static Boolean isSunDay(LocalDateTime time) {
        return time.getDayOfWeek() == DayOfWeek.SUNDAY;
    }

    /**
     * 是否是月末
     *
     * @param time
     * @return {@link Boolean}
     */
    public static Boolean isTheEndOfMonth(LocalDateTime time) {
        LocalDateTime lastDayOfMonth = time.withDayOfMonth(time.getMonth().maxLength());
        return time.truncatedTo(ChronoUnit.DAYS).isEqual(lastDayOfMonth.truncatedTo(ChronoUnit.DAYS));
    }

    /**
     * 是否是年末
     *
     * @param time
     * @return {@link Boolean}
     */
    public static Boolean isTheEndOfYear(LocalDateTime time) {
        return (time.getMonthValue() == 12 && time.getDayOfMonth() == 31);
    }

    public static Integer getCurrentTimeSecond() {
        long time = System.currentTimeMillis() / 1000 - BASE_SECOND;
        return Long.valueOf(time).intValue();
    }

    public static long getCurrentTimeMillSecond() {
        return System.currentTimeMillis() - BASE_MILLI_SECOND;
    }

    public static void main(String[] args) {

        System.out.println(yearQuarterToTime(2024, 1));

    }
}
