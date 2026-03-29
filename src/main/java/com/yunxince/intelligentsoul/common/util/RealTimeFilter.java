package com.yunxince.intelligentsoul.common.util;

import org.apache.commons.math3.analysis.polynomials.PolynomialFunction;
import org.apache.commons.math3.complex.Complex;

import java.io.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class RealTimeFilter {

    private final double[] b; // 分子系数
    private final double[] a; // 分母系数
    private final double[] zi; // 滤波器初始状态

    /**
     * 构造一个实时带通滤波器（0.05-5Hz）
     *
     * @param lowcut  低截止频率
     * @param highcut 高截止频率
     * @param fs      采样率
     * @param order   滤波器阶数
     */
    public RealTimeFilter(double lowcut, double highcut, double fs, int order) {
        double nyquist = 0.5 * fs; // 奈奎斯特频率
        double low = lowcut / nyquist;
        double high = highcut / nyquist;

        // 设计 Butterworth 滤波器
        ButterworthFilter butterworth = new ButterworthFilter();
        butterworth.design(order, low, high);

        // 滤波器系数
        this.b = butterworth.getB();
        this.a = butterworth.getA();

        // 初始化滤波器状态 zi
        this.zi = calculateInitialConditions(b, a);
    }

    /**
     * 滤波输入信号块
     *
     * @param chunk 输入信号块
     * @return 滤波后的信号块
     */
    public double[] process(double[] chunk) {
        double[] filtered = new double[chunk.length];
        for (int i = 0; i < chunk.length; i++) {
            double input = chunk[i];
            filtered[i] = b[0] * input + zi[0];

            // 更新 zi 数组
            for (int j = 1; j < zi.length; j++) {
                if (j - 1 < b.length - 1 && j < a.length) { // 确保索引不越界
                    zi[j - 1] = b[j] * input - a[j] * filtered[i] + zi[j];
                }
            }

            // 移动 zi 数组
            System.arraycopy(zi, 0, zi, 1, zi.length - 1);
            zi[0] = b[0] * input - a[0] * filtered[i];
        }
        return filtered;
    }
//    public double[] process(double[] chunk) {
//        double[] filtered = new double[chunk.length];
//        for (int i = 0; i < chunk.length; i++) {
//            double input = chunk[i];
//            filtered[i] = b[0] * input + zi[0];
//            for (int j = 1; j < b.length; j++) {
//                zi[j - 1] = b[j] * input - a[j] * filtered[i] + zi[j];
//            }
//        }
//        return filtered;
//    }

    /**
     * 计算滤波器的初始状态 (zi)
     *
     * @param b 分子系数
     * @param a 分母系数
     * @return 初始状态数组
     */
    private double[] calculateInitialConditions(double[] b, double[] a) {
        double[] zi = new double[b.length - 1];
        for (int i = 0; i < zi.length; i++) {
            zi[i] = (b[i + 1] - a[i + 1]) / a[0];
        }
        return zi;
    }





    public static class ButterworthFilter {

        private double[] b; // 分子系数
        private double[] a; // 分母系数

        /**
         * 设计 Butterworth 带通滤波器
         *
         * @param order 滤波器阶数
         * @param low   低截止频率（归一化，0~1之间）
         * @param high  高截止频率（归一化，0~1之间）
         */
        public void design(int order, double low, double high) {
//            if (low <= 10 || high >= 1 || low >= high) {
//                throw new IllegalArgumentException("Invalid cutoff frequencies. Ensure 0 < low < high < 1.");
//            }

            // 计算低通滤波器的极点
            Complex[] poles = calculatePoles(order);

            // 将低通滤波器的极点映射到带通滤波器
            Complex[] bandPassPoles = mapToBandPass(poles, low, high);

            // 计算分母多项式 (a)
            PolynomialFunction denominator = calculatePolynomial(bandPassPoles);
            this.a = denominator.getCoefficients();

            // 计算分子多项式 (b) —— 假设带通滤波器的单位增益
            double gain = Math.pow(high - low, order); // 增益，与带宽相关
            this.b = new double[a.length]; // 确保 b 的长度与 a 相同
            this.b[0] = gain;
            Arrays.fill(this.b, 1, this.b.length, 0); // 将其他元素置为 0
        }
//        public void design(int order, double low, double high) {
//            if (low <= 0 || high >= 1 || low >= high) {
//                throw new IllegalArgumentException("Invalid cutoff frequencies. Ensure 0 < low < high < 1.");
//            }
//
//            // 计算低通滤波器的极点
//            Complex[] poles = calculatePoles(order);
//
//            // 将低通滤波器的极点映射到带通滤波器
//            Complex[] bandPassPoles = mapToBandPass(poles, low, high);
//
//            // 计算分母多项式 (a)
//            PolynomialFunction denominator = calculatePolynomial(bandPassPoles);
//            this.a = denominator.getCoefficients();
//
//            // 计算分子多项式 (b) —— 假设带通滤波器的单位增益
//            double gain = Math.pow(high - low, order); // 增益，与带宽相关
//            this.b = new double[this.a.length];
//            this.b[0] = gain;
//        }

        /**
         * 计算低通滤波器的极点
         *
         * @param order 滤波器阶数
         * @return 极点数组（复数形式）
         */
        private Complex[] calculatePoles(int order) {
            Complex[] poles = new Complex[order];
            for (int k = 0; k < order; k++) {
                double theta = Math.PI * (2.0 * k + 1) / (2.0 * order);
                poles[k] = new Complex(-Math.sin(theta), Math.cos(theta)); // 极点在单位圆上
            }
            return poles;
        }

        /**
         * 将低通滤波器的极点映射到带通滤波器的极点
         *
         * @param poles 原始极点
         * @param low   低截止频率（归一化）
         * @param high  高截止频率（归一化）
         * @return 映射后的带通极点
         */
        private Complex[] mapToBandPass(Complex[] poles, double low, double high) {
            double w0 = Math.PI * (high + low) / 2; // 中心频率
            double bw = Math.PI * (high - low); // 带宽

            List<Complex> bandPassPoles = new ArrayList<>();
            for (Complex pole : poles) {
                Complex term1 = pole.multiply(bw / 2);
                Complex term2 = new Complex(0, w0).exp();
                bandPassPoles.add(term1.multiply(term2)); // 映射到带通滤波器
                bandPassPoles.add(term1.multiply(term2.conjugate())); // 添加共轭极点
            }
            return bandPassPoles.toArray(new Complex[0]);
        }
//        private Complex[] mapToBandPass(Complex[] poles, double low, double high) {
//            double w0 = Math.PI * (high + low); // 中心频率
//            double bw = Math.PI * (high - low); // 带宽
//
//            List<Complex> bandPassPoles = new ArrayList<>();
//            for (Complex pole : poles) {
//                Complex term1 = pole.multiply(bw / 2.0);
//                Complex term2 = new Complex(0, w0).exp();
//                bandPassPoles.add(term1.add(term2)); // 映射到带通滤波器
//                bandPassPoles.add(term1.subtract(term2));
//            }
//            return bandPassPoles.toArray(new Complex[0]);
//        }

        /**
         * 从极点计算多项式
         *
         * @param poles 极点数组
         * @return 对应的多项式
         */
        private PolynomialFunction calculatePolynomial(Complex[] poles) {
            PolynomialFunction polynomial = new PolynomialFunction(new double[]{1.0}); // 常数多项式 1
            for (Complex pole : poles) {
                PolynomialFunction term = new PolynomialFunction(new double[]{1.0, -pole.getReal()});
                polynomial = polynomial.multiply(term);
            }
            return polynomial;
        }

        /**
         * 获取分子系数
         *
         * @return 分子系数
         */
        public double[] getB() {
            return b;
        }

        /**
         * 获取分母系数
         *
         * @return 分母系数
         */
        public double[] getA() {
            return a;
        }
    }

    // 测试代码
//    public static void main(String[] args) {
//        // 初始化滤波器
//        RealTimeFilter rtFilter = new RealTimeFilter(1, 10, 25, 2);
//
//        // 模拟一个输入信号：1Hz 正弦波 + 噪声
//            double fs = 25; // 采样率
//            int duration = 10; // 信号持续时间（秒）
//            int signalLength = (int) (fs * duration);
//            double[] signal = new double[signalLength];
//            for (int i = 0; i < signalLength; i++) {
//                double t = i / fs;
//                signal[i] = Math.sin(2 * Math.PI * 1 * t) + 0.5 * (Math.random() - 0.5); // 1Hz正弦波 + 噪声
//            }
//
//        // 分块处理（模拟实时信号处理）
//        int chunkSize = 50;
//        double[] filteredSignal = new double[signalLength];
//        for (int i = 0; i < signalLength; i += chunkSize) {
//            int end = Math.min(i + chunkSize, signalLength);
//            double[] chunk = Arrays.copyOfRange(signal, i, end);
//            double[] filteredChunk = rtFilter.process(chunk);
//            System.arraycopy(filteredChunk, 0, filteredSignal, i, filteredChunk.length);
//        }
//
//        // 输出结果
//        System.out.println("Original Signal: " + Arrays.toString(Arrays.copyOf(signal, 100)) + "...");
//        System.out.println("Filtered Signal: " + Arrays.toString(Arrays.copyOf(filteredSignal, 100)) + "...");
//    }

    // 修改后的测试代码
    public static void main(String[] args) {
        // 初始化滤波器参数
        double lowcut = 1.0;   // 低截止频率 (Hz)
        double highcut = 10.0; // 高截止频率 (Hz)
        double fs = 25.0;      // 采样率 (Hz)
        int order = 2;         // 滤波器阶数

        RealTimeFilter rtFilter = new RealTimeFilter(lowcut, highcut, fs, order);

        // 文件路径
        String filePath = "C:\\Users\\tang\\Desktop\\1347951719723569152_0.txt";

        // 读取文件中的数据
        double[] signal = readSignalFromFile(filePath);
        if (signal == null) {
            System.err.println("无法读取信号数据。请检查文件路径和格式。");
            return;
        }

        // 分块处理（模拟实时信号处理）
        int chunkSize = 50; // 每个块的大小
        double[] filteredSignal = new double[signal.length];
        int n = 0;
        for (int i = 0; i < signal.length; i += chunkSize) {

            int end = Math.min(i + chunkSize, signal.length);
            double[] chunk = Arrays.copyOfRange(signal, i, end);
            double[] filteredChunk = rtFilter.process(chunk);
            filteredSignal[n++] = calculateMeanAbsPlusEight(filteredChunk);
        }

        // 输出结果
        // 为了简洁，这里只打印前100个数据点
        System.out.println("原始信号前100个数据点: " + Arrays.toString(Arrays.copyOf(signal, 100)) + "...");
        System.out.println("滤波后信号前100个数据点: " + Arrays.toString(Arrays.copyOf(filteredSignal, 100)) + "...");

        // 可选：将滤波后的信号写入新文件
        String outputFilePath = "filtered_signal.txt";
        writeSignalToFile(filteredSignal, outputFilePath);
        System.out.println("滤波后的信号已写入文件: " + outputFilePath);
    }

    /**
     * 计算数组的平均绝对值并加上一个常数。
     *
     * @param chunk 输入的 double 数组
     * @return 平均绝对值加 8 的结果
     * @throws IllegalArgumentException 如果数组为空
     */
    public static double calculateMeanAbsPlusEight(double[] chunk) {
        if (chunk == null || chunk.length == 0) {
            throw new IllegalArgumentException("输入数组不能为空");
        }

        double sum = 0.0;
        for (double value : chunk) {
            sum += Math.abs(value);
        }

        double meanAbs = sum / chunk.length;
        return meanAbs + 8;
    }

    /**
     * 从文件中读取一列数据并返回一个 double 数组。
     *
     * @param filePath 文件路径
     * @return 包含文件中所有数据的 double 数组，如果读取失败则返回 null
     */
    private static double[] readSignalFromFile(String filePath) {
        List<Double> data = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (!line.isEmpty()) { // 跳过空行
                    String[] nums = line.split(",");
                    if (nums.length != 8) {
                        System.err.println("跳过无效行: " + line);
                        continue;
                    }
                    try {
                        double value = Double.parseDouble(nums[5]);
                        data.add(value);
                    } catch (NumberFormatException e) {
                        System.err.println("跳过无法解析的行: " + line);
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("读取文件时出错: " + e.getMessage());
            return null;
        }

        // 将 List<Double> 转换为 double[]
        double[] signal = new double[data.size()];
        for (int i = 0; i < data.size(); i++) {
            signal[i] = data.get(i);
        }

        return signal;
    }

    /**
     * 将信号数据写入文件。
     *
     * @param signal     信号数据数组
     * @param filePath   输出文件路径
     */
    private static void writeSignalToFile(double[] signal, String filePath) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(filePath))) {
            for (double value : signal) {
                bw.write(Double.toString(value));
                bw.newLine();
            }
        } catch (IOException e) {
            System.err.println("写入文件时出错: " + e.getMessage());
        }
    }

    // ... [保持 RealTimeFilter 和 ButterworthFilter 类的其余部分不变]

}

