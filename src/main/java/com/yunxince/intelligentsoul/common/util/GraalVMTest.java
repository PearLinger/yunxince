//package com.yunxince.intelligentsoul.common.util;
//
//import org.graalvm.polyglot.Context;
//import org.graalvm.polyglot.Engine;
//import org.graalvm.polyglot.Value;
//
//import org.graalvm.polyglot.Context;
//import org.graalvm.polyglot.Value;
//
//import java.io.BufferedReader;
//import java.io.IOException;
//import java.io.InputStreamReader;
//import java.io.OutputStream;
//import java.util.Arrays;
//
//public class GraalVMTest {
//    private static Context context;
//
//    public static void main(String[] args) throws IOException, InterruptedException {
//        // 构建Python命令
//        // 准备输入数据
//        double[] signal = new double[]{0.487234,
//                0.502112,
//                0.518991,
//                0.533245,
//                0.544332,
//                0.552549,
//                0.557231,
//                0.558574,
//                0.556789,
//                0.551234,
//                0.542112,
//                0.530245,
//                0.516332,
//                0.500549,
//                0.483231,
//                0.464574,
//                0.445234,
//                0.425312,
//                0.405549,
//                0.386789,
//                0.369234,
//                0.352312,
//                0.336574,
//                0.322234,
//                0.309312,
//                0.297549,
//                0.287231,
//                0.278574,
//                0.272234,
//                0.269312,
//                0.268549,
//                0.269231,
//                0.271574,
//                0.275234,
//                0.280312,
//                0.286549,
//                0.293231,
//                0.300574,
//                0.308234,
//                0.316312,
//                0.324549,
//                0.333231,
//                0.342574,
//                0.352234,
//                0.362312,
//                0.372549,
//                0.383231,
//                0.394574,
//                0.406234,
//                0.418312,
//                0.430549,
//                0.443231,
//                0.456574,
//                0.470234,
//                0.484312,
//                0.500549,
//                0.518231,
//                0.537574,
//                0.558234,
//                0.580312,
//                0.603549,
//                0.627231,
//                0.652574,
//                0.679234,
//                0.707312,
//                0.736549,
//                0.766231,
//                0.796574,
//                0.827234,
//                0.858312,
//                0.890549,
//                0.923231,
//                0.956574,
//                0.990234,
//                1.024312,
//                1.059549,
//                1.095231,
//                1.131574,
//                1.168234,
//                1.205312,
//                1.243549,
//                1.282231,
//                1.321574,
//                1.361234,
//                1.401312,
//                1.442549,
//                1.484231,
//                1.526574,
//                1.570234,
//                1.614312,
//                1.659549,
//                1.705231,
//                1.7};
//        String inputData = String.join(",", Arrays.toString(signal));
//        ProcessBuilder pb = new ProcessBuilder("python", "D:\\workspace\\yunzice1\\IntelligentSoul-Backend\\intelligent-soul\\src\\main\\resources\\native\\realtime1.py");
//
//        pb.redirectErrorStream(true);
//
//
//        // 启动进程
//
//        Process process = pb.start();
//
//
//        // 写入输入数据
//
//        OutputStream stdin = process.getOutputStream();
//
//        stdin.write(inputData.getBytes());
//
//        stdin.flush();
//
//        stdin.close();
//
//
//        // 读取输出结果
//
//        BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
//
//        String line = reader.readLine();
//
//        System.out.println("Result: " + line);
//
//
//        // 等待进程结束
//
//        int exitCode = process.waitFor();
//
//        System.out.println("Exit code: " + exitCode);
//    }
//}
