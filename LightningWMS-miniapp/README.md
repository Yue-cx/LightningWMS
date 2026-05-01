# 闪电仓消费者小程序

这是闪电仓业务管理系统的普通消费者端，基于 uni-app + 微信小程序实现。

## 页面结构

- 首页：展示快捷入口、分类推荐和热销商品。
- 商品：按分类和关键词浏览商品，可加入购物车。
- 购物车：维护购买数量，进入订单结算。
- 我的：微信登录、订单入口、地址管理和退出登录。

## 运行方式

1. 使用 HBuilderX 打开 `LightningWMS-miniapp`。
2. 确认 `manifest.json` 中 `mp-weixin.appid` 为你的微信小程序 AppID。
3. 后端启动在 `http://localhost:8080`。
4. 微信开发者工具本地调试时，建议勾选“不校验合法域名、web-view、TLS 版本以及 HTTPS 证书”。
5. HBuilderX 选择“运行到小程序模拟器 -> 微信开发者工具”。

## 后端配置

微信登录依赖后端环境变量：

- `WECHAT_MINIAPP_APP_ID`
- `WECHAT_MINIAPP_APP_SECRET`

若需要真机调试，请把 `config/index.js` 中的 `API_BASE_URL` 改为电脑局域网 IP 对应的后端地址，例如 `http://192.168.1.10:8080`。

