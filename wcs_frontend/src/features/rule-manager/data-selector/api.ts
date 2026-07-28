import { deleteApi, getApi, postApi, putApi } from '@/shared/http';
import type {
  DataSelectorListResponse,
  DataSelectorRowDetail,
  DataSelectorSaveRequest,
  ResultOption,
} from './types';

/** 按菜单 API 前缀封装 DataSelector 条件维护接口。 */
export function createDataSelectorApi(apiPrefix: string) {
  return {
    list: () => getApi<DataSelectorListResponse>(`${apiPrefix}/list`),
    detail: (rowId: string) =>
      getApi<DataSelectorRowDetail>(
        `${apiPrefix}/detail/${encodeURIComponent(rowId)}`,
      ),
    resultOptions: () =>
      getApi<ResultOption[]>(`${apiPrefix}/result-options`),
    create: (payload: DataSelectorSaveRequest) =>
      postApi<void>(`${apiPrefix}/create`, payload),
    update: (rowId: string, payload: DataSelectorSaveRequest) =>
      putApi<void>(
        `${apiPrefix}/update/${encodeURIComponent(rowId)}`,
        payload,
      ),
    remove: (rowId: string) =>
      deleteApi<void>(`${apiPrefix}/delete/${encodeURIComponent(rowId)}`),
  };
}
