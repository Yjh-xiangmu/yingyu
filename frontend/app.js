App({
  onLaunch() {
    // 可以在这里做全局的初始化，比如检查 token
  },
  globalData: {
    userInfo: null,
    baseUrl: 'http://192.168.10.105:8080' // 你的后端局域网IP
  }
})