const app = getApp();

Page({
  data: {
    groupedWords: [], // 按分类分组后的数据
    totalCount: 0     // 记录总数量
  },

  onLoad() {
    this.fetchLearnedWords();
  },

  fetchLearnedWords() {
    const user = wx.getStorageSync('user');
    wx.request({
      url: `${app.globalData.baseUrl}/api/word/learned`,
      method: 'GET',
      data: { userId: user.id },
      success: (res) => {
        if (res.data.code === 200) {
          const allWords = res.data.data;
          
          // 按分类分组
          const groupMap = {};
          allWords.forEach(word => {
            const cat = word.category || '未分类';
            if (!groupMap[cat]) {
              groupMap[cat] = [];
            }
            groupMap[cat].push(word);
          });

          // 转换为数组，并默认设置 isExpanded 为 false（不展开）
          const groupedArray = Object.keys(groupMap).map(key => {
            return {
              category: key,
              words: groupMap[key],
              isExpanded: false // 控制折叠/展开的开关
            };
          });

          this.setData({ 
            groupedWords: groupedArray,
            totalCount: allWords.length
          });
        }
      }
    });
  },

  // 点击分类模块时，切换展开/收起状态
  toggleExpand(e) {
    const index = e.currentTarget.dataset.index;
    const currentExpanded = this.data.groupedWords[index].isExpanded;
    
    // 只修改当前点击的这个模块的状态
    this.setData({
      [`groupedWords[${index}].isExpanded`]: !currentExpanded
    });
  }
});