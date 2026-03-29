package com.yunxince.intelligentsoul.utils;

import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @author yangyi
 * @version v 1.0
 * @date 2025/6/2 10:46
 */
public class WlanIpFetcherUtil {
    public static void main(String[] args) {
        // 获取并打印所有WLAN适配器信息
        String result = getWlanOrEthernetIpAddresses();
        System.out.println("网络适配器信息:");
        System.out.println(result);

        // 从结果中提取第一个IP地址
        String firstIp = extractFirstIpAddress(result);
        System.out.println("\n提取到的第一个IP地址:");
        if (firstIp != null) {
            System.out.println(firstIp);
        } else {
            System.out.println("未找到有效的IP地址");
        }

        // 获取所有适配器的第一个有效IP地址列表
        List<String> allIpAddresses = getAllNetworkAdapterIpAddresses();
        System.out.println("\n所有网络适配器的有效IP地址:");
        for (String ip : allIpAddresses) {
            System.out.println(ip);
        }
    }

    /**
     * 获取WLAN或以太网适配器的信息字符串
     */
    public static String getWlanOrEthernetIpAddresses() {
        StringBuilder result = new StringBuilder();
        try {
            Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
            boolean wlanFound = false;
            boolean ethernetFound = false;

            while (interfaces.hasMoreElements()) {
                NetworkInterface ni = interfaces.nextElement();

                if (isWlanInterface(ni)) {
                    wlanFound = true;
                    result.append("找到WLAN适配器: ").append(ni.getDisplayName()).append("\n");
                    appendInterfaceIpAddresses(result, ni);
                } else if (isEthernetInterface(ni)) {
                    ethernetFound = true;
                    result.append("找到以太网适配器: ").append(ni.getDisplayName()).append("\n");
                    appendInterfaceIpAddresses(result, ni);
                }
            }

            if (!wlanFound && !ethernetFound) {
                result.append("未找到WLAN或以太网适配器\n");
            }
        } catch (SocketException e) {
            result.append("获取网络接口时出错: ").append(e.getMessage()).append("\n");
        }

        return result.toString();
    }

    /**
     * 获取所有网络适配器的第一个有效IP地址
     */
    public static List<String> getAllNetworkAdapterIpAddresses() {
        List<String> ipAddresses = new ArrayList<>();
        try {
            Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();

            while (interfaces.hasMoreElements()) {
                NetworkInterface ni = interfaces.nextElement();

                if (isWlanInterface(ni) || isEthernetInterface(ni)) {
                    Enumeration<InetAddress> addresses = ni.getInetAddresses();
                    boolean ipFound = false;

                    while (addresses.hasMoreElements() && !ipFound) {
                        InetAddress address = addresses.nextElement();

                        if (address instanceof Inet4Address && !address.isLoopbackAddress()) {
                            ipAddresses.add(address.getHostAddress());
                            ipFound = true;
                        }
                    }
                }
            }
        } catch (SocketException e) {
            System.err.println("获取网络接口时出错: " + e.getMessage());
        }

        return ipAddresses;
    }

    /**
     * 将网络接口的IP地址添加到结果中
     */
    private static void appendInterfaceIpAddresses(StringBuilder result, NetworkInterface ni) throws SocketException {
        List<String> ipAddresses = new ArrayList<>();
        Enumeration<InetAddress> addresses = ni.getInetAddresses();

        while (addresses.hasMoreElements()) {
            InetAddress address = addresses.nextElement();

            if (address instanceof Inet4Address && !address.isLoopbackAddress()) {
                ipAddresses.add(address.getHostAddress());
            }
        }

        if (!ipAddresses.isEmpty()) {
            result.append("IP地址: ").append(String.join(", ", ipAddresses)).append("\n");
        } else {
            result.append("未找到有效IP地址\n");
        }
    }

    /**
     * 判断网络接口是否为WLAN适配器
     */
    private static boolean isWlanInterface(NetworkInterface ni) throws SocketException {
        try {
            String displayName = ni.getDisplayName() != null ? ni.getDisplayName().toLowerCase() : "";
            String name = ni.getName() != null ? ni.getName().toLowerCase() : "";

            return (displayName.contains("wlan") ||
                    displayName.contains("wireless") ||
                    displayName.contains("wi-fi") ||
                    name.contains("wlan") ||
                    name.contains("wifi")) &&
                    ni.isUp();
        } catch (NullPointerException e) {
            return false;
        }
    }

    /**
     * 判断网络接口是否为以太网适配器
     */
    private static boolean isEthernetInterface(NetworkInterface ni) throws SocketException {
        try {
            String displayName = ni.getDisplayName() != null ? ni.getDisplayName().toLowerCase() : "";
            String name = ni.getName() != null ? ni.getName().toLowerCase() : "";

            return (displayName.contains("ethernet") ||
                    displayName.contains("lan") ||
                    name.contains("eth") ||
                    name.contains("enp") ||
                    name.contains("eno")) &&
                    ni.isUp();
        } catch (NullPointerException e) {
            return false;
        }
    }

    /**
     * 从输出字符串中提取第一个IP地址
     */
    public static String extractFirstIpAddress(String input) {
        // 使用正则表达式匹配IPv4地址
        Pattern pattern = Pattern.compile("\\b(?:\\d{1,3}\\.){3}\\d{1,3}\\b");
        Matcher matcher = pattern.matcher(input);

        if (matcher.find()) {
            return matcher.group();
        }
        return null;
    }
}
