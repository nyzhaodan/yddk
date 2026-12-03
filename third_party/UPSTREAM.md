# 第三方源码与许可

## NewBlackbox / BlackBox

- 上游：https://github.com/ALEX5402/NewBlackbox
- 固定提交：`89b59836c66f173756a4ae258cf379a957649820`
- 源码获取：GitHub 官方 codeload 固定提交 ZIP，不使用动态分支或第三方修改版 AAR。
- 许可证：Apache-2.0，原文保留在 `third_party/NewBlackbox/LICENSE`。
- 上游声明的原始框架包括 VirtualApp、VirtualAPK；交付时保留上游版权和许可说明。

本地裁剪：

1. 仅构建 `arm64-v8a`。
2. 删除默认构造执行的设备型号、系统属性伪装（`VirtualSpoof.cpp`）。
3. 删除反检测文件 Hook（`AntiDetection.cpp`）及反虚拟检测代理。
4. 恢复所有目标 App ContentProvider 的正常安装，不按美团、抖音等类名跳过安全 Provider。
5. 删除未使用的 Xposed 隐藏 JNI 接口。
6. 电话设备标识方法改为直接调用系统原方法，不返回伪造的 IMEI/设备 ID。
7. 因上述裁剪后不再存在 Dobby 引用，删除上游预编译 Dobby 静态库及链接配置。
8. 删除 DeviceIdProxy、AndroidIdProxy 残留源码；电话和基站信息直接调用系统原方法。
9. 位置服务代理仅修正虚拟应用包名，不提供虚拟定位，不修改定位结果或 Provider 状态。
10. 引擎配置固定关闭 Root 隐藏、Daemon、VPN 和 FLAG_SECURE 清除；代理组件不导出。
11. 权限清单收敛为 OTA 运行所需的白名单，移除电话、短信、通讯录、账户、无障碍式后台等无关权限。
12. 禁用自动 logcat 入口和远程日志上传；上游日志上传地址已从源码移除，崩溃信息仅保留本地日志能力。
13. 移除类加载时安装的多层崩溃拦截/堆栈过滤，验证和运行时不吞掉目标 App 异常，避免把失效分身误判为成功。

`third_party/NewBlackbox/poc` 是仅用于真机门槛验证的最小包，支持两个虚拟用户、安装、启动和清数据；不包含上游演示 UI、虚拟定位界面或发布业务逻辑。

`third_party/NewBlackbox/app` 是上游演示 App，只用于独立 PoC，不作为英达多开业务代码或 Release 依赖。其 `app/libs` 下与演示 UI 有关的 AAR 不进入英达多开交付包。

## xDL

- NewBlackbox 的 `Bcore/src/main/cpp/xdl*` 来源对应 HexHacking xDL。
- 上游：https://github.com/hexhacking/xDL
- 许可证：MIT。上游快照中的源码未带许可证头，已单独从官方仓库保存 `third_party/licenses/xDL-LICENSE`。

## 引擎内嵌 JAR

- `empty.jar`：引擎用于空 Dex 加载的运行时资产，包含 `classes.dex`。
- `junit.jar`：引擎自带测试支持资产，JAR 内保留 `LICENSE.txt`；不是英达多开业务功能依赖。
- 两者保留来源哈希审计；核心 native 源码目录不得新增来源不明的 `.a`、`.so`。

## 其他构建依赖

AndroidX、Material、FreeReflection、toml4j 等通过固定 Maven 坐标获取，遵循各自许可证。最终 Release 使用精简后的业务模块依赖清单，不继承上游演示 App 的地图、搜索框、角标等无关依赖。
