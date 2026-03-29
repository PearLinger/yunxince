import time
import numpy as np
from scipy.signal import convolve, iirnotch, medfilt, spectrogram

def simulate_realtime_data(signal, chunk_size=100, delay=0.04):
    """模拟实时数据流生成器"""
    n = 0
    while n < len(signal):
        yield signal[n:n+chunk_size]
        n += chunk_size
        time.sleep(delay)  # 模拟采样延迟


from scipy.signal import butter, lfilter, lfilter_zi


def notch_filter(data, freq=20.0, fs=50.0, quality=30.0):
    """二阶IIR陷波滤波器"""
    nyquist = 0.5 * fs
    freq_normalized = freq / nyquist
    b, a = iirnotch(freq_normalized, quality)
    return lfilter(b, a, data)

def gaussian_kernel_1d(kernel_size=5, sigma=1.0):
    """
    生成一维高斯滤波核
    参数：
        kernel_size: 滤波核大小（必须为奇数）
        sigma: 高斯分布的标准差
    返回：
        归一化的高斯核数组
    """
    if kernel_size % 2 == 0:
        raise ValueError("Kernel size must be odd number")

    # 生成高斯核
    x = np.linspace(-sigma * 3, sigma * 3, kernel_size)
    kernel = np.exp(-x ** 2 / (2 * sigma ** 2)) / (sigma * np.sqrt(2 * np.pi))
    return kernel / kernel.sum()  # 归一化


def gaussian_filter_1d(data, sigma=1.0, kernel_size=5):
    """
    一维高斯滤波
    参数：
        data: 输入的一维数据
        sigma: 高斯核标准差
        kernel_size: 滤波核大小（必须为奇数）
    返回：
        滤波后的数据
    """
    kernel = gaussian_kernel_1d(kernel_size, sigma)
    # 使用卷积实现滤波，边界处理采用镜像模式
    return convolve(data, kernel, mode='same')


class RealTimeFilter:
    """实时带通滤波器（0.05-5Hz）"""
    def __init__(self, lowcut=1, highcut=10, fs=25, order=2):
        nyq = 0.5 * fs
        low = lowcut / nyq
        high = highcut / nyq
        b, a = butter(order, [low, high], btype='band')
        self.b = b
        self.a = a
        self.zi = lfilter_zi(b, a)  # 初始滤波器状态

    def process(self, chunk):
        filtered, self.zi = lfilter(self.b, self.a, chunk, zi=self.zi)
        return filtered


def realtime_scr_detect(phasic_signal, threshold=0.05):
    """实时SCR事件检测"""
    scr_peaks = []
    for i in range(1, len(phasic_signal)):
        if phasic_signal[i] > threshold and phasic_signal[i] > phasic_signal[i-1]:
            scr_peaks.append(i)
    return scr_peaks

def compute_scl(tonic_signal, window_sec=5, fs=100):
    """滑动窗口SCL计算"""
    window_size = window_sec * fs
    return np.convolve(tonic_signal, np.ones(window_size)/window_size, mode='valid')


import matplotlib.pyplot as plt
from matplotlib.animation import FuncAnimation


# 初始化组件
rt_filter = RealTimeFilter(fs=25)

x = np.linspace(0, 4 * np.pi, 500)
filename = 'data.txt'  # 替换为你的txt文件路径
with open(filename, 'r') as file:
    lines = file.readlines()[:2000]  # 只读取前 20000 行

    # 提取倒数第三个值并过滤掉 null
values = []
i = 0
for line in lines:
    columns = line.strip().split(',')  # 去除换行符并按逗号分割
    if columns[0] != 'null': # 确保有足够的列且倒数第三个值不为 null
        if len(values) > 0:
            values.append((0.01*float(columns[0])+0.99*values[-1]))
        else:
            values.append(float(columns[0]))
# 启动动画
# ani = FuncAnimation(rt_plot.fig, rt_plot.update, interval=25, blit=True)
data_generator = simulate_realtime_data(values, chunk_size=10)
# 主循环
filtervalues = []
for i in range(0, len(values)):
    # 1. 滤波处理
    chunk = values[i:i+25]
    filtered_chunk = rt_filter.process(chunk)
    print(filtered_chunk)
    # gaussian_filter_1d(chunk, sigma=0.5, kernel_size=7)
    if i == 0:
        filtervalues.append(filtered_chunk[0])
    else:
        # 平方是为了放大差距，加3是调整整体的位置
        # filtervalues.append(np.mean(3+np.abs(filtered_chunk))*(3+np.mean(np.abs(filtered_chunk))))
        # 加8是调整整体的位置
        filtervalues.append(np.mean(np.abs(filtered_chunk)) + 8)



plt.figure(figsize=(10, 6))
# plt.plot(x, clean_data, 'g-', lw=2, label='原始信号')
plt.plot(x, values[400:900], 'b.', alpha=0.4, label='带噪信号')
plt.plot(x, filtervalues[400:900], 'r-', lw=2, label='滤波后信号')
# plt.title("一维高斯滤波效果演示 (σ=1, kernel_size=51)", fontsize=12)
# plt.xlabel("时间/位置", fontsize=10)
# plt.ylabel("幅值", fontsize=10)
plt.legend()
plt.grid(True, alpha=0.3)
plt.tight_layout()
plt.show()