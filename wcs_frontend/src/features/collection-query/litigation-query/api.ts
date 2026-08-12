import { getApi, postApi } from '@/shared/http';
import { downloadBlob } from '@/utils/file';
import type {
  LitigationQueryOptionsResponse,
  LitigationQueryRequest,
  LitigationQueryResponse,
} from './types';

/** 查询诉讼案件列表，返回后端统一分页结构。 */
export const queryLitigationCases = (payload: LitigationQueryRequest) =>
  postApi<LitigationQueryResponse>(
    '/collection-query/litigation-cases/query',
    payload,
  );

/** 查询诉讼案件查询页下拉选项。 */
export const getLitigationQueryOptions = () =>
  getApi<LitigationQueryOptionsResponse>(
    '/collection-query/litigation-cases/options',
  );

/** 导出当前筛选条件命中的诉讼案件列表。 */
export const exportLitigationCases = (payload: LitigationQueryRequest) =>
  downloadBlob('/collection-query/litigation-cases/export', {
    method: 'POST',
    data: payload,
    fileName: 'litigation-query.csv',
  });
