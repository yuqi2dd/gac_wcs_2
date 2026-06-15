# 会计事件配置迁移日志

## 菜单信息

- MODEL_ID: `0000000302`
- 菜单名称: `会计事件配置`
- 旧 WCS URL: `base/acoountEventCode/accEventCodelists.jsp?objectName=AccountEventCode&objectEvent=ViewList`
- 新 Angular 路由: `/default/biz-parameters/account-event-code`
- 前端目录: `wcs_frontend/src/app/pages/biz-parameters/account-event-code/`
- 后端入口: `AccountEventCodeController` / `AccountEventCodeService`
- 菜单来源: `SM_MODEL_NEW`
- 菜单 SQL: `db_script/init_sm_model_new_menu.sql` 已补充 `0000000302 -> /default/biz-parameters/account-event-code`

## 旧系统入口与功能

- 入口 JSP:
  - `WCS/war/base/acoountEventCode/accEventCodelists.jsp`
  - `WCS/war/base/acoountEventCode/accEventCodenew.jsp`
  - `WCS/war/base/acoountEventCode/accEventCodeupdate.jsp`
  - `WCS/war/base/acoountEventCode/accEventCodeviews.jsp`
- `objectName`: `AccountEventCode`
- `objectEvent` 与旧 Action:
  - `ViewList -> AccountEventCodeWebAction.actViewList`
  - `ViewDetail -> AccountEventCodeWebAction.actViewDetail`
  - `Add -> AccountEventCodeWebAction.actAdd`
  - `PreUpdate -> AccountEventCodeWebAction.actPreUpdate`
  - `Update -> AccountEventCodeWebAction.actUpdate`
  - `Remove -> AccountEventCodeWebAction.actRemove`
- 旧页面能力:
  - 列表展示 `eventKey`、`mainEventType`、`mainEventDec`、`subEventType`、`subEventDec`、`amountCode`、`amountDec`。
  - 支持 `查看`、`编辑`、`删除`、`新增`、`返回`。
  - 新增页校验 `eventKey` 必填并转大写，`mainEventType`/`subEventType`/`amountCode` 必填且为数字，描述字段长度限制。
  - 详情页额外展示 `updateUserId`、`updateDt`。

## 国际化字段

- `AccountEventCode -> 会计事件配置 -> Accounting Event Configuration`
- `eventKey -> 主键 -> Event Key`
- `mainEventType -> 主事件编号 -> Main Event Type`
- `mainEventDec -> 主事件描述 -> Main Event Description`
- `subEventType -> 子事件编号 -> Sub Event Type`
- `subEventDec -> 子事件描述 -> Sub Event Description`
- `amountCode -> Amount编号 -> Amount Code`
- `amountDec -> Amount编号描述 -> Amount Code Description`
- `updateUserId -> 更新人 -> Update User ID`
- `updateDate -> 更新日期 -> Update Date`

## 新系统实现

- 前端:
  - `biz-parameters-routing.ts` 新增 `account-event-code` 子路由。
  - 页面复用 `app-query-form`、`app-data-list`、`FormModalService`，实现列表、查询、分页、查看、新增、编辑、删除。
  - 查询字段覆盖旧 metadata 中主要可查询项，折叠区承载次要字段。
  - 新增和编辑表单在提交前统一 `trim`，并把 `eventKey` 转为大写。
- 后端:
  - `GET /wcs/account/event/code/query`
  - `GET /wcs/account/event/code/viewdetail`
  - `GET /wcs/account/event/code/preadd`
  - `POST /wcs/account/event/code/add`
  - `GET /wcs/account/event/code/preupdate`
  - `POST /wcs/account/event/code/update`
  - `DELETE /wcs/account/event/code/remove/{eventKey}`

## 数据库与访问方式

- 目标表: `SM_ACCOUNT_EVENT_CODE`
- 主键: `EVENT_KEY`
- 关键字段:
  - `MAIN_EVENT_TYPE`
  - `MAIN_EVENT_DEC`
  - `SUB_EVENT_TYPE`
  - `SUB_EVENT_DEC`
  - `AMOUNT_CODE`
  - `AMOUNT_DEC`
  - `UPDATE_USER_ID`
  - `UPDATE_DT`
- 数据访问选择:
  - 单表配置类 CRUD，使用 JPA Entity + Repository + Specification。
  - 列表默认排序沿用旧逻辑 `MAIN_EVENT_TYPE asc, AMOUNT_CODE asc`。
  - `updateDt` 查询为兼容旧字符串日期过滤，使用 `TO_CHAR(UPDATE_DT, 'yyyy-MM-dd')` 做低频配置表筛选。

## 问题记录

- 旧系统 `accEventCodenew.jsp` 表单 `maxlength` 与 metadata/hbm 长度不完全一致，本轮按旧前端校验要求收敛为 `eventKey <= 50`、`描述 <= 50`。
- 旧系统保存后会刷新 `AccEventCache`，新系统当前未发现对应运行时缓存依赖，本轮不迁移缓存刷新逻辑。
- `wcs_frontend/src/mocks/business/home.ts` 存在历史编码问题，如需补 mock 菜单项，应避免覆盖该文件其他非 UTF-8 内容。

## 验证清单

- [ ] `/home` 返回菜单包含 `/default/biz-parameters/account-event-code`
- [ ] 点击菜单进入会计事件配置页面
- [ ] 查询、重置、分页、刷新可用
- [ ] 查看弹窗展示全部字段，包含更新人和更新日期
- [ ] 新增时 `eventKey` 自动转大写，重复主键返回业务错误
- [ ] 编辑时 `eventKey` 只读
- [ ] 删除确认后列表刷新
- [ ] 中英文切换后字段标签可正常显示
