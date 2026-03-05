const app = getApp();

Page({
  onLoad() {
    // 如果已经登录过，直接跳过登录页进入首页
    const user = wx.getStorageSync('user');
    if (user) {
      wx.switchTab({ url: '/pages/word/word' });
    }
  },

  doLogin() {
    wx.showLoading({ title: '安全登录中...' });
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
                wx.setStorageSync('user', backendRes.data.data);
                wx.showToast({ title: '登录成功', icon: 'success' });
                // 登录成功后，跳转到带 TabBar 的首页
                setTimeout(() => {
                  wx.switchTab({ url: '/pages/word/word' });
                }, 1000);
              } else {
                wx.showToast({ title: backendRes.data.msg, icon: 'none' });
              }
            }
          })
        }
      }
    });
  }
})