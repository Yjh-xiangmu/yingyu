const app = getApp();

Page({
  data: {
    article: null, 
    contentData: null, 
    currentMode: 'study',
    commentList: [], // 存储评论列表
    commentContent: '' // 输入框内容
  },

  onLoad() {
    const selectedArticle = wx.getStorageSync('currentReadingArticle');
    if (selectedArticle) {
      let parsedContent = { fullTextEn: '', fullTextZh: '', paragraphs: [] };
      try {
        parsedContent = JSON.parse(selectedArticle.contentJson);
      } catch (e) {
        console.error('文章内容解析失败', e);
      }

      this.setData({
        article: selectedArticle,
        contentData: parsedContent
      });

      // 页面加载时拉取评论
      this.fetchComments(selectedArticle.id);

    } else {
      wx.showToast({ title: '文章数据丢失', icon: 'error' });
      setTimeout(() => { wx.navigateBack(); }, 1500);
    }
  },

  switchMode(e) {
    const mode = e.currentTarget.dataset.mode;
    this.setData({ currentMode: mode });
    wx.vibrateShort();
  },

  handleFavorite() {
    const user = wx.getStorageSync('user');
    if (!user || !user.id) {
      wx.showToast({ title: '请先登录', icon: 'none' });
      return;
    }

    const targetId = this.data.article.id || this.data.article.articleId || this.data.article._id;
    if (!targetId) return;

    wx.request({
      url: `${app.globalData.baseUrl}/api/interactive/favorite/add`,
      method: 'POST',
      data: {
        userId: user.id,
        targetId: targetId,
        targetType: 1
      },
      success: (res) => {
        if (res.data.code === 200) {
          wx.showToast({ title: '收藏成功', icon: 'success' });
        } else {
          wx.showToast({ title: '收藏失败', icon: 'none' });
        }
      }
    });
  },

  // ================= 新增：拉取评论 =================
  fetchComments(targetId) {
    wx.request({
      url: `${app.globalData.baseUrl}/api/interactive/comment/list`,
      method: 'GET',
      data: {
        targetId: targetId,
        targetType: 1 // 1是阅读
      },
      success: (res) => {
        if (res.data.code === 200) {
          // 格式化一下时间，去掉带T的格式
          let list = res.data.data.map(item => {
             if(item.createTime) item.createTime = item.createTime.replace('T', ' ').substring(0, 19);
             return item;
          });
          this.setData({ commentList: list });
        }
      }
    });
  },

  // ================= 新增：监听输入框 =================
  inputComment(e) {
    this.setData({ commentContent: e.detail.value });
  },

  // ================= 新增：提交评论 =================
  submitComment() {
    const content = this.data.commentContent;
    if (!content.trim()) {
      wx.showToast({ title: '写点什么吧', icon: 'none' });
      return;
    }

    const user = wx.getStorageSync('user');
    if (!user || !user.id) {
      wx.showToast({ title: '登录后才能评论哦', icon: 'none' });
      return;
    }

    const targetId = this.data.article.id || this.data.article.articleId;

    wx.request({
      url: `${app.globalData.baseUrl}/api/interactive/comment/add`,
      method: 'POST',
      data: {
        userId: user.id,
        targetId: targetId,
        targetType: 1,
        content: content
      },
      success: (res) => {
        if (res.data.code === 200) {
          wx.showToast({ title: '评论成功', icon: 'success' });
          this.setData({ commentContent: '' }); // 清空输入框
          this.fetchComments(targetId); // 刷新评论列表
        } else {
          wx.showToast({ title: '评论失败', icon: 'none' });
        }
      }
    });
  }
})