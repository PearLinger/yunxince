package com.yunxince.intelligentsoul.common.util;

import java.util.ArrayList;
import java.util.Collections;

public class PeakDetector {

    static class Peak {
        int index;
        double value;

        public Peak(int index, double value) {
            this.index = index;
            this.value = value;
        }
    }

    public static ArrayList<Integer> detectPeaks(double[] data, int minDistance, int minDelta) {
        // 1. 检测所有候选波峰
        ArrayList<Integer> candidates = findCandidatePeaks(data, minDelta);

        // 2. 创建波峰对象并按值升序排序
        ArrayList<Peak> peaks = new ArrayList<>();
        for (int index : candidates) {
            peaks.add(new Peak(index, data[index]));
        }
        peaks.sort((a, b) -> Double.compare(b.value, a.value));

        // 3. 非极小值抑制处理
        ArrayList<Integer> results = new ArrayList<>();
        boolean[] suppressed = new boolean[data.length];

        for (Peak peak : peaks) {
            if (!suppressed[peak.index]) {
                results.add(peak.index);

                // 抑制周边minDistance范围内的波峰
                int start = Math.max(0, peak.index - minDistance);
                int end = Math.min(data.length - 1, peak.index + minDistance);
                for (int i = start; i <= end; i++) {
                    suppressed[i] = true;
                }
            }
        }

        // 4. 按原始位置排序返回结果
        Collections.sort(results);
        return results;
    }

    private static ArrayList<Integer> findCandidatePeaks(double[] data, int minDelta) {
        ArrayList<Integer> candidates = new ArrayList<>();
        for (int i = 1; i < data.length - 5; i++) {
            double meanDelta = 0;
            if (i > 5) {
                for (int j = i - 5; j <= i + 5; j++) {
                    meanDelta += data[j];
                }
            }
            meanDelta = meanDelta / 11;
            if ((data[i] >= data[i - 1] && data[i] >= data[i + 1]) && (data[i] - meanDelta) > minDelta
                    && (data[i] - meanDelta) > minDelta) {
                candidates.add(i);
            }
        }

        return candidates;
    }
}