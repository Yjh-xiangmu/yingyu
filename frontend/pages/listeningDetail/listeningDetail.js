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
    wx.setInnerAudioOption({ obeyMuteSwitch: false }); // 突破静音

    const currentListening = wx.getStorageSync('currentListeningMaterial');
    if (currentListening) {
      const parsedData = JSON.parse(currentListening.subtitlesJson);
      this.setData({ 
        material: currentListening,
        listenData: parsedData 
      });
      
      // 没有任何花里胡哨，直接把真实的 MP3 链接塞给播放器！
      innerAudioContext.src = currentListening.audioUrl;
    }

    // 播完自动停止
    innerAudioContext.onEnded(() => {
      this.setData({ isPlaying: false }); 
      wx.showToast({ title: '听力播放完毕', icon: 'success' });
    });
    
    // 真实的音频链接，基本不可能报错
    innerAudioContext.onError((res) => {
      console.error('音频加载失败:', res);
      wx.showToast({ title: '音频加载失败，请检查网络', icon: 'none' });
      this.setData({ isPlaying: false });
    });
  },

  onUnload() {
    innerAudioContext.stop(); 
  },

  togglePlay() {
    if (this.data.isPlaying) {
      innerAudioContext.pause();
      this.setData({ isPlaying: false });
    } else {
      innerAudioContext.play();
      this.setData({ isPlaying: true });
    }
  },

  selectOption(e) {
    if (this.data.showResult) return; 
    this.setData({ selectedAnswer: e.currentTarget.dataset.opt });
  },

  submitAnswer() {
    this.setData({ showResult: true });
    wx.pageScrollTo({ scrollTop: 800, duration: 300 });
  }
})