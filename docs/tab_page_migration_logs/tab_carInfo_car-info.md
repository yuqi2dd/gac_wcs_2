# `tab_carInfo` 车辆信息 -> `/case-manager/tabs/car-info`

## 页签信息

- `TAB_PAGE_CODE`: `tab_carInfo`
- 中文名: `车辆信息`
- 英文名: `carInfo`
- 旧 URL: `base/carInfo/CarInfoTaskHandle.jsp?objectName=CarInfo&objectEvent=ViewCarInfoList`
- 新 route: `/case-manager/tabs/car-info`
- SQL 状态: `db_script/update_tab_page.sql` 已追加更新语句

## 范围结论

- 本轮仅迁移零售版 `CarInfoWebAction + CarInfoTaskHandle.jsp`
- 不处理 `SMECarInfoWebAction` / `SMECarInfoTaskHandle.jsp`
- 不迁移导入、导出和隐藏删除按钮

## 可见性与挂载

- 动态页签配置来源: `CT_TAB_PAGE_LINK`
- 旧任务详情入口:
  - `WCS/war/base/task/taskview.jsp`
  - `WCS/war/collection/agent/cs/caseview.jsp`
  - `WCS/war/base/collectionCaseQuery/caseview.jsp`
  - `WCS/war/base/SMECaseQuery/caseview.jsp`
- 旧入口透传参数:
  - `taskId`
  - `caseId`
  - `taskTypeId`
  - `contractNo`
  - `fromPage`
- 本轮新页签实际使用:
  - `caseId`
  - `contractNo` 仅做回显/保存兜底

## Legacy 证据

- JSP: `WCS/war/base/carInfo/CarInfoTaskHandle.jsp`
- WebAction: `WCS/src/net/atos/wcs/carInfo/CarInfoWebAction.java`
- 旧事件:
  - `ViewCarInfoList`
  - `AddCarInfo`
  - `DelCarInfo`
- 旧表单校验:
  - `drivingDistance` 必须为数字
  - 零售版 JSP 自带长度校验规则
  - SME JSP 额外补了 `vehicleNo` 长度不超过 12，本轮前端一并沿用

## JSP 功能盘点

- 顶部列表
  - 仅展示最近 3 条 `BD_CAR_INFO` 记录
  - 列: 车牌号码、车辆颜色、是否代购、是否粘贴GPS、车架号、发动机号、车型、车的年份、是否已收车
  - 操作: `查看`
- 默认加载
  - 首次进入时展示最新记录
  - `vehicleNo / vinNbr / engineNo / assetModelDsc` 默认优先取 `CM_CASE_SUM`
  - `carColor` 默认优先取 `BD_CAR_INFO_MAIN`
  - `isReposs` 默认会被 `caseSum.repossStatus` 覆盖
- 表单字段
  - `vehicleNo`
  - `carColor`
  - `isStrawbuyer`
  - `isGps`
  - `vinNbr`
  - `engineNo`
  - `assetModelDsc`
  - `carYear`
  - `isReposs`
  - `repossPerson`
  - `isSell`
  - `beforeRepossStatus`
  - `carLocation`
  - `carAppearance`
  - `carStatus`
  - `carStatusInfo`
  - `carControlman`
  - `carControlmanRel`
  - `carControlmanPhone`
  - `carControlmanName`
  - `carControlmanAddr`
  - `drivingDistance`
- 不纳入本轮
  - 删除链接旧页面默认 `display:none`
  - 导入、导出来自独立 JSP，不属于任务详情页签主闭环

## 国际化盘点

- `taskTabName.carInfo -> 车辆信息 -> Car Info`
- `carInfo.vehicleNo -> 车牌号码 -> vehicleNo`
- `carInfo.carColor -> 车辆颜色 -> car Color`
- `carInfo.isStrawbuyer -> 是否代购 -> is Strawbuyer`
- `carInfo.isGps -> 是否粘贴GPS -> is Gps`
- `carInfo.vinNbr -> 车架号 -> vinNumber`
- `carInfo.engineNo -> 发动机号 -> engine No`
- `carInfo.assetModelDsc -> 车型 -> asset ModelDsc`
- `carInfo.carYear -> 车的年份 -> car Year`
- `carInfo.isReposs -> 是否已收车 -> is Reposs`
- `carInfo.repossPerson -> 收车人 -> reposs Person`
- `carInfo.isSell -> 是否已售 -> is Sell`
- `carInfo.beforeRepossStatus -> 收车前状态 -> before Reposs Status`
- `carInfo.carLocation -> 车辆存放地点 -> car Location`
- `carInfo.carAppearance -> 车辆外观 -> car Appearance`
- `carInfo.carStatus -> 车辆状态 -> car Status`
- `carInfo.carStatusInfo -> 车辆状态说明 -> car Status Info`
- `carInfo.carControlman -> 车辆控制人 -> car Controlman`
- `carInfo.carControlmanRel -> 与客户的关系 -> car Controlman Rel`
- `carInfo.carControlmanPhone -> 联系方式 -> car Controlman Phone`
- `carInfo.carControlmanName -> 姓名 -> car Controlman Name`
- `carInfo.carControlmanAddr -> 车辆控制人车地址 -> car Controlman Addr`
- `carInfo.drivingDistance -> 行驶里程,单位(万公里) -> driving Distance`
- 英文字段沿用旧 properties 原值，质量一般但已在前端常量中保留映射

## 新实现映射

### 前端

- registry: `wcs_frontend/src/features/tab-page/registry.tsx`
- 组件: `wcs_frontend/src/features/tab-page/carInfo/index.tsx`
- API: `wcs_frontend/src/features/tab-page/carInfo/api.ts`
- types: `wcs_frontend/src/features/tab-page/carInfo/types.ts`

### 后端

- Controller: `CarInfoTabController`
- Service: `CarInfoTabService`
- DTO: `CarInfoTabDto`
- Request: `SaveCarInfoRequest`

## API 清单

- `GET /wcs/case-manager/tabs/car-info`
- `PUT /wcs/case-manager/tabs/car-info`

## 数据依赖与访问方式

- `BD_CAR_INFO`
  - 顶部历史记录与当前编辑主表
- `BD_CAR_INFO_MAIN`
  - 默认车辆主信息和颜色兜底
- `CM_CASE_SUM`
  - 默认车牌、车架号、发动机号、车型和保存后的同步回写
- 数据访问方式
  - JPA Repository
  - `CarInfoRepository` 新增按 `caseId + createTime desc` 读取最近三条方法

## 旧逻辑对齐点

- 新增记录时主动补 `CREATE_TIME`
  - 旧 JSP 列表只展示 `createTime is not null` 记录，新系统需要保证新建后立即可见
- 保存后同步回写
  - `CM_CASE_SUM.vehicleRegNbr`
  - `CM_CASE_SUM.vinNbr`
  - `CM_CASE_SUM.assetModelDsc`
  - `CM_CASE_SUM.engineNo`
- 保存后同步 upsert `BD_CAR_INFO_MAIN`
- `drivingDistance` 空值按 `0` 保存，保持旧 `actAddCarInfo` 逻辑

## 明确延期项

- SME 差异
  - SME 按 `caseId + contractNo` 取数并回写 `CM_CONTRACT_SUM`
  - 本轮不纳入，后续如 SME 任务命中 `tab_carInfo` 仍允许继续显示 placeholder
- 导入 / 导出
  - 来源于 `base/carInfo/import/*`、`base/carInfo/export/*`
  - 不属于任务详情页签主闭环
- 删除
  - 旧零售/SME JSP 都把删除入口隐藏，本轮不补

## 验证记录

- 待执行
  - 后端 `wcs_web` 编译
  - 前端 `npm run tsc`
  - 任务详情联调 `tab_carInfo`
