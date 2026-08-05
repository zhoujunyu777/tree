Component({
  properties: {
    title: {
      type: String,
      value: ''
    },
    showBack: {
      type: Boolean,
      value: true
    },
    immersive: {
      type: Boolean,
      value: false
    }
  },

  data: {
    statusBarHeight: 20,
    navBarHeight: 44
  },

  lifetimes: {
    attached() {
      this.updateNavigationSize()
    }
  },

  methods: {
    updateNavigationSize() {
      try {
        const windowInfo = wx.getWindowInfo
          ? wx.getWindowInfo()
          : wx.getSystemInfoSync()
        const menuButton = wx.getMenuButtonBoundingClientRect()
        const statusBarHeight = windowInfo.statusBarHeight || 20
        const menuButtonTop = menuButton.top || statusBarHeight + 4
        const menuButtonHeight = menuButton.height || 32
        const navBarHeight = (menuButtonTop - statusBarHeight) * 2 + menuButtonHeight

        this.setData({
          statusBarHeight,
          navBarHeight: navBarHeight > 0 ? navBarHeight : 44
        })
      } catch (e) {
        this.setData({ statusBarHeight: 20, navBarHeight: 44 })
      }
    },

    onBack() {
      const pages = getCurrentPages()
      if (pages.length > 1) {
        wx.navigateBack()
        return
      }
      wx.switchTab({ url: '/pages/index/index' })
    }
  }
})
