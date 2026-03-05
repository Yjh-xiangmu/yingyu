Page({
  data: {
    article: null, // 包含基础信息 (title, summary等)
    contentData: null, // 解析后的详细内容 (fullTextEn, fullTextZh, paragraphs)
    currentMode: 'study' // 默认打开是“段落精读”模式
  },

  onLoad() {
    // 1. 从缓存中闪电读取刚才点击的文章数据
    const selectedArticle = wx.getStorageSync('currentReadingArticle');
    
    if (selectedArticle) {
      let parsedContent = { fullTextEn: '', fullTextZh: '', paragraphs: [] };
      try {
        // 2. 将存在数据库里的 contentJson 字符串解析为 JS 对象
        parsedContent = JSON.parse(selectedArticle.contentJson);
      } catch (e) {
        console.error('文章内容解析失败', e);
      }

      this.setData({
        article: selectedArticle,
        contentData: parsedContent
      });
    } else {
      wx.showToast({ title: '文章数据丢失', icon: 'error' });
      setTimeout(() => { wx.navigateBack(); }, 1500);
    }
  },

  // 切换阅读模式
  switchMode(e) {
    const mode = e.currentTarget.dataset.mode;
    this.setData({ currentMode: mode });
    wx.vibrateShort(); // 提供轻微的触觉反馈，提升高级感
  }
})