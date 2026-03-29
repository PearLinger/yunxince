#pragma once
#include "../../Constant.h"

extern "C" 
{
	/*filterPassType,0-低通，1-高通，2-带通，3-带阻
	* SampleRate-信号采样率
	* fcf1 截止频率1，低通和高通的截止频率，带通和带阻的低截止频率
	* fcf2 截止频率2，对低通和高通无效，带通和带阻的高截止频率
	* 注意，fcf1<fcf2
	*/
	__declspec(dllexport) void ButtorWorthFilter_Design(int filterPassType, int SampleRate, double fcf1, double fcf2);
	
	/*
	* 单点滤波，返回滤波后的信号
	*/
	__declspec(dllexport) double ButtorWorthFilter_filter(double inpute);
	
	/*
	* 用完滤波释放资源
	*/
	__declspec(dllexport) void ButtorWorthFilter_Close();
}