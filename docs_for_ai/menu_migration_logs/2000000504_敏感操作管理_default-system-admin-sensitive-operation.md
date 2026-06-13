# 敏感操作管理迁移日志

## 菜单信息

- MODEL_ID: `2000000504`
- 菜单名称: 敏感操作管理
- 旧 WCS URL: `base/sensitiveHis/sensitiveHis.jsp?objectName=AppSensitiveHis&objectEvent=ViewList`
- 新 Angular 路由: `/default/system-admin/sensitive-operation`
- 前端目录: `wcs_frontend/src/app/pages/system-admin/sensitive-operation/`
- 后端入口: `SensitiveOperationController` / `SensitiveOperationService`
- 菜单来源: `SM_MODEL_NEW`

## 旧系统定位链路

- 菜单 SQL: `旧系统菜单l.sql` 中 `MODEL_ID = 2000000504`
- JSP: `WCS/war/base/sensitiveHis/sensitiveHis.jsp`
- Spring Bean: `WCS/config/spring_web_app.xml` 中 `AppSensitiveHisWebAction`
- Action: `WCS/app_src/net/atos/wcs/app/operation/web/SensitiveHisWebAction.java`
- Handler: `WCS/app_src/net/atos/wcs/app/operation/service/SensitiveHisHandler.java`
- Entity/HBM:
  - `WCS/src/net/atos/wcs/entity/appinfo/AppSensitiveHis.java`
  - `WCS/src/net/atos/wcs/entity/appinfo/AppSensitiveHis.hbm.xml`

## JSP 功能清单

- 查询条件:
  - `modleType`
  - `operator`
  - `operateTime1`
  - `operateTime2`
- 列表列:
  - `ModelType`
  - `operateType`
  - `operator`
  - `operateTime`
  - `Operation`，实际显示 `his.content`
- 页面能力:
  - 查询
  - 重置
  - 分页
  - 刷新
- 残留脚本:
  - JSP 中存在 `del()` JavaScript，但页面没有真实入口，也没有业务闭环；新系统不迁移该脚本

## 新系统实现映射

- 前端查询条件:
  - `modelType`
  - `operateType`
  - `operator`
  - `operateTimeRange`
- 前端会把 `operateTimeRange` 拆为:
  - `operateTimeFrom`
  - `operateTimeTo`
- 后端接口:
  - `POST /sensitive-operation/query`
- 后端过滤 DTO:
  - `modelType`
  - `operateType`
  - `operator`
  - `operateTimeFrom`
  - `operateTimeTo`
- 列表列:
  - `modelType`
  - `operateType`
  - `operator`
  - `operateTime`
  - `content`

## 字段与表映射

- 旧字段 `modleType` 在新系统统一规范为 `modelType`
- `App_Sensitive_HIS` 字段映射:
  - `ID -> id`
  - `MODLE_TYPE -> modelType`
  - `OPERATE_TYPE -> operateType`
  - `OPERATOR -> operator`
  - `OPERATE_TIME -> operateTime`
  - `CONTENT -> content`

## 国际化映射

- `sensitiveMaintainHistory`
  - zh: `敏感操作历史`
  - en: `Sensitive Maintain History`
- `ModelType`
  - zh: `模块类型`
  - en: `Model Type`
- `operateType`
  - zh: `操作类型`
  - en: `operate type`
- `operator`
  - zh: `操作人`
  - en: `operator`
- `operateTime`
  - zh: `操作时间`
  - en: `operate time`
- `Operation`
  - zh: `操作`
  - en: `Operation`

## 迁移决策

- 本菜单按旧系统真实能力迁移为只读历史列表，不新增增删改审批能力
- `operateType` 虽然旧 JSP 未显示为查询条件，但旧后端已支持；本次显式补齐为过滤字段
- `AppSensitiveConfig` 仅标注为敏感日志配置相关表，不纳入本菜单首版实现
- 后端排序统一为 `operateTime desc, id desc`

## 验证清单

- 登录后访问 `/default/system-admin/sensitive-operation` 页面可正常打开
- 查询区显示 `模块类型 / 操作类型 / 操作人 / 操作时间`
- `operateType` 可以单独过滤结果
- 时间范围会传成 `operateTimeFrom / operateTimeTo`
- 列表按 `操作时间` 倒序展示
- 菜单 SQL `2000000504` 指向 `/default/system-admin/sensitive-operation`
