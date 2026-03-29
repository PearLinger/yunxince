package com.yunxince.intelligentsoul.common.util;

import com.yunxince.intelligentsoul.entity.dto.DeviceDataDTO;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class PeakValleyUtil {

    public interface Function {
        double apply(DeviceDataDTO x);
    }


    static class Point {
        int index;
        double value;

        public Point(int index, double value) {
            this.index = index;
            this.value = value;
        }
    }

    public static ArrayList<Integer> detectPeaks(List<DeviceDataDTO> data, int minDistance, int minDelta, Function function) {
        // 1. 检测所有候选波峰
        ArrayList<Integer> candidates = findCandidatePeaks(data, minDelta, function);

        // 2. 创建波峰对象并按值升序排序
        ArrayList<Point> points = new ArrayList<>();
        for (int index : candidates) {
            points.add(new Point(index, function.apply(data.get(index))));
        }
        points.sort((a, b) -> Double.compare(b.value, a.value));

        // 3. 非极小值抑制处理
        ArrayList<Integer> results = new ArrayList<>();
        boolean[] suppressed = new boolean[data.size()];

        for (Point point : points) {
            if (!suppressed[point.index]) {
                results.add(point.index);

                // 抑制周边minDistance范围内的波峰
                int start = Math.max(0, point.index - minDistance);
                int end = Math.min(data.size() - 1, point.index + minDistance);
                for (int i = start; i <= end; i++) {
                    suppressed[i] = true;
                }
            }
        }

        // 4. 按原始位置排序返回结果
        Collections.sort(results);
        return results;
    }

    private static ArrayList<Integer> findCandidatePeaks(List<DeviceDataDTO> data, int minDelta, Function function) {
        ArrayList<Integer> candidates = new ArrayList<>();
        for (int i = 1; i < data.size() - 5; i++) {
            double meanDelta = 0;
            if (i > 5) {
                for (int j = i - 5; j <= i + 5; j++) {
                    meanDelta += function.apply(data.get(j));
                }
            }
            meanDelta = meanDelta / 11;
            if ((function.apply(data.get(i)) >= function.apply(data.get(i - 1)) && function.apply(data.get(i)) >= function.apply(data.get(i + 1))) && (function.apply(data.get(i)) - meanDelta) > minDelta
                    && (function.apply(data.get(i)) - meanDelta) > minDelta) {
                candidates.add(i);
            }
        }

        return candidates;
    }


    public static ArrayList<Integer> detectValleys(List<DeviceDataDTO> data, int minDistance, int minDelta, Function function) {
        // 1. 检测所有候选波谷
        ArrayList<Integer> candidates = findCandidateValleys(data, minDelta, function);

        // 2. 创建波谷对象并按值降序排序
        ArrayList<Point> valleys = new ArrayList<>();
        for (int index : candidates) {
            valleys.add(new Point(index, function.apply(data.get(index))));
        }
        valleys.sort((a, b) -> Double.compare(b.value, a.value));

        // 3. 非极大值抑制处理
        ArrayList<Integer> results = new ArrayList<>();
        boolean[] suppressed = new boolean[data.size()];

        for (Point valley : valleys) {
            if (!suppressed[valley.index]) {
                results.add(valley.index);

                // 抑制周边minDistance范围内的波峰
                int start = Math.max(0, valley.index - minDistance);
                int end = Math.min(data.size() - 1, valley.index + minDistance);
                for (int i = start; i <= end; i++) {
                    suppressed[i] = true;
                }
            }
        }

        // 4. 按原始位置排序返回结果
        Collections.sort(results);
        return results;
    }

    private static ArrayList<Integer> findCandidateValleys(List<DeviceDataDTO> data, int minDelta, Function function) {
        ArrayList<Integer> candidates = new ArrayList<>();
        for (int i = 1; i < data.size() - 5; i++) {
            double meanDelta = 0;
            if (i > 5) {
                for (int j = i - 5; j <= i + 5; j++) {
                    meanDelta += function.apply(data.get(j));
                }
            }
            meanDelta = meanDelta / 11;
            if ((function.apply(data.get(i)) <= function.apply(data.get(i - 1)) && function.apply(data.get(i)) <= function.apply(data.get(i + 1))) && (meanDelta - function.apply(data.get(i))) > minDelta
                    && (meanDelta - function.apply(data.get(i))) > minDelta) {
                candidates.add(i);
            }
        }

        return candidates;
    }





}
