
from scipy.signal import butter, lfilter, lfilter_zi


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

# 初始化组件
rt_filter = RealTimeFilter(fs=25)