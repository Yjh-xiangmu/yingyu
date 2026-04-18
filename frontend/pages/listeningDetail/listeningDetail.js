const innerAudioContext = wx.createInnerAudioContext();
const app = getApp();

Page({
  data: {
    material: null,
    listenData: null,
    isPlaying: false,
    isLoading: false,
    selectedAnswer: '',
    showResult: false,
    finalAudioUrl: '',
    commentList: [], // 评论列表
    commentContent: '' // 输入框
  },

  onLoad() {
    wx.setInnerAudioOption({ obeyMuteSwitch: false });

    const currentListening = wx.getStorageSync('currentListeningMaterial');
    if (currentListening) {
      let parsedData = {};
      try {
        parsedData = JSON.parse(currentListening.subtitlesJson);
      } catch (e) {
        console.error('subtitlesJson 解析失败', e);
      }

      const finalAudioUrl = this.fixAudioUrl(currentListening.audioUrl);
      
      this.setData({
        material: currentListening,
        listenData: parsedData,
        finalAudioUrl: finalAudioUrl
      });

      if (finalAudioUrl) {
        innerAudioContext.src = finalAudioUrl;
      }

      // 页面加载时拉取评论
      this.fetchComments(currentListening.id);

    } else {
      wx.showToast({ title: '听力数据丢失', icon: 'error' });
      setTimeout(() => { wx.navigateBack(); }, 1500);
    }

    innerAudioContext.onPlay(() => this.setData({ isPlaying: true, isLoading: false }));
    innerAudioContext.onPause(() => this.setData({ isPlaying: false }));
    innerAudioContext.onStop(() => this.setData({ isPlaying: false, isLoading: false }));
    innerAudioContext.onWaiting(() => this.setData({ isLoading: true }));
    innerAudioContext.onEnded(() => {
      this.setData({ isPlaying: false, isLoading: false });
      wx.showToast({ title: '听力播放完毕', icon: 'success' });
    });
    innerAudioContext.onError((res) => {
      this.setData({ isPlaying: false, isLoading: false });
    });
  },

  onUnload() {
    innerAudioContext.stop();
    innerAudioContext.destroy();
  },

  fixAudioUrl(url) {
    if (!url) return '';
    const baseUrl = app.globalData.baseUrl;
    if (url.startsWith('/uploads/')) return baseUrl + url;
    if (url.includes('localhost') || url.includes('127.0.0.1')) {
      return baseUrl + url.substring(url.indexOf('/uploads/'));
    }
    return url;
  },

  togglePlay() {
    if (!this.data.finalAudioUrl || this.data.isLoading) return;
    if (this.data.isPlaying) {
      innerAudioContext.pause();
    } else {
      innerAudioContext.src = this.data.finalAudioUrl;
      this.setData({ isLoading: true });
      innerAudioContext.play();
    }
  },

  selectOption(e) {
    if (this.data.showResult) return;
    this.setData({ selectedAnswer: e.currentTarget.dataset.opt });
  },

  submitAnswer() {
    this.setData({ showResult: true });
  },

  handleFavorite() {
    const user = wx.getStorageSync('user');
    if (!user || !user.id) {
      wx.showToast({ title: '请先登录', icon: 'none' });
      return;
    }

    const targetId = this.data.material.id || this.data.material.materialId;
    if(!targetId) return;

    wx.request({
      url: `${app.globalData.baseUrl}/api/interactive/favorite/add`,
      method: 'POST',
      data: {
        userId: user.id,
        targetId: targetId,
        targetType: 2 
      },
      success: (res) => {
        if (res.data.code === 200) {
          wx.showToast({ title: '收藏成功', icon: 'success' });
        } else {
          wx.showToast({ title: '收藏失败', icon: 'none' });
        }
      }
    });
  },

  // ================= 新增：拉取评论 =================
  fetchComments(targetId) {
    wx.request({
      url: `${app.globalData.baseUrl}/api/interactive/comment/list`,
      method: 'GET',
      data: {
        targetId: targetId,
        targetType: 2 // 2是听力
      },
      success: (res) => {
        if (res.data.code === 200) {
          let list = res.data.data.map(item => {
             if(item.createTime) item.createTime = item.createTime.replace('T', ' ').substring(0, 19);
             return item;
          });
          this.setData({ commentList: list });
        }
      }
    });
  },

  // ================= 新增：监听输入框 =================
  inputComment(e) {
    this.setData({ commentContent: e.detail.value });
  },

  // ================= 新增：提交评论 =================
  submitComment() {
    const content = this.data.commentContent;
    if (!content.trim()) {
      wx.showToast({ title: '写点什么吧', icon: 'none' });
      return;
    }

    const user = wx.getStorageSync('user');
    if (!user || !user.id) {
      wx.showToast({ title: '登录后才能评论哦', icon: 'none' });
      return;
    }

    const targetId = this.data.material.id || this.data.material.materialId;

    wx.request({
      url: `${app.globalData.baseUrl}/api/interactive/comment/add`,
      method: 'POST',
      data: {
        userId: user.id,
        targetId: targetId,
        targetType: 2,
        content: content
      },
      success: (res) => {
        if (res.data.code === 200) {
          wx.showToast({ title: '评论成功', icon: 'success' });
          this.setData({ commentContent: '' }); 
          this.fetchComments(targetId); 
        } else {
          wx.showToast({ title: '评论失败', icon: 'none' });
        }
      }
    });
  }
})