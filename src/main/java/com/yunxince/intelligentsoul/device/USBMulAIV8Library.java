package com.yunxince.intelligentsoul.device;

import com.sun.jna.Library;
import com.sun.jna.Native;
import com.sun.jna.Pointer;
//31
public interface USBMulAIV8Library extends Library {



    // 这里使用绝对路径加载
    //USBMulAIV8Library LIBRARY = Native.load("native/XinYuShareLib.dll", USBMulAIV8Library.class);
    USBMulAIV8Library LIBRARY = Native.load("native/Windows_ShareLib.dll", USBMulAIV8Library.class);

//    void GSR_init();

    void lying_init();

//    void USBMulAIV8_TransData(byte[] data, int dataLen, Pointer ir, Pointer red, Pointer resp, Pointer move, Pointer gsr, Pointer temp);


//    void GSR_TransData(byte[] data, int dataLen, Pointer res);

//    void lying_data_trans(unsigned char* data, int dataLen, double* IR, double* Red, double*GSR,double* SR, double* SC, double* Resp, double* Pressure);

    void lying_data_trans(byte[] data, int dataLen, Pointer ir, Pointer red, Pointer skinCond, Pointer skinR, Pointer skinD, Pointer resp, Pointer pressure, Pointer updatedSkinC);


//    void GSR_StartCalibration();


//    void GSR_StartCollect();

//    void GSR_setFilterCutOff(double c);

    void lying_set_FilterType(int filterType);

    int lying_get_EleOffState();


//    void GSR_Close();

    void lying_close();


  /*  *//*
     * 初始化，使用前务必先调用一次
     *//*
    __declspec(dllexport) void lying_init();

    *//*
     * 数据解析
     * 输入：
     * data 170字节一帧，包含帧头FFF6
     * dataLen 固定170
     * 输出：
     * IR 红外脉搏波，初始化长度20的零数组
     * Red 红光脉搏波，初始化长度20的零数组
     * GSR 皮电，初始化长度8的零数组
     * SR 皮阻，初始化长度8的零数组
     * SC 皮导，初始化长度8的零数组
     * Resp 呼吸，初始化长度8的零数组
     * Pressure 压力，初始化长度8的零数组 动作传感器
     *//*
    __declspec(dllexport) void lying_data_trans(unsigned char* data, int dataLen, double* IR, double* Red, double*GSR,double* SR, double* SC, double* Resp, double* Pressure);

    *//*
     * 获取皮电电极脱落状态
     * 真-电极脱落，假-电极未脱落
     *//*
    __declspec(dllexport) int lying_get_EleOffState();

    *//*
     * 设置滤波类型
     * 1-滤波显示，默认是滤波显示
     * 0-原始信号显示
     *//*
    __declspec(dllexport) void lying_set_FilterType(int filterType);

    *//*
     * 使用完后调用，释放资源
     *//*
    __declspec(dllexport) void lying_close();*/



}
