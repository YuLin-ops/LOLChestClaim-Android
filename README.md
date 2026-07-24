# LOL每日宝箱领取 - Android版

LOL每日宝箱领取工具，支持一键领取全服蓝色精粹。

## 功能特点

- QQ空间登录，自动获取登录Cookie
- 支持全服一键领取蓝色精粹
- 实时显示领取进度和结果
- 统计成功、限购、失败数量
- 计算总计领取的蓝色精粹数量

## 技术栈

- Java 8
- Android SDK 34
- OkHttp 4.12.0
- Material Design

## 构建要求

- JDK 17+
- Android SDK 34

## 构建命令

```bash
./gradlew assembleRelease
```

## API接口

领取接口: `https://apps.game.qq.com/daoju/igw/main`

## 注意事项

- 使用 LOL 客户端 User-Agent 进行请求
- 请求间隔1秒避免服务器限流
- 请求头包含 Origin 和 Referer