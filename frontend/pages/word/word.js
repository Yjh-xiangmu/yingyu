const app = getApp();

Page({
  data: {
    userId: null,
    categories: [],
    categoryIndex: 0,
    currentCategory: '',
    goalOptions: [10, 20, 50, 100],
    goalIndex: 1,
    dailyGoal: 20,

    stats: { todayLearned: 0, needReview: 0, remaining: 0 }, 
    
    studyState: 'home', 
    wordList: [],     
    currentIndex: 0,  
    currentWord: null, 
    learnStep: 1,     
    reviewList: [],   
    spellValue: '',   
    spellError: false,
    isSubmitting: false 
  },

  // 音频播放器实例
  audioCtx: null,

  onLoad() {
    // 页面加载时，初始化微信自带的音频播放器
    this.audioCtx = wx.createInnerAudioContext();
    this.audioCtx.obeyMuteSwitch = false; // 即使手机静音模式也能出声（可选）
  },

  onShow() {
    const user = wx.getStorageSync('user');
    if (!user) {
      wx.reLaunch({ url: '/pages/login/login' });
      return;
    }
    this.setData({ userId: user.id });

    if (this.data.studyState === 'home') {
      if (this.data.categories.length === 0) {
        this.fetchCategories(); 
      } else {
        this.fetchStats(); 
      }
    }
  },

  onUnload() {
    // 页面卸载时销毁播放器，释放内存
    if (this.audioCtx) {
      this.audioCtx.destroy();
    }
  },

  // -------- 发音核心逻辑 --------
  playAudio() {
    if (!this.data.currentWord || !this.data.currentWord.wordName) return;
    
    const word = this.data.currentWord.wordName;
    // 调用有道词典发音API：type=1为英音，type=2为美音
    this.audioCtx.src = `https://dict.youdao.com/dictvoice?audio=${word}&type=1`;
    this.audioCtx.play();
  },

  // -----------------------------

  fetchCategories() {
    wx.request({
      url: `${app.globalData.baseUrl}/api/word/categories`,
      method: 'GET',
      success: (res) => {
        if (res.data.code === 200 && res.data.data.length > 0) {
          this.setData({ categories: res.data.data, currentCategory: res.data.data[0] });
          this.fetchStats(); 
        }
      }
    });
  },

  fetchStats() {
    if (!this.data.userId || !this.data.currentCategory) return;
    wx.request({
      url: `${app.globalData.baseUrl}/api/study/stats`,
      method: 'POST',
      data: { userId: this.data.userId, category: this.data.currentCategory },
      success: (res) => {
        if (res.data.code === 200) {
          this.setData({ stats: res.data.data });
        }
      }
    });
  },

  changeBook(e) {
    const index = e.detail.value;
    this.setData({ categoryIndex: index, currentCategory: this.data.categories[index] });
    this.fetchStats(); 
  },

  changeGoal(e) {
    this.setData({ goalIndex: e.detail.value, dailyGoal: this.data.goalOptions[e.detail.value] });
  },

  startStudy() {
    if (!this.data.currentCategory) return;
    
    const sessionStr = wx.getStorageSync('studySession');
    if (sessionStr) {
      const session = JSON.parse(sessionStr);
      const today = new Date().toDateString();
      
      if (session.date === today && session.userId === this.data.userId && session.category === this.data.currentCategory) {
        wx.showModal({
          title: '继续学习',
          content: `检测到你还有未完成的进度 (${session.currentIndex + 1}/${session.wordList.length})，是否接着背？`,
          confirmText: '接着背',
          cancelText: '重新计划',
          success: (res) => {
            if (res.confirm) {
              this.setData({
                studyState: session.studyState,
                wordList: session.wordList,
                currentIndex: session.currentIndex,
                currentWord: session.currentWord,
                learnStep: session.learnStep,
                reviewList: session.reviewList || []
              });
              // 恢复进度后，自动发音当前单词
              this.playAudio();
            } else {
              this.clearSession(); 
              this.fetchNewPlan(); 
            }
          }
        });
        return; 
      }
    }
    
    this.fetchNewPlan();
  },

  fetchNewPlan() {
    wx.showLoading({ title: '定制专属计划中...' });
    wx.request({
      url: `${app.globalData.baseUrl}/api/study/plan`,
      method: 'POST',
      data: { userId: this.data.userId, category: this.data.currentCategory, dailyGoal: this.data.dailyGoal },
      success: (res) => {
        wx.hideLoading();
        if (res.data.code === 200 && res.data.data && res.data.data.length > 0) {
          const words = res.data.data;
          this.setData({
            studyState: 'learning', wordList: words, currentIndex: 0,
            currentWord: words[0], learnStep: 1, reviewList: []
          });
          this.saveSession(); 
          
          // 开始背第一个词，自动发音！
          this.playAudio();
        } else {
          wx.showToast({ title: '太棒了，这本词书已全部背完！', icon: 'none' });
        }
      }
    });
  },

  saveSession() {
    if (this.data.studyState === 'home') return;
    wx.setStorageSync('studySession', JSON.stringify({
      userId: this.data.userId,
      date: new Date().toDateString(),
      category: this.data.currentCategory,
      studyState: this.data.studyState,
      wordList: this.data.wordList,
      currentIndex: this.data.currentIndex,
      currentWord: this.data.currentWord,
      learnStep: this.data.learnStep,
      reviewList: this.data.reviewList
    }));
  },

  clearSession() {
    wx.removeStorageSync('studySession');
  },

  quitStudy() {
    wx.showModal({
      title: '提示',
      content: '随时可以回来接着背，确认暂时退出吗？',
      confirmText: '退出',
      success: (res) => {
        if (res.confirm) {
          this.setData({ studyState: 'home' });
          this.fetchStats(); 
        }
      }
    });
  },

  submitWordResult(isKnown, callback) {
    if (this.data.isSubmitting) return;
    this.setData({ isSubmitting: true });

    wx.request({
      url: `${app.globalData.baseUrl}/api/study/submit`,
      method: 'POST',
      data: { userId: this.data.userId, wordId: this.data.currentWord.id, category: this.data.currentCategory, isKnown: isKnown },
      success: (res) => {
        this.setData({ isSubmitting: false });
        if (res.data.code === 200 && callback) callback();
      },
      fail: () => {
        this.setData({ isSubmitting: false });
        wx.showToast({ title: '网络异常，记录失败', icon: 'none' });
      }
    });
  },

  chooseKnown() {
    this.submitWordResult(true, () => {
      this.setData({ learnStep: 2 });
      this.saveSession(); 
    });
  },

  chooseUnknown() {
    let review = this.data.reviewList;
    review.push(this.data.currentWord);
    this.submitWordResult(false, () => {
      this.setData({ learnStep: 2, reviewList: review });
      this.saveSession(); 
    });
  },

  nextWord() {
    let nextIdx = this.data.currentIndex + 1;
    if (nextIdx < this.data.wordList.length) {
      this.setData({ currentIndex: nextIdx, currentWord: this.data.wordList[nextIdx], learnStep: 1 });
      this.saveSession(); 
      
      // 切换到下一个词，自动发音！
      this.playAudio();
    } else {
      if (this.data.reviewList.length > 0) {
        wx.showModal({
          title: '初学完成',
          content: `你有 ${this.data.reviewList.length} 个错词，即将进入拼写巩固环节！`,
          showCancel: false,
          success: () => { this.startSpellingMode(); }
        });
      } else {
        this.finishAll();
      }
    }
  },

  startSpellingMode() {
    this.setData({ studyState: 'spelling', currentWord: this.data.reviewList[0], spellValue: '', spellError: false });
    this.saveSession(); 
    // 进入错词拼写，自动发音提醒
    this.playAudio();
  },

  onSpellInput(e) {
    this.setData({ spellValue: e.detail.value, spellError: false });
  },

  checkSpell() {
    const userInput = this.data.spellValue.trim().toLowerCase();
    const correctWord = this.data.currentWord.wordName.trim().toLowerCase();

    if (userInput === correctWord) {
      let review = this.data.reviewList;
      review.shift();
      if (review.length > 0) {
        this.setData({ reviewList: review, currentWord: review[0], spellValue: '', spellError: false });
        this.saveSession(); 
        wx.showToast({ title: '拼写正确！', icon: 'success', duration: 800 });
        
        // 拼对一个，进入下一个错词，自动发音！
        this.playAudio();
      } else {
        this.finishAll();
      }
    } else {
      this.setData({ spellError: true, spellValue: '' });
      // 拼错了，再读一遍给他听！
      this.playAudio();
    }
  },

  skipSpell() {
    wx.showModal({
      title: '跳过复习',
      content: '这些错词已记录在案，明天会优先出现。确定今天跳过吗？',
      success: (res) => {
        if (res.confirm) {
          this.finishAll();
        }
      }
    });
  },

  finishAll() {
    this.clearSession(); 
    wx.showModal({
      title: '🎉 打卡成功',
      content: '今日所有的单词任务已圆满完成！',
      showCancel: false,
      success: () => {
        this.setData({ studyState: 'home' });
        this.fetchStats(); 
      }
    });
  }
})