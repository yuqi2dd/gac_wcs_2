# Portfolio频率设置迁移日志

## 菜单信息

- MODEL_ID: `2000030002`
- 菜单名称: `Portfolio频率设置`
- 旧 WCS URL: `base/portfolioReview/portfolioRate.jsp?objectName=portfolio&objectEvent=UpdatePortfolioRate`
- 新 Angular 路由: `/default/biz-parameters/portfolio-rate`
- 前端目录: `wcs_frontend/src/app/pages/biz-parameters/portfolio-rate/`
- 后端接口: `PortfolioFreqController`
- 菜单来源: `SM_MODEL_NEW`
- 菜单 SQL: `db_script/init_sm_model_new_menu.sql` 已补入 `2000030002 -> /default/biz-parameters/portfolio-rate`

## 旧系统入口

- 入口 JSP: `WCS/war/base/portfolioReview/portfolioRate.jsp`
- 编辑 JSP: `WCS/war/base/portfolioReview/editPortfolioRate.jsp`
- `objectName`: `portfolio`
- `objectEvent`:
  - `PortfolioRateList -> PortfolioWebAction.actPortfolioRateList`
  - `EditPortfolioRate -> PortfolioWebAction.actEditPortfolioRate`
  - `UpdatePortfolioRate -> PortfolioWebAction.actUpdatePortfolioRate`

## 旧页面功能

- 列表展示字段:
  - 催收阶段
  - 频率（天数）
  - 更新人
  - 更新时间
- 可用操作:
  - 编辑
  - 返回列表
- 编辑页字段:
  - 催收阶段，只读
  - 频率（天数），可编辑
- 校验:
  - `pflFreq` 必须为整数
  - 旧页仅允许维护单条阶段频率配置

## 国际化

- 旧页展示以中文为主，未发现独立英文文案页。
- 新前端沿用 i18n key：
  - `Portfolio频率设置 -> Portfolio Frequency Setting`
  - `编辑Portfolio频率设置 -> Edit Portfolio Frequency Setting`
  - `催收阶段 -> Collection Stage`
  - `频率（天数） -> Frequency (Days)`
  - `更新人 -> Updated By`
  - `更新时间 -> Updated Time`
  - `编辑 -> Edit`
  - `刷新 -> Refresh`

## 新系统实现

- 前端:
  - 列表页 + 编辑弹窗
  - 路由: `/default/biz-parameters/portfolio-rate`
  - 页面组件: `portfolio-rate.component.ts`
  - 弹窗表单: `portfolio-rate-form.config.ts`
- 后端:
  - `GET /wcs/portfolio/freq/query`
  - `GET /wcs/portfolio/freq/detail`
  - `POST /wcs/portfolio/freq/update`
- 数据访问:
  - 表: `PORTFOLIO_FREQ`
  - 主键: `CASE_TYPE_ID`
  - 更新字段: `PFL_FREQ`, `UPDATE_TIME`, `UPDATE_BY`
  - 关联查表: `TH_CASE_TYPE`, `SM_USER`

## 问题与说明

- 本次仅迁移频率配置功能，不迁移 `PortfolioReview` 案件提醒清单。
- 旧系统未提供明确英文列表页，本次英文展示按 `TH_CASE_TYPE` / `SM_USER` 的英文列回填。
- 更新时采用新后端当前登录用户与当前时间戳，不再依赖旧 JSP 的页面变量。

## 验证清单

- [ ] `/home` 菜单返回包含 `/default/biz-parameters/portfolio-rate`
- [ ] 进入页面后列表显示三类阶段频率
- [ ] 编辑弹窗可修改频率并保存
- [ ] 频率非法值校验拦截
- [ ] 保存后列表刷新，更新人/更新时间同步变化
- [ ] 中英文切换后标题、列名和按钮文案正常
