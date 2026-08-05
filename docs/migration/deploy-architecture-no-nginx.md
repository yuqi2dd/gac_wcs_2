# WCS 部署架构 · 无 nginx

> 新系统 **Linux** · 旧系统 **Windows Server** · F5 按域名分流 · **无 nginx**

## 拓扑

```mermaid
flowchart TB
  subgraph Clients["客户端"]
    BNew["浏览器 · 新域名"]
    ANew["手机 App · 新域名"]
    BOld["浏览器 · 旧域名"]
    AOld["手机 App · 旧域名"]
  end

  subgraph F5["F5"]
    VSNew["VS-NEW"]
    VSOld["VS-OLD"]
  end

  subgraph Linux["新系统 · Linux"]
    Web1["wcs_web-1<br/>静态前端 + API"]
    Web2["wcs_web-2<br/>静态前端 + API"]
    BatchNew["wcs_batch（新）×1<br/>Spring Boot · 单节点"]
  end

  subgraph Windows["旧系统 · Windows Server"]
    Wb1["workbench-1 · Tomcat"]
    Wb2["workbench-2 · Tomcat"]
    BatchOld["wcs_batch（旧）×1<br/>遗留批处理 · 单节点"]
  end

  DB[(Oracle · 共享)]

  BNew --> VSNew
  ANew --> VSNew
  BOld --> VSOld
  AOld --> VSOld

  VSNew --> Web1
  VSNew --> Web2
  VSOld --> Wb1
  VSOld --> Wb2

  Web1 --> DB
  Web2 --> DB
  BatchNew --> DB
  Wb1 --> DB
  Wb2 --> DB
  BatchOld --> DB
```

## F5 VS

| VS | 客户端 | Pool（OS） | 成员 |
|----|--------|------------|------|
| VS-NEW | 浏览器 / App · 新域名 | Linux · `pool_wcs_web` | wcs_web-1、wcs_web-2 |
| VS-OLD | 浏览器 / App · 旧域名 | Windows · `pool_workbench` | workbench-1、workbench-2 |

## 主机分区

### 新系统 · Linux

- **wcs_web ×2**：内嵌前端静态 + API（页面与 API 同域，免 CORS）
- **wcs_batch（新）×1**：Spring Boot，内网调度，**不经 F5**

### 旧系统 · Windows Server

- **workbench ×2**：Tomcat
- **wcs_batch（旧）×1**：遗留批处理，内网调度，**不经 F5**

## wcs_batch 新旧对照

| | wcs_batch（新） | wcs_batch（旧） |
|--|----------------|----------------|
| OS | Linux | Windows Server |
| 形态 | Spring Boot | 遗留批处理 |
| 节点 | 单节点（禁止双活） | 单节点（禁止双活） |
| 入口 | 不经 F5 | 不经 F5 |
| 数据库 | Oracle 共享 | Oracle 共享 |
| 切流 | 承接任务后启调度 | 对应任务停调度，避免双跑 |

## 路径

1. 新域名 → VS-NEW → Linux wcs_web-1/2 → Oracle  
2. 旧域名 → VS-OLD → Windows workbench-1/2 → Oracle  
3. 新批处理 → Linux wcs_batch（新）→ Oracle  
4. 旧批处理 → Windows wcs_batch（旧）→ Oracle  

## 说明

- F5 对 `wcs_web` / `workbench` 做池化负载，不是 1 对 1 绑客户端。
- 图上不画 web/workbench → batch 连线；batch 为旁路调度组件。
- 切流期同一业务批任务不要在新旧 batch 同时开启。
