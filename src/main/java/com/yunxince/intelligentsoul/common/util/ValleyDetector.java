package com.yunxince.intelligentsoul.common.util;

import java.util.ArrayList;
import java.util.Collections;

public class ValleyDetector {

    static class Valley {
        int index;
        double value;

        public Valley(int index, double value) {
            this.index = index;
            this.value = value;
        }
    }

    public static ArrayList<Integer> detectValleys(double[] data, int minDistance, int minDelta) {
        // 1. 检测所有候选波谷
        ArrayList<Integer> candidates = findCandidateValleys(data, minDelta);

        // 2. 创建波谷对象并按值降序排序
        ArrayList<Valley> valleys = new ArrayList<>();
        for (int index : candidates) {
            valleys.add(new Valley(index, data[index]));
        }
        valleys.sort((a, b) -> Double.compare(a.value, b.value));

        // 3. 非极大值抑制处理
        ArrayList<Integer> results = new ArrayList<>();
        boolean[] suppressed = new boolean[data.length];

        for (Valley valley : valleys) {
            if (!suppressed[valley.index]) {
                results.add(valley.index);

                // 抑制周边minDistance范围内的波峰
                int start = Math.max(0, valley.index - minDistance);
                int end = Math.min(data.length - 1, valley.index + minDistance);
                for (int i = start; i <= end; i++) {
                    suppressed[i] = true;
                }
            }
        }

        // 4. 按原始位置排序返回结果
        Collections.sort(results);
        return results;
    }

    private static ArrayList<Integer> findCandidateValleys(double[] data, int minDelta) {
        ArrayList<Integer> candidates = new ArrayList<>();
        for (int i = 1; i < data.length - 5; i++) {
            double meanDelta = 0;
            if (i > 5) {
                for (int j = i - 5; j <= i + 5; j++) {
                    meanDelta += data[j];
                }
            }
            meanDelta = meanDelta / 11;
            if ((data[i] <= data[i - 1] && data[i] <= data[i + 1]) && (meanDelta - data[i]) > minDelta
                    && (meanDelta - data[i]) > minDelta) {
                candidates.add(i);
            }
        }

        return candidates;
    }
}