const app = getApp();

Page({
  data: {
    currentModule: 'reading', // 默认选中阅读
    categories: ['初中', '高中', '四级', '六级', '考研', '雅思', '托福'],
    currentCategory: '四级',
    dataList: [] // 存放阅读或听力的列表
  },

  onShow() {
    this.fetchDataList();
  },

  switchModule(e) {
    this.setData({ currentModule: e.currentTarget.dataset.mod });
    this.fetchDataList();
  },

  switchCategory(e) {
    this.setData({ currentCategory: e.currentTarget.dataset.category });
    this.fetchDataList();
  },

  fetchDataList() {
    wx.showLoading({ title: '加载中...' });
    // 根据模块自动切换请求接口
    const endpoint = this.data.currentModule === 'reading' ? '/api/admin/material/reading/list' : '/api/admin/material/listening/list';
    
    wx.request({
      url: `${app.globalData.baseUrl}${endpoint}`,
      method: 'GET',
      data: { category: this.data.currentCategory },
      success: (res) => {
        wx.hideLoading();
        if (res.data.code === 200) {
          this.setData({ dataList: res.data.data });
        }
      },
      fail: () => {
        wx.hideLoading();
        wx.showToast({ title: '网络请求失败', icon: 'none' });
      }
    });
  },

  goToDetail(e) {
    const index = e.currentTarget.dataset.index;
    const selectedItem = this.data.dataList[index];
    
    if (this.data.currentModule === 'reading') {
      wx.setStorageSync('currentReadingArticle', selectedItem);
      wx.navigateTo({ url: '/pages/readingDetail/readingDetail' });
    } else {
      wx.setStorageSync('currentListeningMaterial', selectedItem);
      wx.navigateTo({ url: '/pages/listeningDetail/listeningDetail' });
    }
  }
})