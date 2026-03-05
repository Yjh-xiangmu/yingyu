// 创建微信官方原生音频播放器
const innerAudioContext = wx.createInnerAudioContext();

// 获取 app 全局配置（用于拼接 baseUrl）
const app = getApp();

Page({
  data: {
    material: null,
    listenData: null,
    isPlaying: false,
    isLoading: false,
    selectedAnswer: '',
    showResult: false,
    finalAudioUrl: '' // 最终处理好的音频地址
  },

  onLoad() {
    // 突破静音键限制（即使手机开了静音模式也能播）
    wx.setInnerAudioOption({ obeyMuteSwitch: false });

    const currentListening = wx.getStorageSync('currentListeningMaterial');
    if (currentListening) {
      let parsedData = {};
      try {
        parsedData = JSON.parse(currentListening.subtitlesJson);
      } catch (e) {
        console.error('subtitlesJson 解析失败', e);
      }

      // ✅ 核心修复：无论数据库存的是什么格式，统一转换为正确的完整地址
      const finalAudioUrl = this.fixAudioUrl(currentListening.audioUrl);
      console.log('原始音频地址:', currentListening.audioUrl);
      console.log('修复后音频地址:', finalAudioUrl);

      this.setData({
        material: currentListening,
        listenData: parsedData,
        finalAudioUrl: finalAudioUrl
      });

      // 提前设置 src 让播放器预加载
      if (finalAudioUrl) {
        innerAudioContext.src = finalAudioUrl;
      }
    } else {
      wx.showToast({ title: '听力数据丢失', icon: 'error' });
      setTimeout(() => { wx.navigateBack(); }, 1500);
    }

    // 监听：开始播放
    innerAudioContext.onPlay(() => {
      this.setData({ isPlaying: true, isLoading: false });
    });

    // 监听：暂停
    innerAudioContext.onPause(() => {
      this.setData({ isPlaying: false });
    });

    // 监听：停止
    innerAudioContext.onStop(() => {
      this.setData({ isPlaying: false, isLoading: false });
    });

    // 监听：缓冲中
    innerAudioContext.onWaiting(() => {
      this.setData({ isLoading: true });
    });

    // 监听：播完自动重置
    innerAudioContext.onEnded(() => {
      this.setData({ isPlaying: false, isLoading: false });
      wx.showToast({ title: '听力播放完毕', icon: 'success' });
    });

    // 监听：出错
    innerAudioContext.onError((res) => {
      console.error('音频加载失败:', 'errCode:' + res.errCode, ', err:' + res.errMsg);
      wx.showToast({ title: '音频播放失败，请检查文件格式或网络', icon: 'none', duration: 3000 });
      this.setData({ isPlaying: false, isLoading: false });
    });
  },

  onUnload() {
    innerAudioContext.stop();
    innerAudioContext.destroy();
  },

  /**
   * ✅ 统一修复音频 URL 的方法
   * 处理以下几种情况：
   * 1. /uploads/xxx.mp3              → 拼上 baseUrl
   * 2. http://localhost:8080/...     → 替换为真实 baseUrl
   * 3. http://192.168.x.x:8080/...  → 直接使用
   */
  fixAudioUrl(url) {
    if (!url) return '';

    const baseUrl = app.globalData.baseUrl; // 如 http://192.168.10.105:8080

    // 情况1：相对路径，直接拼接
    if (url.startsWith('/uploads/')) {
      return baseUrl + url;
    }

    // 情况2：localhost 地址，替换成真实 IP
    if (url.includes('localhost') || url.includes('127.0.0.1')) {
      const uploadPath = url.substring(url.indexOf('/uploads/'));
      return baseUrl + uploadPath;
    }

    // 情况3：已经是正确的完整地址，直接使用
    return url;
  },

  // 播放/暂停切换
  togglePlay() {
    const audioUrl = this.data.finalAudioUrl;

    if (!audioUrl) {
      wx.showToast({ title: '暂无可播放的音频', icon: 'none' });
      return;
    }

    if (this.data.isLoading) return;

    if (this.data.isPlaying) {
      innerAudioContext.pause();
    } else {
      // 每次点播放都重新赋值 src，确保不丢失
      innerAudioContext.src = audioUrl;
      this.setData({ isLoading: true });
      innerAudioContext.play();
    }
  },

  // 选择选项
  selectOption(e) {
    if (this.data.showResult) return;
    this.setData({ selectedAnswer: e.currentTarget.dataset.opt });
  },

  // 提交答案
  submitAnswer() {
    this.setData({ showResult: true });
    wx.pageScrollTo({ scrollTop: 800, duration: 300 });
  }
})