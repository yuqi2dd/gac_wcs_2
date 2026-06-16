import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';

import { BaseHttpService } from '@services/base-http.service';

/**
 * 预减免响应接口
 */
export interface AttachmentResponse {
  atmtType: string;
  annexRemarks: string;
  uploadUserId: string;
  uploadingUserGroup: string;
  uploadTime: string;
  fileName: string;
}

export interface AttachmentQueryParams {
  caseId?: string;
  taskId?: string;
  accountId?: string;
  fileId?: string;
  waiveOff?: 'Y' | 'N';
  page?: number;
  size?: number;
}

export interface AttachmentDownloadParams {
  caseId?: string;
  taskId?: string;
  accountId?: string;
  fileId?: string;
  waiveOff?: 'Y' | 'N';
}

interface AttachmentPager<T> {
  items: T[];
  total: number;
  page: number;
  size: number;
}

interface AttachmentListRawResponse {
  pager?: AttachmentPager<AttachmentResponse>;
  isDownload?: string;
  caseId?: string;
  taskId?: string;
  accountId?: string;
  waiveOff?: string;
}

export interface AttachmentListResult {
  attachments: AttachmentResponse[];
  total: number;
  pageIndex: number;
  pageSize: number;
  isDownload?: string;
  caseId?: string;
  taskId?: string;
  accountId?: string;
  waiveOff?: string;
}

/**
 * 减免申请服务
 */
@Injectable({
  providedIn: 'root'
})
export class WaiveOffAttachmentService {
  private http = inject(BaseHttpService);

  /**
   * 获取附件列表（分页）
   */
  getAttachment(query: AttachmentQueryParams): Observable<AttachmentListResult> {
    const params = {
      caseId: query.caseId,
      taskId: query.taskId,
      accountId: query.accountId,
      fileId: query.fileId,
      waiveOff: query.waiveOff,
      page: query.page ?? 1,
      size: query.size ?? 20
    };

    return this.http.get<AttachmentListRawResponse>('/css/attachment/list', { params }).pipe(
      map(data => {
        const pager = data?.pager;
        return {
          attachments: pager?.items ?? [],
          total: pager?.total ?? 0,
          pageIndex: pager?.page ?? params.page,
          pageSize: pager?.size ?? params.size,
          isDownload: data?.isDownload,
          caseId: data?.caseId,
          taskId: data?.taskId,
          accountId: data?.accountId,
          waiveOff: data?.waiveOff
        };
      })
    );
  }

  /** @deprecated 请使用 getAttachment */
  getAttachement(caseId: string, fileId: string, waiveOff: 'Y'): Observable<AttachmentListResult> {
    return this.getAttachment({ caseId, fileId, waiveOff, page: 1, size: 20 });
  }

  downloadAttachment(params: AttachmentDownloadParams): Observable<Blob> {
    return this.http.downLoadWithBlob('/css/attachment/download', params, {
      needSuccessInfo: false
    });
  }
}
