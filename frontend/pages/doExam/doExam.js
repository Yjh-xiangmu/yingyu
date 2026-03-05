const app = getApp();

Page({
  data: {
    topic: '',
    isLoading: true,
    questionList: [],
    currentIndex: 0,
    currentQuestion: null,
    
    // 答题状态
    selectedAnswer: '', // 用户选的答案
    showAnswer: false,  // 是否显示解析
    isCorrect: false,   // 是否选对
    score: 0            // 答对的数量
  },

  onLoad(options) {
    // 接收上个页面传过来的题目类型（比如：四级真题）
    const topic = options.topic || '语法突破';
    this.setData({ topic: topic });
    this.fetchAIGeneratedQuestions(topic);
  },

  fetchAIGeneratedQuestions(topic) {
    this.setData({ isLoading: true });
    
    wx.request({
      // 调用我们刚写的超牛的 DeepSeek 接口
      url: `${app.globalData.baseUrl}/api/exam/generate`,
      method: 'GET',
      data: { topic: topic },
      timeout: 60000, // 给他60秒思考人生
      success: (res) => {
        if (res.data.code === 200 && res.data.data.length > 0) {
          const questions = res.data.data;
          this.setData({
            isLoading: false,
            questionList: questions,
            currentIndex: 0,
            currentQuestion: questions[0]
          });
        } else {
          wx.showModal({ title: '出题失败', content: res.data.msg, showCancel: false, success: () => { wx.navigateBack(); } });
        }
      },
      fail: () => {
        wx.showModal({ title: '网络超时', content: 'AI老师思考太久了，请退出重试', showCancel: false, success: () => { wx.navigateBack(); } });
      }
    });
  },

  // 用户点击选项
  selectOption(e) {
    // 如果已经显示解析了，就不让再点了（不能改答案）
    if (this.data.showAnswer) return;

    const selectedOpt = e.currentTarget.dataset.opt;
    const correctOpt = this.data.currentQuestion.answer;
    const isRight = (selectedOpt === correctOpt);

    this.setData({
      selectedAnswer: selectedOpt,
      isCorrect: isRight,
      showAnswer: true, // 展开解析
      score: isRight ? this.data.score + 1 : this.data.score
    });

    if (isRight) {
      wx.vibrateShort(); // 答对震动一下给予正反馈
    }
  },

  // 点击下一题
  nextQuestion() {
    let nextIdx = this.data.currentIndex + 1;
    if (nextIdx < this.data.questionList.length) {
      this.setData({
        currentIndex: nextIdx,
        currentQuestion: this.data.questionList[nextIdx],
        selectedAnswer: '',
        showAnswer: false,
        isCorrect: false
      });
    } else {
      // 题目做完了
      wx.showModal({
        title: '挑战完成！',
        content: `恭喜你完成练习，做对 ${this.data.score} 题，做错 ${this.data.questionList.length - this.data.score} 题。`,
        showCancel: false,
        success: () => {
          wx.navigateBack(); // 退回到主页面
        }
      });
    }
  }
})