# 0000001104 公告管理 -> `/message-notice/notice-manage`

## 菜单信息

- `MODEL_ID`: `0000001104`
- 菜单名称: `公告管理`（用户所称「公共管理」按同组公告管理处理）
- 旧 WCS URL: `base/notice/noticelist.jsp?objectName=Notice&objectEvent=Query`
- 新路由: `/message-notice/notice-manage`
- 菜单 SQL: `db_script/init_sm_model_new_menu.sql` 已新增 `0000001104 -> /message-notice/notice-manage`
- 边界: 不迁 `Show` / `NoticeScollList` / `ViewDetailPub`（首页专用）、外部推送通道

## 旧系统入口与动作映射

- 入口 JSP
  - `WCS/war/base/notice/noticelist.jsp`
  - `WCS/war/base/notice/noticenew.jsp`
  - `WCS/war/base/notice/noticeview.jsp`
  - `WCS/war/base/notice/noticeupdate.jsp`
- WebAction
  - `WCS/frame/workbench/functions/message/web/NoticeWebAction.java`
- `objectEvent` 到新接口
  - `Query` -> `GET /message-notice/notice-manage/query`
  - `PreAdd` -> `GET /message-notice/notice-manage/pre-add`
  - `SaveNotice` -> `POST /message-notice/notice-manage/save`
  - `ViewDetail` -> `GET /message-notice/notice-manage/detail`
  - `PreUpdate` -> `GET /message-notice/notice-manage/pre-update`
  - `Update` -> `POST /message-notice/notice-manage/update`
  - `Remove` -> `POST /message-notice/notice-manage/delete`

## JSP 功能盘点

- 列表: 自己发布 ∪ 角色可读；仅创建人显示编辑/删除
- 新建: 标题、内容、是否推送、通知角色、失效日（默认业务日+AVAILABLE_DAYS）
- 编辑: 标题、内容、失效日
- 删除: 级联 `SM_NOTICE_READER`

## 国际化

- `Notice -> 公告 -> Notice`
- `NoticeTitle -> 公告标题 -> Notice Title`
- `SendNotice -> 发送公告 -> Send Notice`
- `noticeReader -> 通知角色 -> Notify Roles`
- `invalidDate -> 失效日期 -> Invalid Date`

## 新系统落地

- 前端
  - 路由: `/message-notice/notice-manage`
  - 页面: `wcs_frontend/src/pages/message-notice/notice-manage/`
  - 实现: `wcs_frontend/src/features/message-notice/notice-manage/`
- 后端
  - Controller: `com.worldline.wcs.web.messagenotice.noticemanage.controller.NoticeManageController`
  - Service: `com.worldline.wcs.web.messagenotice.noticemanage.service.NoticeManageService`
  - Entity: 复用 `legacyframe.Notice`、`legacycc.NoticeReader`

## API

- `GET /message-notice/notice-manage/query`
- `GET /message-notice/notice-manage/pre-add`
- `POST /message-notice/notice-manage/save`
- `GET /message-notice/notice-manage/detail`
- `GET /message-notice/notice-manage/pre-update`
- `POST /message-notice/notice-manage/update`
- `POST /message-notice/notice-manage/delete`

## 数据库依赖与访问方式

- 核心表: `SM_NOTICE`、`SM_NOTICE_READER`
- 序列: `HIBERNATE_SEQUENCE`（公告 ID）、`NOTICE_READER`（读者 ID）
- 列表/鉴权用 JDBC；写入用 JPA

## 验证清单

- 列表可见自己发的与角色可读公告
- 新建选角色、默认失效日、保存后可见
- 仅创建人可编辑/删除；越权返回错误
- 菜单 SQL、路由、接口、迁移日志一致
