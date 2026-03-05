const app = getApp();

Page({
  data: {
    isLoading: true,
    userId: null,
    streak: 0,
    totalDays: 0,
    todayLearned: 0,
    totalMastered: 0,
    totalWords: 0,
    totalRate: 0,       // ✅ 预计算好的整体掌握率
    wordProgress: [],   // ✅ 每项已含 rate 和 barColor
    wrongTotal: 0,
    wrongByTopic: [],
    readingTotal: 0,
    listeningTotal: 0
  },

  onShow() {
    const user = wx.getStorageSync('user');
    if (!user) {
      wx.showToast({ title: '请先登录', icon: 'none' });
      wx.navigateBack();
      return;
    }
    this.setData({ userId: user.id });
    this.fetchStats(user.id);
  },

  fetchStats(userId) {
    this.setData({ isLoading: true });
    wx.request({
      url: `${app.globalData.baseUrl}/api/stats/overview`,
      method: 'GET',
      data: { userId: userId },
      success: (res) => {
        this.setData({ isLoading: false });
        if (res.data.code === 200) {
          const d = res.data.data;

          // ✅ 整体掌握率：在 JS 里算好，保留1位小数
          const totalWords = d.totalWords || 0;
          const totalMastered = d.totalMastered || 0;
          const totalRate = totalWords > 0
            ? parseFloat((totalMastered * 100 / totalWords).toFixed(1))
            : 0;

          // ✅ 各词书进度：加上 barColor 字段，wxml 直接用
          const wordProgress = (d.wordProgress || []).map(item => {
            let barColor = '#4385F4';
            if (item.rate >= 80) barColor = '#4CAF50';
            else if (item.rate >= 40) barColor = '#FF9800';
            return Object.assign({}, item, { barColor });
          });

          this.setData({
            streak: d.streak || 0,
            totalDays: d.totalDays || 0,
            todayLearned: d.todayLearned || 0,
            totalMastered,
            totalWords,
            totalRate,
            wordProgress,
            wrongTotal: d.wrongTotal || 0,
            wrongByTopic: d.wrongByTopic || [],
            readingTotal: d.readingTotal || 0,
            listeningTotal: d.listeningTotal || 0
          });
        }
      },
      fail: () => {
        this.setData({ isLoading: false });
        wx.showToast({ title: '加载失败，请重试', icon: 'none' });
      }
    });
  }
});