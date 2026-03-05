const app = getApp();

Page({
  data: {
    topic: '',
    tag: '',          // 标签，如「初中基础 · 基数词与序数词」
    isLoading: true,
    questionList: [],
    currentIndex: 0,
    currentQuestion: null,
    selectedAnswer: '',
    showAnswer: false,
    isCorrect: false,
    score: 0,
    // 保存题集弹窗
    showSaveDialog: false,
    saveTitle: '',
    isSaving: false
  },

  onLoad(options) {
    const topic = options.topic || '语法突破';
    const tag = options.tag || topic;
    this.setData({ topic, tag });
    this.fetchAIGeneratedQuestions(topic);
  },

  fetchAIGeneratedQuestions(topic) {
    this.setData({ isLoading: true });
    wx.request({
      url: `${app.globalData.baseUrl}/api/exam/generate`,
      method: 'GET',
      data: { topic },
      timeout: 60000,
      success: (res) => {
        if (res.data.code === 200 && res.data.data.length > 0) {
          const questions = res.data.data.map(q => {
            let ans = (q.answer || '').trim().toUpperCase();
            const match = ans.match(/[ABCD]/);
            q.answer = match ? match[0] : ans;
            return q;
          });
          this.setData({
            isLoading: false,
            questionList: questions,
            currentIndex: 0,
            currentQuestion: questions[0]
          });
        } else {
          wx.showModal({ title: '出题失败', content: res.data.msg || '请重试', showCancel: false, success: () => wx.navigateBack() });
        }
      },
      fail: () => {
        wx.showModal({ title: '网络超时', content: 'AI老师思考太久了，请退出重试', showCancel: false, success: () => wx.navigateBack() });
      }
    });
  },

  selectOption(e) {
    if (this.data.showAnswer) return;
    const selectedOpt = e.currentTarget.dataset.opt;
    const correctOpt = this.data.currentQuestion.answer;
    const isRight = selectedOpt === correctOpt;

    this.setData({
      selectedAnswer: selectedOpt,
      isCorrect: isRight,
      showAnswer: true,
      score: isRight ? this.data.score + 1 : this.data.score
    });

    if (isRight) {
      wx.vibrateShort();
    } else {
      this.reportWrongQuestion(selectedOpt);
    }
  },

  reportWrongQuestion(myAnswer) {
    const user = wx.getStorageSync('user');
    if (!user) return;
    const q = this.data.currentQuestion;
    const topic = (q.topic && q.topic.trim()) ? q.topic : this.data.topic;
    wx.request({
      url: `${app.globalData.baseUrl}/api/wrong/add`,
      method: 'POST',
      header: { 'Content-Type': 'application/json' },
      data: {
        userId: user.id, topic,
        content: q.content, optionA: q.optionA, optionB: q.optionB,
        optionC: q.optionC, optionD: q.optionD,
        answer: q.answer, analysis: q.analysis, myAnswer
      }
    });
  },

  nextQuestion() {
    const nextIdx = this.data.currentIndex + 1;
    if (nextIdx < this.data.questionList.length) {
      this.setData({
        currentIndex: nextIdx,
        currentQuestion: this.data.questionList[nextIdx],
        selectedAnswer: '',
        showAnswer: false,
        isCorrect: false
      });
    } else {
      // 全部做完，询问是否保存
      this.onAllFinished();
    }
  },

  onAllFinished() {
    const wrongCount = this.data.questionList.length - this.data.score;
    // 默认题集名称
    const defaultTitle = this.data.tag || this.data.topic;
    this.setData({
      showSaveDialog: true,
      saveTitle: defaultTitle
    });
  },

  onSaveTitleInput(e) {
    this.setData({ saveTitle: e.detail.value });
  },

  // 确认保存题集
  confirmSave() {
    const user = wx.getStorageSync('user');
    if (!user) {
      wx.showToast({ title: '请先登录', icon: 'none' });
      return;
    }
    if (!this.data.saveTitle.trim()) {
      wx.showToast({ title: '请输入题集名称', icon: 'none' });
      return;
    }
    this.setData({ isSaving: true });

    wx.request({
      url: `${app.globalData.baseUrl}/api/questionset/save`,
      method: 'POST',
      header: { 'Content-Type': 'application/json' },
      data: {
        userId: user.id,
        title: this.data.saveTitle,
        tag: this.data.tag,
        source: 1,
        questions: this.data.questionList
      },
      success: (res) => {
        this.setData({ isSaving: false, showSaveDialog: false });
        if (res.data.code === 200) {
          wx.showModal({
            title: '保存成功 🎉',
            content: `题集「${this.data.saveTitle}」已保存，可在「刷题 → 我的题集」中找到`,
            showCancel: false,
            success: () => wx.navigateBack()
          });
        } else {
          wx.showToast({ title: '保存失败：' + res.data.msg, icon: 'none' });
        }
      },
      fail: () => {
        this.setData({ isSaving: false });
        wx.showToast({ title: '网络异常，保存失败', icon: 'none' });
      }
    });
  },

  // 不保存，直接退出
  skipSave() {
    this.setData({ showSaveDialog: false });
    const wrongCount = this.data.questionList.length - this.data.score;
    wx.showModal({
      title: '挑战完成！',
      content: `做对 ${this.data.score} 题，做错 ${wrongCount} 题。${wrongCount > 0 ? '错题已自动收录到错题本！' : '全对，太厉害了！'}`,
      showCancel: false,
      success: () => wx.navigateBack()
    });
  }
});