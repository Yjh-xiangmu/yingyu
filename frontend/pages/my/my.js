const app = getApp();

Page({
  data: {
    userInfo: null
  },
  
  onShow() {
    // 每次进入这个页面，都重新检查一下有没有登录信息
    const user = wx.getStorageSync('user');
    if (user) {
      this.setData({ userInfo: user });
    } else {
      this.setData({ userInfo: null });
    }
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
              } else {
                wx.showToast({ title: backendRes.data.msg, icon: 'none' });
              }
            },
            fail: () => {
              wx.hideLoading();
              wx.showToast({ title: '网络请求失败', icon: 'none' });
            }
          })
        }
      }
    });
  },

  // 新增：退出登录逻辑
  handleLogout() {
    wx.showModal({
      title: '提示',
      content: '确定要退出当前账号吗？',
      success: (res) => {
        if (res.confirm) {
          // 1. 清除本地缓存
          wx.removeStorageSync('user');
          this.setData({ userInfo: null });
          
          // 2. 强制跳转到登录页 (关闭所有其他页面)
          wx.reLaunch({
            url: '/pages/login/login'
          });
        }
      }
    });
  }
})