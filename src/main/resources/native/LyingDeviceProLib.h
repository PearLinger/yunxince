#include "../Config.h"
/*
*  说谎议
* 串口波特率：115200
* 数据开启传输指令：0x31;
* 数据停止传输指令：0x32;
* 校准指令：0xB1
* 人体测量指令：0xB2
* 
* 开启传输指令，佩戴好皮电传感器发送校准指令，等待2-3秒之后记录SR的数值，记录1秒钟的数据取平均值v
* 然后开启人体测量指令，SR值乘以50/v得到校准之后的SR值
*/
#if LyingLib
extern "C"
{
	/*
	* 初始化，使用前务必先调用一次
	*/
	__declspec(dllexport) void lying_init();

	/*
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
	* Pressure 压力，初始化长度8的零数组
	*/
	__declspec(dllexport) void lying_data_trans(unsigned char* data, int dataLen, double* IR, double* Red, double*GSR,double* SR, double* SC, double* Resp, double* Pressure);

	/*
	* 获取皮电电极脱落状态
	* 真-电极脱落，假-电极未脱落
	*/
	__declspec(dllexport) int lying_get_EleOffState();

	/*
	* 设置滤波类型
	* 1-滤波显示，默认是滤波显示
	* 0-原始信号显示
	*/
	__declspec(dllexport) void lying_set_FilterType(int filterType);

	/*
	* 使用完后调用，释放资源
	*/
	__declspec(dllexport) void lying_close();

}
#endif
