#pragma once
#include "../Config.h"
/*
* 高精度皮电
* 波特率115200
* 向串口发送0xA1或者0xB1开始接收数据，发送0xA2停止接收数据
* 向串口发送0xB1开始校准，校准时长2-4秒钟即可,校准的时候需要佩戴传感器校准；
* 向串口发送0xB2开始采集人体皮电皮阻
*/

#if ACGSRLib
extern "C"
{
    /*
    * 初始化，调用一次
    */
    __declspec(dllexport) void GSR_init();
    /*
    * 数据解析
    * 每读取到5个字节为一帧输入到该api调用一次,帧头ee,帧尾ff
    * data 5字节数组
    * dataLen 5
    * res 初始化长度为2的零数组，调用后得到
        res[0]皮电
        res[1]皮阻
    */
    __declspec(dllexport) void GSR_TransData(unsigned char* data, int dataLen, double* res);

    /*
    * 开始校准，向串口发送0xB1之后调用一次
    */
    __declspec(dllexport) void GSR_StartCalibration();


    /*
    * 向串口发送0xB2调用一次,在发送0xB1之后4-5秒再发送0xB2
    */
    __declspec(dllexport) void GSR_StartCollect();

    /*
    * 设置滤波参数
    */
    __declspec(dllexport) void GSR_setFilterCutOff(double c);

    /*
    * 采集完毕调用一次
    */
    __declspec(dllexport) void GSR_Close();
}
#endif
