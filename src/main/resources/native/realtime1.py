import time
import numpy as np
from scipy.signal import convolve, iirnotch, medfilt, spectrogram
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


fs = 25
nyq = 0.5 * fs
low = lowcut / nyq
high = highcut / nyq
order = 2
b, a = butter(order, [low, high], btype='band')
zi = lfilter_zi(b, a)  # 初始滤波器状态
def process(chunk):
       filtered, self.zi = lfilter(b, a, chunk, zi)
       return filtered
