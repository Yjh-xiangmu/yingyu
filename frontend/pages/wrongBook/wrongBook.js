const app = getApp();

Page({
  data: {
    userId: null,
    wrongList: [],
    isLoading: true,
    // 展开详情的题目 id
    expandedId: null,
    // 当前复习模式下选的答案
    reviewAnswer: {},
    reviewResult: {}
  },

  onShow() {
    const user = wx.getStorageSync('user');
    if (!user) {
      wx.showToast({ title: '请先登录', icon: 'none' });
      return;
    }
    this.setData({ userId: user.id });
    this.fetchWrongList();
  },

  fetchWrongList() {
    this.setData({ isLoading: true });
    wx.request({
      url: `${app.globalData.baseUrl}/api/wrong/list`,
      method: 'GET',
      data: { userId: this.data.userId },
      success: (res) => {
        this.setData({ isLoading: false });
        if (res.data.code === 200) {
          this.setData({ wrongList: res.data.data });
        }
      },
      fail: () => {
        this.setData({ isLoading: false });
        wx.showToast({ title: '加载失败，请重试', icon: 'none' });
      }
    });
  },

  // 展开/收起题目详情
  toggleExpand(e) {
    const id = e.currentTarget.dataset.id;
    this.setData({
      expandedId: this.data.expandedId === id ? null : id
    });
  },

  // 复习模式选择答案
  selectReviewOption(e) {
    const { id, opt } = e.currentTarget.dataset;
    // 已提交的不能再改
    if (this.data.reviewResult[id] !== undefined) return;

    const reviewAnswer = Object.assign({}, this.data.reviewAnswer);
    reviewAnswer[id] = opt;
    this.setData({ reviewAnswer });
  },

  // 提交复习答案
  submitReview(e) {
    const { id, answer } = e.currentTarget.dataset;
    const myOpt = this.data.reviewAnswer[id];
    if (!myOpt) {
      wx.showToast({ title: '请先选择答案', icon: 'none' });
      return;
    }
    const isRight = myOpt === answer;
    const reviewResult = Object.assign({}, this.data.reviewResult);
    reviewResult[id] = isRight;
    this.setData({ reviewResult });

    if (isRight) {
      wx.vibrateShort();
      wx.showToast({ title: '答对了！🎉', icon: 'success' });
    } else {
      wx.showToast({ title: '还需再练练～', icon: 'none' });
    }
  },

  // 答对后从错题本移除
  removeWrong(e) {
    const id = e.currentTarget.dataset.id;
    wx.showModal({
      title: '提示',
      content: '确定已掌握这道题，从错题本移除吗？',
      confirmText: '移除',
      success: (res) => {
        if (res.confirm) {
          wx.request({
            url: `${app.globalData.baseUrl}/api/wrong/delete/${id}`,
            method: 'DELETE',
            success: (res) => {
              if (res.data.code === 200) {
                wx.showToast({ title: '已移除', icon: 'success' });
                this.fetchWrongList();
              }
            }
          });
        }
      }
    });
  }
})