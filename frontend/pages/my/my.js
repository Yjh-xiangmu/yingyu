const app = getApp();

Page({
  data: {
    userInfo: null,
    wrongCount: 0
  },

  onShow() {
    const user = wx.getStorageSync('user');
    if (user) {
      this.setData({ userInfo: user });
      this.fetchWrongCount(user.id);
    } else {
      this.setData({ userInfo: null, wrongCount: 0 });
    }
  },

  fetchWrongCount(userId) {
    wx.request({
      url: `${app.globalData.baseUrl}/api/wrong/count`,
      method: 'GET',
      data: { userId: userId },
      success: (res) => {
        if (res.data.code === 200) {
          this.setData({ wrongCount: res.data.data });
        }
      }
    });
  },

  goToWrongBook() {
    if (!this.data.userInfo) {
      wx.showToast({ title: '请先登录', icon: 'none' });
      return;
    }
    wx.navigateTo({
      url: '/pages/wrongBook/wrongBook',
      fail: (err) => {
        wx.showModal({
          title: '跳转失败',
          content: '请确认 wrongBook 页面文件已创建并在 app.json 注册。错误：' + JSON.stringify(err),
          showCancel: false
        });
      }
    });
  },

  goToStats() {
    if (!this.data.userInfo) {
      wx.showToast({ title: '请先登录', icon: 'none' });
      return;
    }
    wx.navigateTo({
      url: '/pages/statsPage/statsPage',
      fail: (err) => {
        wx.showModal({
          title: '跳转失败',
          content: '请确认 statsPage 页面文件已创建并在 app.json 注册。错误：' + JSON.stringify(err),
          showCancel: false
        });
      }
    });
  },

  goToLearnedWords() {
    if (!this.data.userInfo) {
      wx.showToast({ title: '请先登录', icon: 'none' });
      return;
    }
    wx.navigateTo({
      url: '/pages/learnedWords/learnedWords',
      fail: () => {
        wx.showToast({ title: '页面暂未创建，请先在 app.json 中注册', icon: 'none' });
      }
    });
  },

  // === 新增的：跳转到我的收藏 ===
  goToFavorite() {
    if (!this.data.userInfo) {
      wx.showToast({ title: '请先登录', icon: 'none' });
      return;
    }
    wx.navigateTo({ url: '/pages/favoriteList/favoriteList' });
  },

  // === 新增的：跳转到意见反馈 ===
  goToFeedback() {
    if (!this.data.userInfo) {
      wx.showToast({ title: '请先登录', icon: 'none' });
      return;
    }
    wx.navigateTo({ url: '/pages/feedback/feedback' });
  },

  handleLogin() {
    wx.showLoading({ title: '登录中...' });
    wx.login({
      success: (res) => {
        if (res.code) {
          wx.request({
            url: `${app.globalData.baseUrl}/api/user/wxLogin`,
            method: 'POST',
            data: { code: res.code },
            success: (backendRes) => {
              wx.hideLoading();
              if (backendRes.data.code === 200) {
                wx.showToast({ title: '登录成功', icon: 'success' });
                this.setData({ userInfo: backendRes.data.data });
                wx.setStorageSync('user', backendRes.data.data);
                this.fetchWrongCount(backendRes.data.data.id);
              } else {
                wx.showToast({ title: backendRes.data.msg, icon: 'none' });
              }
            },
            fail: () => {
              wx.hideLoading();
              wx.showToast({ title: '网络请求失败', icon: 'none' });
            }
          });
        }
      }
    });
  },

  handleLogout() {
    wx.showModal({
      title: '提示',
      content: '确定要退出当前账号吗？',
      success: (res) => {
        if (res.confirm) {
          wx.removeStorageSync('user');
          this.setData({ userInfo: null, wrongCount: 0 });
          wx.reLaunch({ url: '/pages/login/login' });
        }
      }
    });
  }
});