import { getApi, postApi, type PageInfo, type SearchPayload } from '@/shared/http';
import { saveBlob } from '@/utils/file';
import { request } from '@umijs/max';
import type {
  AutoAssignLogDefaults,
  AutoAssignLogFilters,
  AutoAssignLogRow,
} from './types';

/** 获取默认派案日期区间（业务日期回落最近一个月） */
export const getAutoAssignLogDefaults = () =>
  getApi<AutoAssignLogDefaults>('/outsource/auto-assign-logs/defaults');

/** 分页查询外包自动派案记录 */
export const queryAutoAssignLogs = (
  payload: SearchPayload<AutoAssignLogFilters>,
) =>
  postApi<PageInfo<AutoAssignLogRow>>(
    '/outsource/auto-assign-logs/query',
    payload,
  );

/**
 * 按当前筛选条件导出派案记录 Excel。
 * 后端返回文件流；失败时尝试解析 JSON message。
 */
export const exportAutoAssignLogs = async (filters: AutoAssignLogFilters) => {
  const response = await request<Blob>('/outsource/auto-assign-logs/export', {
    method: 'POST',
    data: filters,
    responseType: 'blob',
    getResponse: true,
    skipErrorHandler: true,
  });

  if (response.status < 200 || response.status >= 300) {
    let message = '导出失败';
    try {
      const payloadText = await response.data.text();
      const parsed = JSON.parse(payloadText) as { message?: string };
      message = parsed.message || message;
    } catch {
      // 非 JSON 错误体时保留默认提示
    }
    throw new Error(message);
  }

  saveBlob(response.data, '派案记录.xls');
};
