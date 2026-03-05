const app = getApp();

Page({
  data: {
    msgList: [],
    inputValue: '',
    isThinking: false,
    scrollToId: ''
  },

  onInput(e) {
    this.setData({ inputValue: e.detail.value });
  },

  sendMessage() {
    if (!this.data.inputValue.trim() || this.data.isThinking) return;

    const userMsg = this.data.inputValue;
    const newMsg = { id: Date.now(), role: 'user', content: userMsg };
    
    this.setData({
      msgList: [...this.data.msgList, newMsg],
      inputValue: '',
      isThinking: true,
      scrollToId: `msg-${newMsg.id}`
    });

    // 请求后端的聊天接口 (我们需要在后端加个接口)
    wx.request({
      url: `${app.globalData.baseUrl}/api/exam/chat`, 
      method: 'POST',
      data: { message: userMsg },
      timeout: 60000,
      success: (res) => {
        if (res.data.code === 200) {
          const aiMsg = { id: Date.now(), role: 'assistant', content: res.data.data };
          this.setData({
            msgList: [...this.data.msgList, aiMsg],
            isThinking: false,
            scrollToId: `msg-${aiMsg.id}`
          });
        } else {
          this.showError("AI开小差了，请重试");
        }
      },
      fail: () => {
        this.showError("网络超时了，重新发一下吧");
      }
    });
  },

  showError(text) {
    const errorMsg = { id: Date.now(), role: 'assistant', content: `[系统提示] ${text}` };
    this.setData({
      msgList: [...this.data.msgList, errorMsg],
      isThinking: false,
      scrollToId: `msg-${errorMsg.id}`
    });
  }
})