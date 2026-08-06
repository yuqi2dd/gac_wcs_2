# WCS 部署架构方案（导出）

三套目标部署方案，对应 Canvas 旁路视图的可分享 Markdown 导出。

| 方案 | 文件 | 新系统入口 |
|------|------|------------|
| 无 nginx | [deploy-architecture-no-nginx.md](./deploy-architecture-no-nginx.md) | F5 → Linux wcs_web |
| 有 nginx | [deploy-architecture-with-nginx.md](./deploy-architecture-with-nginx.md) | F5 → Linux nginx → wcs_web |
| 新系统无 F5 | [deploy-architecture-nginx-no-f5.md](./deploy-architecture-nginx-no-f5.md) | DNS → Linux nginx VIP → wcs_web |
| 单机开发 | [deploy-dev-single.md](./deploy-dev-single.md) | 公网 IP:8088 → wcs_web；前端外置 `/home/wcs/wcs-frontend` |

共性：

- 新系统 **Linux**，旧系统 **Windows Server**
- 浏览器 / 手机 App 都按 **新域名 / 旧域名** 分流
- **wcs_batch（新）** 与 **wcs_batch（旧）** 各单节点、不经入口负载，共享 Oracle
- 有 nginx 时，每台 nginx upstream **全交叉**到两台 wcs_web
