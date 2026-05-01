module.exports = {
  publicPath: "./",
  devServer: {
    port: 9527,
    open: false,
    client: {
      overlay: false
    },
    proxy: {
      [process.env.VUE_APP_BASE_API || "/api"]: {
        target: "http://localhost:8080",
        changeOrigin: true
      }
    }
  }
};
