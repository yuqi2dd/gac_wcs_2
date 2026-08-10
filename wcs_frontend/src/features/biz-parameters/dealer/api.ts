import { getApi, postApi } from '@/shared/http';
import type {
  DealerDto,
  DealerPreUpdateResponse,
  DealerQueryResponse,
  DealerSaveRequest,
} from './types';

/**
 * 分页查询经销商，支持按名称模糊筛选。
 */
export const queryDealers = (payload: {
  page: number;
  size: number;
  dealerName?: string;
}) =>
  getApi<DealerQueryResponse>('/dealer/query', {
    params: {
      page: payload.page,
      size: payload.size,
      dealerName: payload.dealerName,
    },
  });

/** 按主键查询详情 */
export const getDealerDetail = (id: string) =>
  getApi<DealerDto>('/dealer/detail', { params: { id } });

/** 编辑前装载记录与枚举选项 */
export const getDealerPreUpdate = (id: string) =>
  getApi<DealerPreUpdateResponse>('/dealer/preupdate', { params: { id } });

/** 保存经销商编辑 */
export const updateDealer = (payload: DealerSaveRequest) =>
  postApi<void>('/dealer/update', payload);
