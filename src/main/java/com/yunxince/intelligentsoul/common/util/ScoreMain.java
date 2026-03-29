package com.yunxince.intelligentsoul.common.util;


import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Objects;

public class ScoreMain {
    // 计算相关系数Rr值
    // Ir:指相关问题的振幅大小。有效计分窗口内，最低点到最高点的高度。
    // Ic:指准绳问题的振幅大小。有效计分窗口内，最低点到最高点的高度。
    // 输出Rr:相关系数
    public static int RrCalculator(double Ir, double Ic) {
        double Rr_before = 0;
        int Rr = 0;
        Rr_before = (Ir - Ic) / Math.max(Ir, Ic);
        if (Rr_before >= 0.5) {
            Rr = -3;
        } else if (Rr_before < 0.5 && Rr_before > 0.33) {
            Rr = -2;
        } else if (Rr_before <= 0.33 && Rr_before > 0.17) {
            Rr = -1;
        } else if (Rr_before <= 0.17 && Rr_before > -0.15) {
            Rr = 0;
        } else if (Rr_before <= -0.15 && Rr_before > -0.23) {
            Rr = 1;
        } else if (Rr_before <= -0.23 && Rr_before > -0.33) {
            Rr = 2;
        } else {
            Rr = 3;
        }

        return Rr;
    }



    // 二位矩阵乘法计算, 注意不是典型的矩阵乘法
    // A:Rr值组成的矩阵
    // B:生理参量权重分配表
    // 输出C: 生理参量加权得分
    public static double[] matrixMultiply(int[][] A, double[][] B) {
        int m = A.length;
        int n = B[0].length;

        double[] C = new double[m];

        for (int i = 0; i < m; i++) {
            for (int j = 0; j < n; j++) {
                C[i] += A[i][j] * B[i][j];
            }
        }
        return C;
    }

    // 一维数组乘法计算
    // A:生理参量加权得分
    // B:每遍得分权重分配表
    public static double arrayMultiply(double[] A, double[] B) {
        int m = A.length;

        double C = 0;

        for (int i = 0; i < m; i++) {
            C += A[i] * B[i];
        }
        return C;
    }





    public static ArrayList<Integer> where(int[] datas, int target) {
        ArrayList<Integer> indices = new ArrayList<>();
        for (int i = 0; i < datas.length; i++) {
            if (datas[i] == target) {
                indices.add(i);
            }
        }
        return indices;
    }


    // 分段获取开始时间
    public static double getStartTime(double[][] datas) {
        for (double[] data : datas) {
            if (data[2] == 11) {
                return data[1];
            }
        }
        // Return a default value if "开始" is not found
        return -1;
    }

    // 分段获取结束时间
    public static double getEndTime(double[][] datas) {
        for (double[] data : datas) {
            if (data[2] == 22) {
                return data[1];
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

    // 判断波峰或波谷是否在询问窗口时间内
    public static boolean isPointInAskWindow(double[][][] datas, int peakorValleyIndex, double[][] datas_all) {
        double[][] data_cut_ask = datas[0];
        if (peakorValleyIndex < 0 || peakorValleyIndex >= data_cut_ask[data_cut_ask.length - 1][0]) {
            return false;
        } else {
            double peakorValleyTime = datas_all[peakorValleyIndex][1];
            double ask_start_time = data_cut_ask[0][1];
            double ask_end_time = data_cut_ask[data_cut_ask.length - 1][1];
            return peakorValleyTime >= ask_start_time && peakorValleyTime <= ask_end_time;
        }
    }

    // 判断波峰或波谷是否在回答窗口时间内
    public static boolean isPointInAnswerWindow(double[][][] datas, int peakorValleyIndex, double[][] datas_all) {
        double[][] data_cut_answer = datas[1];
        if (peakorValleyIndex < 0 || peakorValleyIndex >= data_cut_answer[data_cut_answer.length - 1][0]) {
            return false;
        } else {
            double peakorValleyTime = datas_all[peakorValleyIndex][1];
            double ask_start_time = data_cut_answer[0][1];
            double ask_end_time = data_cut_answer[data_cut_answer.length - 1][1];
            return peakorValleyTime >= ask_start_time && peakorValleyTime <= ask_end_time;
        }
    }

    // 判断波峰或波谷是否在有效计分窗口时间内
    public static boolean isPointInScoreWindow(double[][][] datas, int pointIndex, double[][] datas_all) {
        double[][] data_cut_answer = datas[1];
        if (data_cut_answer.length == 0) {
            return false;
        } else {
            if (pointIndex < 0 || pointIndex >= data_cut_answer[data_cut_answer.length - 1][0]) {
                return false;
            } else {
                double pointTime = datas_all[pointIndex][1];
                double ask_start_time = data_cut_answer[0][1];
                double end_time = ask_start_time + 5000;
                return pointTime >= ask_start_time && pointTime <= end_time;
            }
        }
    }

    // 图谱评分
    public static double peakValleyJudge(double[][][] datas, ArrayList<Integer> peaks, ArrayList<Integer> valleys,
                                         double[][] datas_all) {
        boolean isPeakInAskWindow = false;
        boolean isValleyInAskWindow = false;
        boolean isPeakInScoreWindow = false;
        boolean isValleyInScoreWindow = false;
        double score = 0;

        for (int i = 0; i < peaks.size(); i++) {
            isPeakInAskWindow = isPointInAskWindow(datas, peaks.get(i), datas_all);
            // 如果波峰不在询问窗口内, 则判断是否在计分窗口内
            if (!isPeakInAskWindow) {
                isPeakInScoreWindow = isPointInScoreWindow(datas, peaks.get(i), datas_all);
                // 如果波峰在计分窗口内，则判断左边的波谷是否在计分窗口内或询问窗口内
                if (isPeakInScoreWindow) {
                    for (int j = 0; j < valleys.size(); j++) {
                        if (valleys.get(j) < peaks.get(i) && valleys.get(j + 1) > peaks.get(i)) {
                            isValleyInAskWindow = isPointInAskWindow(datas, valleys.get(j), datas_all);
                            isValleyInScoreWindow = isPointInScoreWindow(datas, valleys.get(j), datas_all);
                            // 如果波谷在计分窗口内或者询问窗口内，则计算分数
                            if (isValleyInAskWindow || isValleyInScoreWindow) {
                                score = datas_all[peaks.get(i)][5] - datas_all[valleys.get(j)][5];
                            }
                        }
                    }
                } else {
                    // 如果波峰不在计分窗口内，也不在询问窗口内，则说明没有反应
                    if (score <= 0.001) {
                        score = 0.001;

                    }
                }
            } else {
                // 如果波峰在询问窗口内，则看右边波峰是否在回答窗口内
                boolean isPeakInAskWindow_right = isPointInScoreWindow(datas, peaks.get(i + 1), datas_all);
                // 如果右边波峰在回答窗口内，则计算分数，计算分数前要计算左边波谷的位置
                if (isPeakInAskWindow_right) {
                    for (int j = 0; j < valleys.size(); j++) {
                        if (valleys.get(j) < peaks.get(i + 1) && valleys.get(j + 1) > peaks.get(i + 1)
                                && valleys.get(j) > peaks.get(i)) {
                            score = datas_all[peaks.get(i + 1)][5] - datas_all[valleys.get(j)][5];
                        }
                    }
                } else {
                    // 如果右边波峰不在回答窗口内，则说明没有反应
                    if (score <= 0.001) {
                        score = 0.001;

                    }
                }
            }
        }
        return score;

    }

    // 根据每一段的开始时间和结束时间截取图谱数据并计算每一段图谱的分数
    public static ArrayList<Double> scoreCalculator(double[][] datas, ArrayList<Integer> peaks,
                                                    ArrayList<Integer> valleys) {
        double startTime = getStartTime(datas);
        double endTime = getEndTime(datas);
        double[][][] datas_cut = StartEnddataCut(datas, startTime, endTime);
        ArrayList<Double> scores = new ArrayList<>();
        while (datas_cut[2].length > 1) {
            double[][] restdata = datas_cut[2];
            double score = peakValleyJudge(datas_cut, peaks, valleys, datas);
            startTime = getStartTime(restdata);
            endTime = getEndTime(restdata);
            datas_cut = StartEnddataCut(restdata, startTime, endTime);
            scores.add(score);
        }
        return scores;
    }


    // 对每段图谱的分数进行排序，
    public static double scoreIc (ArrayList<Double> score) {
        score.sort(Comparator.reverseOrder());
        int middle = (score.size()+1) / 2;
        return score.get(middle);
    }


    // 计算每道题目的相关系数
    public static ArrayList<Integer> Rrs (ArrayList<Double> scores, double Ic) {
        ArrayList<Integer> Rrs = new ArrayList<>();
        for (Double score : scores) {
            int Rr = RrCalculator(score, Ic);
            Rrs.add(Rr);
        }
        return Rrs;
    }


    // 计算不通过概率
    // S: 本题总得分
    // 输出P_unpass: 不通过概率
    public static double unpassProbabilityCalculator(Integer S) {
        double P_unpass;
        if (S == -3) {
            P_unpass = 99.9;
        } else {
            P_unpass = 50.0 - 5 * Math.pow(S, 3) / 6 + 0.18 * Math.pow(S, 2) - 9.36 * S;
        }
        return P_unpass;
    }

    // 计算通过概率
    // S：本题总得分
    // 输出P_pass: 通过概率
    public static double passProbabilityCalculator(Integer S) {
        double P_pass = 0;
        if (S == 3) {
            P_pass = 99.9;
        } else {
            P_pass = 5.0 * Math.pow(S, 3) / 6 - 0.18 * Math.pow(S, 2) + 9.36 * S + 52.14;
        }
        return P_pass;
    }


    // 计算每道题目的通过概率
    public static ArrayList<Double> PassProbabilitys (ArrayList<Integer> SS) {
        ArrayList<Double> passProbabilitys = new ArrayList<>();
        for (Integer s : SS) {
            double passProbability = passProbabilityCalculator(s);
            passProbabilitys.add(passProbability);
        }
        return passProbabilitys;
    }


    // 计算每道题目的通过概率
    public static ArrayList<Double> unPassProbabilitys (ArrayList<Integer> SS) {
        ArrayList<Double> unPassProbabilitys = new ArrayList<>();
        for (Integer s : SS) {
            double unPassProbability = unpassProbabilityCalculator(s);
            unPassProbabilitys.add(unPassProbability);
        }
        return unPassProbabilitys;
    }


    // L值计算
    // S:总分
    // P_pass: 通过率
    // P_unpass: 不通过率
    // alpah: 假阳性率, 默认值0, 0~1之间, 在算法A配置表中修改
    // beta: 假阴性率, 默认值0, 0~1之间, 在算法A配置表中修改
    // question_type: 题目类型, 包括CQT和CIT
    // 输出L数组: L[0]是L有罪, L[1]是L无辜
    public static double[] LValueCalculator(double S, double P_pass, double P_unpass, double alpha, double beta,
                                            String question_type, double[] Lpre, int n) {
        double[] L = {0,0};
        if (Objects.equals(question_type, "CQT")) {
            if (S < 0) {
                Lpre[0] = 2.0 * P_unpass / (1.0 + 2.0 * alpha);
                Lpre[1] = 1;
            } else {
                Lpre[0] = 1;
                Lpre[1] = 2.0 * P_pass / (1.0 + 2.0 * beta);
            }
        } else if (Objects.equals(question_type, "CIT")) {
            if (Lpre[0] > 1 && Lpre[1] == 1) {
                Lpre[0] = Lpre[0] * n;
            } else if (Lpre[1] > 1 && Lpre[0] == 1) {
                Lpre[1] = Lpre[1] * n;
            } else {
                System.out.print("wrong whit L value");
            }
        }

        return L;
    }


    // 计算每道题的L值
    public static ArrayList<Double[]> allLValueCalculator(ArrayList<Double> SS, ArrayList<Double> P_pass,
                                                          ArrayList<Double> P_unpass, double alpha, double beta,
                                                          ArrayList<String> question_types, ArrayList<Double[]> LS) {
        int n = SS.size();
        ArrayList<Double[]> allLValues = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            double[] Lpre = Arrays.stream(LS.get(i)).mapToDouble(Double::doubleValue).toArray();
            double[] L = LValueCalculator(SS.get(i), P_pass.get(i), P_unpass.get(i), alpha, beta, question_types.get(i), Lpre, n);
            Double[] arrayL = Arrays.stream(L).boxed().toArray(Double[]::new); // 转换为Double数组
            allLValues.add(arrayL);
        }
        return allLValues;
    }



    // 计算L联合概率
    // L: 测试过程中每次的L值合集,其中L[i][0]是L有罪, L[i][1]是L无辜;
    // 输出L_WOE2维数组: L联合概率, 其中L_WOE[i][0]是L_WOE有罪, L_WOE[i][1]是L_WOE无罪.数组的最后一个元素是最终结果
    public static double[][] L_WOE_Calculator(double[][] L) {
        int m = L.length;
        double[][] L_WOE = new double[m][2];
        L_WOE[0] = L[0];
        for (int i = 1; i < m; i++) {
            L_WOE[i][0] = L[i][0] * L_WOE[i - 1][0];
            L_WOE[i][1] = L[i][1] * L_WOE[i - 1][1];
        }
        return L_WOE;
    }

    // 计算WOE
    // L_WOE: L联合概率, 2维数组, 其中L_WOE[i][0]是L_WOE有罪, L_WOE[i][1]是L_WOE无罪.数组的最后一个元素是最终结果
    // 输出WOE
    public static double WOE_Calculator(double[][] L_WOE) {
        int m = L_WOE.length - 1;
        return L_WOE[m][0] / L_WOE[m][1];
    }

    // 计算CAI
    // WOE:
    // 输出CAI
    public static double CAI_Calculator(double WOE) {
        return 1 / WOE;
    }





    // 读取excel文件
    public static double[][] readExcel(String filePath) {
        double[][] data = null;
        try (FileInputStream fis = new FileInputStream(new File(filePath));
             Workbook workbook = new XSSFWorkbook(fis)) {
            Sheet sheet = workbook.getSheetAt(0);
            int rowCount = sheet.getLastRowNum() + 1;
            int colCount = sheet.getRow(rowCount - 1).getLastCellNum();
            // System.out.print(colCount);
            // rowCount-4是因为前四行是表头
            data = new double[rowCount - 4][colCount];
            for (int i = 4; i < rowCount; i++) {
                Row row = sheet.getRow(i);
                for (int j = 0; j < colCount; j++) {
                    Cell cell = row.getCell(j);
                    if (cell != null) {
                        if (j == 2) {
                            cell.setCellType(CellType.STRING);
                            String temp = row.getCell(j).getStringCellValue();
                            if (temp.contains("开始")) {
                                data[i - 4][j] = 11;
                            } else if (temp.contains("结束")) {
                                data[i - 4][j] = 22;
                            }
                        } else {
                            data[i - 4][j] = cell.getNumericCellValue();
                        }

                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return data;
    }

    public static void main(String[] args) {
        // 读取excel文件
        String filePath = "data_CQT003_001_001.xlsx";
        double[][] excelData = readExcel(filePath);
        for (double[] excelDatum : excelData) {
            for (double v : excelDatum) {
                System.out.print(v + " ");
            }
            System.out.println();
        }

        // 提取皮电数据
        double[] skinData = new double[excelData.length];
        // double[] testData = new double[500];
        for (int i = 0; i < excelData.length; i++) {
            skinData[i] = excelData[i][5];
        }
        // testData = Arrays.copyOfRange(skinData, 0, 500);
        // // 寻找波峰波谷
        // ArrayList<Integer> peakIndices = findPeakorValley(testData, null, true);
        // ArrayList<Integer> valleyIndices = findPeakorValley(skinData, null, false);
        // System.out.println(peakIndices.size());
        // for (int i = 0; i < peakIndices.size(); i++) {
        // System.out.print(peakIndices.get(i) + " ");
        // }
        // System.out.println();
        // for (int i = 0; i < valleyIndices.size(); i++) {
        // System.out.print(valleyIndices.get(i) + " ");
        // }

        // 寻找波峰
        ArrayList<Integer> peakIndices_2 = PeakDetector.detectPeaks(skinData, 200, 20);
        System.out.println("检测到的波峰位置：" + peakIndices_2);
        // System.out.println("对应的波峰值：");
        // for (int index : peakIndices_2) {
        // System.out.printf("位置 %d: %.1f\n", index, skinData[index]);
        // }
        // 寻找波谷
        ArrayList<Integer> valleyIndices_2 = ValleyDetector.detectValleys(skinData, 100, 20);
        System.out.println("检测到的波谷位置：" + valleyIndices_2);

        // 计算图谱评分
        ArrayList<Double> scores = scoreCalculator(excelData, peakIndices_2, valleyIndices_2);
        System.out.println("图谱评分：" + scores);

        // 计算Ic, Ic是指准绳问题的振幅大小。有效计分窗口内，最低点到最高点的高度。
        double Ic = scoreIc(scores);
        System.out.println("准绳问题Ic = " + Ic);

        // Ir是指相关问题的振幅大小。有效计分窗口内，最低点到最高点的高度。即Scores
        // 计算所有题目的Rr， 即相关系数
        ArrayList<Integer> Rrs = Rrs(scores, Ic);
        System.out.println("相关系数： " + Rrs);

        // 测试的预设值, Rr值组成的矩阵,实际的Rr值应由计算得出
        Integer[] RrArrays = Rrs.toArray(new Integer[0]);
        int[] intRrs = Arrays.stream(RrArrays).mapToInt(Integer::intValue).toArray();

        // 以下是假设数据，用来测试算法
        int[][] A = { { -1, 0, -1 }, { -1, 0, -3 }, { -2, 0, -2 } };;
        // 预设值, 生理参量权重分配表, 实际值应从数据库中获取
        double[][] B = { { 0.2, 0.1, 0.7 }, { 0.2, 0.1, 0.7 }, { 0.2, 0.1, 0.7 } };

        // 生理参量加权得分, 注意该矩阵乘法不是典型的矩阵乘法
        double[] C = matrixMultiply(A, B);
        System.out.println("生理参量加权得分： ");
        for (double v : C) {
            System.out.print(v + " ");
        }

        // 预设值, 每遍得分权重分配表, 实际值应从数据库中获取
        double[] B2 = { 0.2, 0.4, 0.4 };

        // 计算本题总分
        double S = arrayMultiply(C, B2);
        System.out.print("总得分: " + S);

        // 计算每道题的通过概率
        ArrayList<Double> P_passes = PassProbabilitys(Rrs);
        System.out.println("通过概率： " + P_passes);

        // 计算每道题的通过概率
        ArrayList<Double> P_unpasses = unPassProbabilitys(Rrs);
        System.out.println("不通过概率： " + P_unpasses);

        // 计算L值
    }

}