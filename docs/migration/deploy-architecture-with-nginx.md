# WCS 部署架构 · 有 nginx

> 新系统 **Linux** · 旧系统 **Windows Server** · F5 按域名分流 · **有 nginx**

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
    Ng1["nginx-1<br/>部署 wcs_frontend"]
    Ng2["nginx-2<br/>部署 wcs_frontend"]
    Web1["wcs_web-1 · API"]
    Web2["wcs_web-2 · API"]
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

  VSNew --> Ng1
  VSNew --> Ng2
  VSOld --> Wb1
  VSOld --> Wb2

  Ng1 --> Web1
  Ng1 --> Web2
  Ng2 --> Web1
  Ng2 --> Web2

  Web1 --> DB
  Web2 --> DB
  BatchNew --> DB
  Wb1 --> DB
  Wb2 --> DB
  BatchOld --> DB
```

## F5 VS

| VS | 客户端 | Pool | 成员 | 说明 |
|----|--------|------|------|------|
| VS-NEW | 浏览器 / App · 新域名 | `pool_nginx` | nginx-1、nginx-2 | F5 不直连 wcs_web |
| VS-OLD | 浏览器 / App · 旧域名 | `pool_workbench` | workbench-1、workbench-2 | 遗留 Tomcat |

## 主机分区

### 新系统 · Linux

- **nginx ×2**：部署 `wcs_frontend` 静态；SPA fallback；反代 `/api`
- **wcs_web ×2**：仅 API
- **wcs_batch（新）×1**：Spring Boot，内网，不经 F5 / nginx

### 旧系统 · Windows Server

- **workbench ×2**：Tomcat
- **wcs_batch（旧）×1**：遗留批处理，内网，不经 F5

## nginx upstream（必须全交叉）

| nginx | 可转发到 | 说明 |
|-------|----------|------|
| nginx-1 | wcs_web-1、wcs_web-2 | 同一 upstream 组 |
| nginx-2 | wcs_web-1、wcs_web-2 | 与 nginx-1 配置一致 |

禁止 nginx-1 只绑 web-1、nginx-2 只绑 web-2。

### 配置示意

```nginx
upstream wcs_web {
    least_conn;
    server wcs_web-1:8080 max_fails=3 fail_timeout=30s;
    server wcs_web-2:8080 max_fails=3 fail_timeout=30s;
}

location /api/ {
    proxy_pass http://wcs_web;
}
```

## wcs_batch 新旧对照

| | wcs_batch（新） | wcs_batch（旧） |
|--|----------------|----------------|
| OS | Linux | Windows Server |
| 形态 | Spring Boot | 遗留批处理 |
| 节点 | 单节点 | 单节点 |
| 入口 | 不经 F5 / nginx | 不经 F5 |
| 库 | Oracle 共享 | Oracle 共享 |

## 路径

1. 新域名 → VS-NEW → nginx-1/2 →（静态本地；/api → wcs_web-1/2）→ Oracle  
2. 旧域名 → VS-OLD → workbench-1/2 → Oracle  
3. 新批处理 → Linux wcs_batch（新）→ Oracle  
4. 旧批处理 → Windows wcs_batch（旧）→ Oracle  

## 与「无 nginx」差别

| 点 | 有 nginx | 无 nginx |
|----|----------|----------|
| 新域名入口 | F5 → nginx → wcs_web | F5 → wcs_web |
| 前端部署 | nginx 托管 dist | 打进 wcs_web 静态目录 |
| 适合 | 前端独立发版、精细缓存 | 少组件、前后端同发 |

页面与 API 仍同域（都经新域名），免 CORS。
