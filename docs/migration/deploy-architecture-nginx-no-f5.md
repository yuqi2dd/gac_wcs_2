# WCS 部署架构 · 新系统无 F5（nginx 入口）

> 新系统 **Linux**（不用 F5，nginx 做入口）· 旧系统 **Windows Server**（可保留 F5）

## 拓扑

```mermaid
flowchart TB
  subgraph Clients["客户端"]
    BNew["浏览器 · 新域名"]
    ANew["手机 App · 新域名"]
    BOld["浏览器 · 旧域名"]
    AOld["手机 App · 旧域名"]
  end

  subgraph Linux["新系统 · Linux · 无 F5"]
    VIP["nginx VIP<br/>Keepalived"]
    Ng1["nginx-1"]
    Ng2["nginx-2"]
    Web1["wcs_web-1 · API"]
    Web2["wcs_web-2 · API"]
    BatchNew["wcs_batch（新）×1<br/>Spring Boot · 单节点"]
  end

  subgraph Windows["旧系统 · Windows Server"]
    VSOld["F5 VS-OLD（可保留）"]
    Wb1["workbench-1 · Tomcat"]
    Wb2["workbench-2 · Tomcat"]
    BatchOld["wcs_batch（旧）×1<br/>遗留批处理 · 单节点"]
  end

  DB[(Oracle · 共享)]

  BNew --> VIP
  ANew --> VIP
  BOld --> VSOld
  AOld --> VSOld

  VIP --> Ng1
  VIP --> Ng2

  Ng1 --> Web1
  Ng1 --> Web2
  Ng2 --> Web1
  Ng2 --> Web2

  VSOld --> Wb1
  VSOld --> Wb2

  Web1 --> DB
  Web2 --> DB
  BatchNew --> DB
  Wb1 --> DB
  Wb2 --> DB
  BatchOld --> DB
```

## 流量怎么走

| 客户端 | 域名 | 入口 | 后端 |
|--------|------|------|------|
| 浏览器 / App | 新域名 | DNS → nginx VIP（无 F5） | 静态：本地 dist；API：upstream → wcs_web ×2 |
| 浏览器 / App | 旧域名 | F5 VS-OLD（可保留） | workbench ×2 |
| 批处理（新） | — | 内网 | Linux wcs_batch（新）×1 |
| 批处理（旧） | — | 内网 | Windows wcs_batch（旧）×1 |

## 主机分区

### 新系统 · Linux

nginx 同时做三件事：

1. **入口**：443 / SSL（替代 F5 VS-NEW）
2. **前端部署**：托管 `wcs_frontend`；SPA `try_files → index.html`
3. **API 负载**：upstream 全交叉到 wcs_web-1/2

另：**wcs_batch（新）×1**，不经 nginx VIP。

### 旧系统 · Windows Server

- **workbench ×2**：Tomcat（可经 F5 VS-OLD）
- **wcs_batch（旧）×1**：遗留批处理

## nginx 高可用（没有 F5 时）

| 方案 | 做法 | 适合 |
|------|------|------|
| 推荐：Keepalived + VIP | nginx-1/2 抢 VIP；DNS 指 VIP | 机房内双机，故障秒切 |
| DNS 轮询 | A 记录两个 nginx IP | 简单，切换依赖 TTL |
| 单机 + 冷备 | 一台对外 | 能接受短中断 |

## nginx upstream（必须全交叉）

| nginx | 可转发到 |
|-------|----------|
| nginx-1 | wcs_web-1、wcs_web-2 |
| nginx-2 | wcs_web-1、wcs_web-2 |

```nginx
upstream wcs_web {
    least_conn;
    server wcs_web-1:8080 max_fails=3 fail_timeout=30s;
    server wcs_web-2:8080 max_fails=3 fail_timeout=30s;
}
```

## wcs_batch 新旧对照

| | wcs_batch（新） | wcs_batch（旧） |
|--|----------------|----------------|
| OS | Linux | Windows Server |
| 形态 | Spring Boot | 遗留批处理 |
| 节点 | 单节点 | 单节点 |
| 入口 | 不经 nginx VIP | 不经 F5 |
| 库 | Oracle 共享 | Oracle 共享 |

## 路径

1. 新域名 → nginx VIP → nginx-1/2 → wcs_web-1/2 → Oracle  
2. 旧域名 → F5 VS-OLD → workbench-1/2 → Oracle  
3. 新批处理 → Linux wcs_batch（新）→ Oracle  
4. 旧批处理 → Windows wcs_batch（旧）→ Oracle  

## 合规注意

若公司规定「公网必须进 F5」，新域名不能用本方案，应改用：

- [有 nginx](./deploy-architecture-with-nginx.md)：F5 → nginx → wcs_web  
- [无 nginx](./deploy-architecture-no-nginx.md)：F5 → wcs_web  
