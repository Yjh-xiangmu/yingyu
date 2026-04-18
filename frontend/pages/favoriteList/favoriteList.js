const app = getApp();

Page({
  data: {
    currentTab: 1, 
    favoriteList: []
  },

  onShow() {
    this.fetchFavorites();
  },

  switchTab(e) {
    const type = parseInt(e.currentTarget.dataset.type);
    this.setData({ currentTab: type });
    this.fetchFavorites();
  },

  fetchFavorites() {
    const user = wx.getStorageSync('user');
    if (!user || !user.id) {
      wx.showToast({ title: '请先登录', icon: 'none' });
      return;
    }

    wx.request({
      url: `${app.globalData.baseUrl}/api/interactive/favorite/list`,
      method: 'GET',
      data: {
        userId: user.id,
        targetType: this.data.currentTab
      },
      success: (res) => {
        if (res.data.code === 200) {
          this.setData({ favoriteList: res.data.data });
        }
      }
    });
  },

  removeFavorite(e) {
    const id = e.currentTarget.dataset.id;
    wx.request({
      url: `${app.globalData.baseUrl}/api/interactive/favorite/remove?id=${id}`,
      method: 'DELETE',
      success: (res) => {
        if (res.data.code === 200) {
          wx.showToast({ title: '已取消', icon: 'success' });
          this.fetchFavorites();
        }
      }
    });
  }
});