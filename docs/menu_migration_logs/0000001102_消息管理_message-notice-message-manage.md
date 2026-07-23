# 0000001102 消息管理 -> `/message-notice/message-manage`

## 菜单信息

- `MODEL_ID`: `0000001102`
- 菜单名称: `消息管理`
- 旧 WCS URL: `base/message/receivemessage/receivemessagelist.jsp?objectName=Message&objectEvent=QueryReceive`
- 新路由: `/message-notice/message-manage`
- 菜单 SQL: `db_script/init_sm_model_new_menu.sql` 已新增 `0000001102 -> /message-notice/message-manage`
- 边界: 不迁 `PublishMessage` 旁路、`Other.jsp` 旧弹窗轮询、`MessageServlet` 空壳、App 侧费用减免专用 Message

## 旧系统入口与动作映射

- 入口 JSP
  - `WCS/war/base/message/receivemessage/receivemessagelist.jsp`
  - `WCS/war/base/message/receivemessage/receivemessageview.jsp`
  - `WCS/war/base/message/sendmessage/sendmessagelist.jsp`
  - `WCS/war/base/message/sendmessage/sendmessagenews.jsp`
  - `WCS/war/base/message/sendmessage/sendmessageview.jsp`
  - `WCS/war/base/message/message_header.jsp`
- WebAction
  - `WCS/frame/workbench/functions/message/web/MessageWebAction.java`
- `objectEvent` 到新接口
  - `QueryReceive` -> `GET /message-notice/message-manage/receive/query`
  - `QuerySend` -> `GET /message-notice/message-manage/send/query`
  - `PreAdd` -> `GET /message-notice/message-manage/send/pre-add`
  - `Add` -> `POST /message-notice/message-manage/send`
  - `ViewDetail` -> `GET /message-notice/message-manage/detail`
  - `ReplyAdd` -> `POST /message-notice/message-manage/reply`
  - `RemoveReply` -> `POST /message-notice/message-manage/reply/delete`
  - `RemoveReceiv` / `BatchRemoveReceiv` -> `POST /message-notice/message-manage/receive/delete`
  - `RemoveSend` -> `POST /message-notice/message-manage/send/delete`
  - `QueryNewMessage` -> `GET /message-notice/unread-count`

## JSP 功能盘点

- 收件列表：分页、未读加粗、查看（标已读）、单删、批量删
- 发件列表：分页、查看、删除发件侧记录、新建发送
- 新建：标题/内容、按岗位或个人、可选推送标识、候选岗位/用户（`SHIELD_MEG_POS` 屏蔽规则）
- 详情：内容、收件人、回复列表、回复、删除回复（回复人或发件人）

## 全局 Header（顶栏未读）

- 旧实现: `WCS/war/home.jsp` `Message(<span id="newmessage">)`，`loadSms()` 每 60s 调 `QueryNewMessage`
- 新实现: `HeaderStatus` 展示 `消息(N)` + Badge，60s 轮询 `GET /message-notice/unread-count`，点击跳转消息管理
- 未读语义: `SM_MESSAGE_RECEIVER` 中 `RECEIVER_ID=当前用户 AND IS_SENDER IS NULL AND MREAD='N'`
- 标已读/删收件后通过 `wcs:unread-message-refresh` 事件立即刷新
- 权限：消息为登录后基础能力。路由 `canViewMessageManage`（已登录即可），顶栏点击不因未配置菜单而 403。
  - 无 `message-notice.message-manage.execute`：侧栏不展示「消息管理」，页面内仍可查看；新建/删除/批量删除/回复等维护按钮隐藏
  - 有 execute：侧栏展示菜单，维护按钮可见

## 国际化

- `Message -> 消息 -> Message`
- `SendMessage -> 发送消息 -> Sent Messages`（页面 Tab 文案）
- `ReceiveMessage -> 收到消息 -> Received Messages`
- `MessageTitle -> 消息标题 -> Message Title`
- `Sender -> 发送人 -> Sender`
- `Content -> 内容 -> Content`

## 新系统落地

- 前端
  - 路由: `/message-notice/message-manage`
  - 页面: `wcs_frontend/src/pages/message-notice/message-manage/`
  - 实现: `wcs_frontend/src/features/message-notice/message-manage/`
  - 顶栏: `wcs_frontend/src/components/RightContent/HeaderStatus.tsx`
- 后端
  - Controller: `com.worldline.wcs.web.messagenotice.messagemanage.controller.MessageManageController`
  - Service: `com.worldline.wcs.web.messagenotice.messagemanage.service.MessageManageService`
  - Entity: 复用 `legacyframe.Message` / `MessageReceiver` / `MessageReply`

## API

- `GET /message-notice/unread-count`
- `GET /message-notice/message-manage/receive/query`
- `GET /message-notice/message-manage/send/query`
- `GET /message-notice/message-manage/send/pre-add`
- `POST /message-notice/message-manage/send`
- `GET /message-notice/message-manage/detail`
- `POST /message-notice/message-manage/reply`
- `POST /message-notice/message-manage/reply/delete`
- `POST /message-notice/message-manage/receive/delete`
- `POST /message-notice/message-manage/send/delete`

## 数据库依赖与访问方式

- 核心表: `SM_MESSAGE`、`SM_MESSAGE_RECEIVER`、`SM_MESSAGE_REPLY`
- 序列: `HIBERNATE_SEQUENCE`（对齐旧 Hibernate `sequence` generator）
- 列表分页与未读计数用 `NamedParameterJdbcTemplate`；写入用 JPA Repository

## 验证清单

- 顶栏未读数进入后立即加载，60s 刷新；点击进入消息管理
- 收件未读加粗，查看后变已读且未读数下降
- 发件新建（岗位/个人）、回复、删除回复、删除正常
- 详情展示接收人（userId 空格拼接）
- 越权查看/删除返回业务错误
