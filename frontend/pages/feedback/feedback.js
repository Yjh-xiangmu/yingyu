const app = getApp();

Page({
  data: {
    content: '',
    contact: ''
  },

  inputContent(e) {
    this.setData({ content: e.detail.value });
  },

  inputContact(e) {
    this.setData({ contact: e.detail.value });
  },

  submitFeedback() {
    const { content, contact } = this.data;
    if (!content.trim()) {
      wx.showToast({ title: '请输入反馈内容', icon: 'none' });
      return;
    }

    const user = wx.getStorageSync('user');
    const userId = user ? user.id : 0;

    wx.request({
      url: `${app.globalData.baseUrl}/api/interactive/feedback/submit`,
      method: 'POST',
      data: {
        userId: userId,
        content: content,
        contact: contact
      },
      success: (res) => {
        if (res.data.code === 200) {
          wx.showToast({ title: '提交成功', icon: 'success' });
          setTimeout(() => { wx.navigateBack(); }, 1500);
        } else {
          wx.showToast({ title: '提交失败', icon: 'none' });
        }
      }
    });
  }
});