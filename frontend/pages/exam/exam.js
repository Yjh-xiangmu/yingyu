Page({
  data: {
    categories: [
      { id: 1, name: '初中基础' },
      { id: 2, name: '高中进阶' },
      { id: 3, name: 'CET-4' },
      { id: 4, name: 'CET-6' },
      { id: 5, name: '考研英语' },
      { id: 6, name: '🤖 AI 私教' } // 新增入口
    ],
    currentCategoryId: 1,
    currentTopics: [],
    customTopic: '', // 用户自定义的考点

    // 极致细化的知识点数据库
    topicDatabase: {
      1: [ // 初中
        { groupName: '词法大全', items: ['名词单复数与所有格', '可数与不可数名词', '人称/物主/反身代词', '不定代词用法辨析', '基数词与序数词', '冠词 a/an/the 的特指与泛指', '形容词副词比较级/最高级', '常用介词(in/on/at)辨析'] },
        { groupName: '动词与时态', items: ['系动词与助动词', '情态动词(can/must/may)', '一般现在时', '一般过去时', '一般将来时', '现在进行时', '过去进行时', '现在完成时(for/since)'] },
        { groupName: '句法结构', items: ['There be 句型', '祈使句', '感叹句(What/How)', '反意疑问句', '宾语从句', '定语从句(初阶)'] }
      ],
      2: [ // 高中
        { groupName: '高阶时态与语态', items: ['过去完成时', '将来进行时', '现在完成进行时', '各类时态的被动语态', '非谓语动词的被动形式'] },
        { groupName: '三大从句体系', items: ['限制与非限制定语从句', '名词性从句(主/宾/表/同位语)', '状语从句(时间/条件/原因/让步/目的)', '从句引导词辨析(that/which/what)'] },
        { groupName: '非谓语动词', items: ['动名词(doing)作主/宾语', '不定式(to do)用法大全', '现在分词与过去分词作定/状语', '独立主格结构'] },
        { groupName: '特殊句式', items: ['虚拟语气(If条件句)', '虚拟语气(wish/suggest等)', '完全倒装与部分倒装', '强调句型(It is...that)', '省略句与替代词'] }
      ],
      3: [ // 四级
        { groupName: '核心词汇与搭配', items: ['四级形近词精细辨析', '四级高频动词短语', '四级核心固定搭配', '前缀与后缀词义推测'] },
        { groupName: '阅读理解对策', items: ['主旨大意题解法', '事实细节题定位', '词义推测题技巧', '作者态度与语气题'] },
        { groupName: '翻译与听力语法', items: ['汉译英：长句拆分与时态转换', '汉译英：无主语句的处理', '听力短对话核心逻辑词推断'] }
      ],
      4: [ // 六级
        { groupName: '高阶词汇与逻辑', items: ['六级熟词生义专项', '六级高级同义词替换', '复杂逻辑连接词辨析', '高级介词短语搭配'] },
        { groupName: '深度阅读与翻译', items: ['篇章阅读：段落逻辑连贯性', '深度推理与暗含意义分析', '段落翻译：中国文化相关词汇表达', '段落翻译：被动语态的灵活运用'] }
      ],
      5: [ // 考研
        { groupName: '长难句终极解析', items: ['长难句：多重从句嵌套拆解', '长难句：倒装与强调句型识别', '长难句：插入语与同位语干扰剥离', '长难句：非谓语动词做复杂定语'] },
        { groupName: '完型与阅读深水区', items: ['完型填空：全篇逻辑链与复现结构', '阅读理解：题干陷阱与偷换概念分析', '阅读理解：文章结构与论证方式分析', '新题型：七选五段落连贯性推测'] }
      ]
    }
  },

  onLoad() {
    this.setData({ currentTopics: this.data.topicDatabase[1] });
  },

  switchCategory(e) {
    const categoryId = e.currentTarget.dataset.id;
    this.setData({
      currentCategoryId: categoryId,
      currentTopics: categoryId !== 6 ? this.data.topicDatabase[categoryId] : []
    });
  },

  // 常规：点击具体考点出题
  startSpecialExam(e) {
    const specificTopic = e.currentTarget.dataset.topic;
    const categoryName = this.data.categories.find(c => c.id === this.data.currentCategoryId).name;
    const finalTopicForAI = `${categoryName}的考点：【${specificTopic}】`;
    wx.navigateTo({ url: `/pages/doExam/doExam?topic=${finalTopicForAI}` });
  },

  // 自定义：用户输入内容出题
  onCustomInput(e) {
    this.setData({ customTopic: e.detail.value });
  },

  startCustomExam() {
    if (!this.data.customTopic.trim()) {
      wx.showToast({ title: '请先输入知识点', icon: 'none' });
      return;
    }
    const finalTopicForAI = `用户自定义专项：【${this.data.customTopic}】`;
    wx.navigateTo({ url: `/pages/doExam/doExam?topic=${finalTopicForAI}` });
  },

  // 跳转到 AI 私教聊天室
  goToAIChat() {
    wx.navigateTo({ url: '/pages/aiChat/aiChat' });
  }
})