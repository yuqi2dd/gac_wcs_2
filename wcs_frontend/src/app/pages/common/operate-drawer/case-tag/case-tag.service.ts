import { Injectable, inject } from '@angular/core';
import { Observable, map } from 'rxjs';

import { FormModalService } from '@shared/components/form-modal/form-modal.service';

import { getCaseTagFormConfig } from './case-tag-form.config';

export interface CaseTagData {
  caseId: string;
  taskId: string;
  seqId?: string;
  // 地址类标识
  homeAddressStatus?: string;
  unitAddressStatus?: string;
  permanentAddressStatus?: string;
  // 欺诈标识
  fraudCodes?: string[];
  // 敏感客户群标识
  sensitiveClient?: string;
  // 多头负载标识
  multiLoadCodes?: string[];
  // 逾期原因标识
  overdueReason?: string;
  // 是否白名单
  whiteList?: string;
}

@Injectable({
  providedIn: 'root'
})
export class CaseTagService {
  private formModalService = inject(FormModalService);

  /**
   * 打开案件标识维护模态框
   */
  open(data: CaseTagData, title: string = '案件标识更新'): Observable<any> {
    // 获取表单配置
    const config = getCaseTagFormConfig();

    const initialData = {
      homeAddressStatus: data?.homeAddressStatus || '',
      unitAddressStatus: data?.unitAddressStatus || '',
      permanentAddressStatus: data?.permanentAddressStatus || '',
      fraudCodes: data?.fraudCodes || [],
      sensitiveClient: data?.sensitiveClient || '',
      multiLoadCodes: data?.multiLoadCodes || [],
      overdueReason: data?.overdueReason || '',
      whiteList: data?.whiteList || ''
    };

    // 打开表单模态框
    return this.formModalService.open(config, initialData).pipe(
      map(result => {
        if (result) {
          // 添加额外的业务数据
          return {
            ...result,
            caseId: data?.caseId,
            taskId: data?.taskId,
            seqId: data?.seqId
          };
        }
        return null;
      })
    );
  }
}
