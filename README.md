# bgmdown_android
番剧下载原生 Android 版本

## 打包提醒
为了保护部分代码，可以使用NP管理器将部分类和方法用Dex2C转换为C代码增加安全性。
 - 通常只需要将Activity下的onCreate以及Application相关的方法需要加密。
 - 也可直接加密重要的类。
 - 更改完成后需要使用项目私有签名进行重签名。
类保护配置规则帮助可在NP管理器找到，事例代码：

`m20.bgm.downloader.MainActivity onCreate
m20.bgm.downloader.MainApplication onCreateConfig`

NP管理器：https://github.com/githubXiaowangzi/NP-Manager
