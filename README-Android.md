# ppSR Android 独立版

APK 内嵌 Python 3.14、Flask、Requests 和 Protobuf 等运行依赖，通过 Android 前台服务运行。
当前源码与 APK 均不包含服务端目录或资源包。

## 公告与强制更新

仓库根目录的 `update.json` 可直接修改公告和更新链接。`announcement_title`、
`announcement_body` 是公告内容，`announcement_id` 改变后会视为新公告；用户勾选
“不再显示此公告”后，旧编号不会再次弹出。

`latest_version_code` 要和 `app/build.gradle` 的 `versionCode` 保持一致。已安装版本号
更小时，App 会强制弹出更新窗口并打开 `download_url`（夸克网盘链接）；当前配置使用
`https://pan.quark.cn/s/e99add200b01`。纯公告修改只需推送根目录 `update.json`，无需重新构建。
发布 APK 时先递增 `app/build.gradle` 的 `versionCode` 并等待云构建，再将 APK 上传夸克，
最后更新 `latest_version_code` 和 `download_url`。此 APK 起支持远程强制更新；更早的 APK
需要先手动安装一次。

## 服务端安装和更新

v27 首次打开并授予存储权限后，会从以下地址下载服务端。由旧版升级时也会重新下载一次。

`https://file.garden/aewBviVxx2XDWgM-/4.8.5X/build.zip`

- 首页显示下载进度，可在失败后重试。App 先在缓存目录解压、校验文件，再将包内
  `build/` 下的运行文件安装到 `Download/ppSR`，跳过 Windows 打包产物。
- 再次打开时会检查安装标记和关键文件，安装完整时不重复下载。停止服务后点“检查更新”
  可从同一地址重新下载。服务端自行处理热更新，App 不会补写热更新条目。
- 安装保留 `misc/persistent.json`、其迁移备份、`misc/freesr-data.json` 和 `logs/`。
  其他自定义文件请先备份。
- v27 的下载地址在 `PayloadVersion.SOURCE`。根目录 `update.json` 的 `payload_url`
  供 v26 的“检查更新”使用。旧客户端要获得场景配置修复和新版界面，请安装新版 APK。

## 云端编译

1. 向 `main` 推送应用源码后自动触发 **Build standalone Android APK**，也可以在 Actions 页面手动运行。
2. 构建完成后下载 `ppSR-Standalone-APKs`，其中包含 debug 和 release APK。

## 启动与密码

点击“启动服务器”会打开密码输入框。首次使用必须输入服主提供的密码；之后可以留空继续使用
已保存密码。服主更新密码后，再次输入新密码即可覆盖旧密码。

密码保存在 `/storage/emulated/0/Download/ppSR/misc/persistent.json` 中。Python 启动桥会调用
服务端原有的 `check_access` 校验，密码错误或过期时不会启动服务器。

首次启动必须授予“所有文件访问”权限。App 会自动创建 `Download/ppSR`，把完整服务端安装到
该目录并直接从此处运行；不需要手动创建文件夹。

启动服务器后，点击“打开 SRTools 完整配置”，网站使用默认的 `RobinSR` 和
`http://localhost:21000` 连接。点击 **Sync** 后，角色、终结技能量、技能、光锥、遗器、怪物
和战斗配置会完整保存到 `misc/freesr-data.json`。服务端内置的 `/srtools` 路由支持网站所需的
`POST`、`OPTIONS` 和跨域响应。

## 界面与功能

启动页参考 `Pape7rlane/paper-airplane`：全屏图片背景、暗色遮罩、白色标题、服务器状态和
半透明功能按钮。页面标题为 `ppSR`，版本为 `4.8.5X`。

- 直接启动/停止 `127.0.0.1:21000` 本地服务。
- 切换开拓者和三月七命途。
- 按命途选角、整个命途加入、手输 ID、删除和清空配队。
- 服务通过 Android 前台通知持续运行。
- 在 App 内实时查看服务器输出，关闭日志窗口不会停止服务。
- 启动日志按模块加载、配置、密码、资源和网络服务分阶段显示。
- 更新 APK 时保留 `persistent.json` 和 `freesr-data.json`。

## 旧版场景配置

v27 已移除控制面板中的地图工具，请直接打开游戏内地图进行传送。

当 `scene.entry_id` 缺失或无效时，启动时使用下载的地图资源查找旧 `plane_id` 对应的入口。
找不到入口或坐标不完整时会回到 4.8.5X 的默认出生点。首次写回前会在 `misc` 中保存
`persistent.json.pre-entry-id.bak`，不会覆盖已有备份。有效入口及坐标无需迁移。

## PNG 图标和背景

Manifest 和图标切换功能直接读取 `res/drawable-nodpi` 中的图片：

- `icon_default.png`：默认桌面图标。
- `icon_round.png`：圆形图标选项。
- `icon_alt.png`：备用图标选项。
- `background.webp`：启动界面全屏背景。

替换同名 WebP 背景或 PNG 图标后重新云编译，不需要修改 Java。App 内可在三套已打包 PNG 之间切换。
原 `run.sh` 继续保留，但 APK 不会执行它。
