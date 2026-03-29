package com.yunxince.intelligentsoul.common.util;

import java.util.Arrays;

public class RespirationScore {
    // 分段获取开始时间
    public static double getStartTime(double[][] datas) {
        for (int i = 0; i < datas.length; i++) {
            if (datas[i][2] == 11) {
                return datas[i][1];
            }
        }
        // Return a default value if "开始" is not found
        return -1;
    }

    // 分段获取结束时间
    public static double getEndTime(double[][] datas) {
        for (int i = 0; i < datas.length; i++) {
            if (datas[i][2] == 22) {
                return datas[i][1];
            }
        }
        return -1;
    }

    // 根据开始时间和结束时间截取数据
    public static double[][][] StartEnddataCut(double[][] datas, double starttimes, double endtimes) {
        int len = datas.length;
        int start = 0;
        int end = 0;
        int start_1 = 0;
        int mark_end = 0;
        int mark_start = 0;
        int last_end = 0;
        for (int i = 0; i < len; i++) {
            if (datas[i][1] == starttimes && mark_start == 0) {
                start = i;
                // System.out.println("开始时间：" + start);
            } else if (datas[i][1] == endtimes) {
                end = i;
                // System.out.println("结束时间：" + end);
                mark_end = 1;
            } else if (datas[i][1] > endtimes && datas[i][2] == 11) {
                start_1 = i;
                // System.out.println("下次开始标记：" + start_1);
                mark_start = 1;
                break;
            } else if (datas[i][1] > endtimes && mark_end == 1 && mark_start == 0 && i == len - 1) {
                start_1 = i;
                break;
            }
        }
        double[][] data_cut_ask = Arrays.copyOfRange(datas, start, end + 1);
        double[][] data_cut_answer = Arrays.copyOfRange(datas, end, start_1);
        double[][] restdata = Arrays.copyOfRange(datas, start_1, len);

        return new double[][][] { data_cut_ask, data_cut_answer, restdata };
    }

}
