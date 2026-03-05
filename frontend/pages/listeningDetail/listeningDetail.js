// 创建微信官方原生音频播放器
const innerAudioContext = wx.createInnerAudioContext();

Page({
  data: {
    material: null,
    listenData: null,
    isPlaying: false,
    selectedAnswer: '',
    showResult: false
  },

  onLoad() {
    // 突破静音键限制（即使手机开了静音模式也能播）
    wx.setInnerAudioOption({ obeyMuteSwitch: false }); 

    const currentListening = wx.getStorageSync('currentListeningMaterial');
    if (currentListening) {
      // 解析我们在后台填入的听力题目、原文和解析
      const parsedData = JSON.parse(currentListening.subtitlesJson);
      this.setData({ 
        material: currentListening,
        listenData: parsedData 
      });
      
      // 【核心】：直接把真实的 MP3 链接塞给播放器！就是这么简单粗暴！
      innerAudioContext.src = currentListening.audioUrl;
    }

    // 监听：播完自动停止并重置按钮状态
    innerAudioContext.onEnded(() => {
      this.setData({ isPlaying: false }); 
      wx.showToast({ title: '听力播放完毕', icon: 'success' });
    });
    
    // 监听：如果网络不好或链接有误的报错
    innerAudioContext.onError((res) => {
      console.error('音频加载失败:', res);
      wx.showToast({ title: '音频加载失败，请检查网络', icon: 'none' });
      this.setData({ isPlaying: false });
    });
  },

  onUnload() {
    // 退出页面时一定要停止播放，否则会在后台一直响
    innerAudioContext.stop(); 
  },

  // 播放/暂停的切换逻辑
  togglePlay() {
    if (this.data.isPlaying) {
      innerAudioContext.pause();
      this.setData({ isPlaying: false });
    } else {
      innerAudioContext.play();
      this.setData({ isPlaying: true });
    }
  },

  // 选择选项
  selectOption(e) {
    if (this.data.showResult) return; // 提交后不可再改
    this.setData({ selectedAnswer: e.currentTarget.dataset.opt });
  },

  // 提交答案，显示解析
  submitAnswer() {
    this.setData({ showResult: true });
    wx.pageScrollTo({ scrollTop: 800, duration: 300 }); // 自动滚到底部看解析
  }
})