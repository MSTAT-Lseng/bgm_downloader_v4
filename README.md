# bgmdown_android
番剧下载原生 Android 版本

## 打包注意
为了保护部分代码，可以使用NP管理器将部分类用Dex2C转换为C代码增加安全性，然后用MT管理器将不需要的类还原提升性能。
 - 通常是MainActivity下的onCreate方法需要。
 - 更改完成后需要使用项目私有签名进行重签名。

NP管理器：https://github.com/githubXiaowangzi/NP-Manager
