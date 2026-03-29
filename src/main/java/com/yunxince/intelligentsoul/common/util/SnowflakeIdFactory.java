package com.yunxince.intelligentsoul.common.util;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

/**
 * 雪花id生成算法 工厂类
 *
 * @author 杨义
 * @version v 1.0
 * @ClassName: SnowflakeIdUtils
 * @date 2022年11月15日15:47:31
 */
public class SnowflakeIdFactory {

    public static SnowflakeIdFactory SNOW = new SnowflakeIdFactory(1, 0);

    /**
     * 开始时间截 (2015-01-01)
     */
    private final long twepoch = 1420041600000L;

    /**
     * 机器id所占的位数
     */
    private final long workerIdBits = 10L;

    /**
     * 数据标识id所占的位数
     */
    private final long datacenterIdBits = 0L;

    /**
     * 支持的最大机器id，结果是31 (这个移位算法可以很快的计算出几位二进制数所能表示的最大十进制数)
     */
    private final long maxWorkerId = -1L ^ (-1L << workerIdBits);

    /**
     * 支持的最大数据标识id，结果是31
     */
    private final long maxDatacenterId = -1L ^ (-1L << datacenterIdBits);

    /**
     * 序列在id中占的位数
     */
    private final long sequenceBits = 12L;

    /**
     * 机器ID向左移12位
     */
    private final long workerIdShift = sequenceBits;

    /**
     * 数据标识id向左移17位(12+5)
     */
    private final long datacenterIdShift = sequenceBits + workerIdBits;

    /**
     * 时间截向左移22位(5+5+12)
     */
    private final long timestampLeftShift = sequenceBits + workerIdBits + datacenterIdBits;

    /**
     * 生成序列的掩码，这里为4095 (0b111111111111=0xfff=4095)
     */
    private final long sequenceMask = -1L ^ (-1L << sequenceBits);

    /**
     * 工作机器ID(0~31)
     */
    private long workerId;

    /**
     * 数据中心ID(0~31)
     */
    private long datacenterId;

    /**
     * 毫秒内序列(0~4095)
     */
    private long sequence = 0L;

    /**
     * 上次生成ID的时间截
     */
    private long lastTimestamp = -1L;


    /**
     * 构造函数
     *
     * @param workerId     工作ID (0~31)
     * @param datacenterId 数据中心ID (0~31)
     */
    public SnowflakeIdFactory(long workerId, long datacenterId) {
        if (workerId > maxWorkerId || workerId < 0) {
            throw new IllegalArgumentException(String.format("worker Id can't be greater than %d or less than 0", maxWorkerId));
        }
        if (datacenterId > maxDatacenterId || datacenterId < 0) {
            throw new IllegalArgumentException(String.format("datacenter Id can't be greater than %d or less than 0", maxDatacenterId));
        }
        this.workerId = workerId;
        this.datacenterId = datacenterId;
    }


    /**
     * 获得下一个ID (该方法是线程安全的)
     *
     * @return SnowflakeId
     */
    public synchronized long nextId() {
        long timestamp = timeGen();
        //如果当前时间小于上一次ID生成的时间戳，说明系统时钟回退过这个时候应当抛出异常
        if (timestamp < lastTimestamp) {
            throw new RuntimeException(
                    String.format("Clock moved backwards.  Refusing to generate id for %d milliseconds", lastTimestamp - timestamp));
        }

        //如果是同一时间生成的，则进行毫秒内序列
        if (lastTimestamp == timestamp) {
            sequence = (sequence + 1) & sequenceMask;
            //毫秒内序列溢出
            if (sequence == 0) {
                //阻塞到下一个毫秒,获得新的时间戳
                timestamp = tilNextMillis(lastTimestamp);
            }
        }
        //时间戳改变，毫秒内序列重置
        else {
            sequence = 0L;
        }

        //上次生成ID的时间截
        lastTimestamp = timestamp;

        //移位并通过或运算拼到一起组成64位的ID
        return ((timestamp - twepoch) << timestampLeftShift) //
                | (datacenterId << datacenterIdShift) //
                | (workerId << workerIdShift) //
                | sequence;
    }

    /**
     * 阻塞到下一个毫秒，直到获得新的时间戳
     *
     * @param lastTimestamp 上次生成ID的时间截
     * @return 当前时间戳
     */
    protected long tilNextMillis(long lastTimestamp) {
        long timestamp = timeGen();
        while (timestamp <= lastTimestamp) {
            timestamp = timeGen();
        }
        return timestamp;
    }

    /**
     * 返回以毫秒为单位的当前时间
     *
     * @return 当前时间(毫秒)
     */
    protected long timeGen() {
        return System.currentTimeMillis();
    }


    /**
     * 从雪花id中计算出规定起始时间戳的时间戳
     * 起始时间戳见EPOCH字段
     *
     * @param snowId 雪花算法生成的id
     * @return
     */
    public long timestamp(long snowId) {
        String bid = Long.toBinaryString(snowId);
        long timestamp = bid.length() - (this.workerIdShift + this.datacenterId + this.sequenceBits);
        String substring = bid.substring(0, (int) timestamp);
        return Long.parseUnsignedLong(substring, 2);
    }

    /**
     * 根据雪花id的时间戳，计算真实时间戳，从1970.。。开始
     *
     * @param timestamp 雪花算法的时间戳
     * @return
     */
    public long datetimeByTimestamp(long timestamp) {
        return timestamp + twepoch;
    }

    /**
     * 根据雪花id输出真实时间戳，从19.。。
     *
     * @param snowId
     * @return
     */
    public long datetimeBySnowId(long snowId) {
        return timestamp(snowId) + twepoch;
    }

    //==============================Test=============================================

    public static long extractTimestamp(long snowflakeId) {
        // 雪花 ID 结构:
        // 1 bit (符号位) + 42 bits (时间戳) + 10 bits (工作机器 ID) + 12 bits (序列号)

        // 提取 42 位时间戳
        return (snowflakeId >> 22);
    }

    public static int extractSequence(long snowflakeId) {
        // 提取 12 位序列号
        return (int) (snowflakeId & 0xFFF);
    }

    public static long combineBinaryParts(long timestamp, int sequence) {
        // 时间戳占 41 位,序列号占 12 位
        // 我们需要将它们拼接成一个 53 位的二进制数
        return (timestamp << 12) | (sequence & 0xFFF);
    }

    public static long getIdWithoutFirstAndSequence(long snowflakeId) {
        // 时间戳占 41 位,序列号占 12 位
        // 我们需要将它们拼接成一个 53 位的二进制数
        return (((snowflakeId >> 22) & 0x1FFFFFFFFFL) << 12) | (snowflakeId & 0xFFF);
    }

    /**
     * 测试
     */
    public static void main(String[] args) {

        System.out.println(System.currentTimeMillis() - 1420041600000L << 22);

        SnowflakeIdFactory idWorker = new SnowflakeIdFactory((LocalDateTime.now().toInstant(ZoneOffset.UTC).toEpochMilli() % 1024), 0);
        for (int i = 0; i < 1; i++) {
            long id = idWorker.nextId();
            //9007199254740991
            System.out.println("1===1:" + 9007199254740991L);
            System.out.println("1===1:" + getIdWithoutFirstAndSequence(id));
            System.out.println("1===1:" + Long.toBinaryString(id));
            System.out.println("1===1:" + Long.toBinaryString(id));
            System.out.println("1===2:" + id);
            System.out.println("1===3:" + System.currentTimeMillis());
        }
        long id = idWorker.nextId();
        System.out.println(id);
        System.out.println(extractTimestamp(id) + 1420041600000L);
    }


    /**
     * 将提取的时间戳转换为实际的时间戳值
     *
     * @param snowId 雪花id
     * @return 实际的时间戳值
     */
    public static String extractTimestampToDataStr(long snowId) {
        // 加上起始时间戳
        long actualTimestamp = extractTimestamp(snowId) + SNOW.twepoch;
        // 将时间戳转换为LocalDateTime对象
        LocalDateTime dateTime = LocalDateTime.ofEpochSecond(actualTimestamp / 1000, 0, ZoneOffset.UTC);
        // 格式化为精确到月的字符串
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMM");
        return dateTime.format(formatter);
    }


}
