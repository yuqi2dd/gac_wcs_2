// 统一通过运行时注入的 env.js（window.__env__）读取环境变量。
// 不再依赖 environment.prod.ts 文件替换。
interface RuntimeEnv {
  API_URL?: string;
  IS_MOCK?: boolean;
  EXTERNAL_LOGIN?: boolean;
}

const runtimeEnv = (window as Window & { __env__?: RuntimeEnv }).__env__ ?? {};
export const localUrl = runtimeEnv.API_URL ?? '';

export const environment = {
  isMock: runtimeEnv.IS_MOCK ?? true,
  production: true,
  externalLogin: runtimeEnv.EXTERNAL_LOGIN ?? false
};

/*
 * For easier debugging in development mode, you can import the following file
 * to ignore zone related error stack frames such as `zone.run`, `zoneDelegate.invokeTask`.
 *
 * This import should be commented out in production mode because it will have a negative impact
 * on performance if an error is thrown.
 */
// import 'zone.js/plugins/zone-error';  // Included with Angular CLI.
