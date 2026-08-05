import { request } from '@umijs/max';

export type ApiResponse<T> = {
  success: boolean;
  code: number;
  message: string;
  data: T;
  traceId?: string;
};

export type PageInfo<T> = {
  pageIndex: number;
  pageSize: number;
  total: number;
  list: T[];
};

export type SearchPayload<TFilters> = {
  pageIndex: number;
  pageSize: number;
  filters: TFilters;
  sort?: unknown[];
  filter?: unknown[];
};

/** items 分页（biz-parameters 等） */
export type ItemsPage<T> = {
  items: T[];
  total: number;
  page?: number;
  size?: number;
  pages?: number;
  first?: boolean;
  last?: boolean;
};

/** ProTable request 统一返回结构 */
export type ProTablePageResult<T> = {
  data: T[];
  success: true;
  total: number;
};

/** 将 items 分页适配为 ProTable */
export const adaptItemsPage = <T>(page: ItemsPage<T>): ProTablePageResult<T> => ({
  data: page.items ?? [],
  success: true,
  total: page.total ?? 0,
});

/** 将 PageInfo 分页适配为 ProTable */
export const adaptPageInfo = <T>(page: PageInfo<T>): ProTablePageResult<T> => ({
  data: page.list ?? [],
  success: true,
  total: page.total ?? 0,
});

export const unwrapApiResponse = <T>(response: ApiResponse<T>) => {
  if (!response.success || response.code !== 200) {
    throw new Error(response.message || '请求失败');
  }

  return response.data;
};

export const getApi = async <T>(
  url: string,
  options?: Record<string, unknown>,
) =>
  unwrapApiResponse(
    await request<ApiResponse<T>>(url, {
      method: 'GET',
      ...(options ?? {}),
    }),
  );

export const postApi = async <T>(
  url: string,
  data?: unknown,
  options?: Record<string, unknown>,
) =>
  unwrapApiResponse(
    await request<ApiResponse<T>>(url, {
      method: 'POST',
      data,
      ...(options ?? {}),
    }),
  );

export const putApi = async <T>(
  url: string,
  data?: unknown,
  options?: Record<string, unknown>,
) =>
  unwrapApiResponse(
    await request<ApiResponse<T>>(url, {
      method: 'PUT',
      data,
      ...(options ?? {}),
    }),
  );

export const deleteApi = async <T>(
  url: string,
  options?: Record<string, unknown>,
) =>
  unwrapApiResponse(
    await request<ApiResponse<T>>(url, {
      method: 'DELETE',
      ...(options ?? {}),
    }),
  );
