import { inject, Injectable } from '@angular/core';
import { Observable, map } from 'rxjs';

import { BaseHttpService } from '@app/core/services/http/base-http.service';

export interface CaseTagViewOption {
  label: string;
  value: string;
}

export interface CaseTagViewData {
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

export interface CaseTagViewOptions {
  addressOptions: CaseTagViewOption[];
  fraudOptions: CaseTagViewOption[];
  sensitiveOptions: CaseTagViewOption[];
  multiLoadOptions: CaseTagViewOption[];
  overdueOptions: CaseTagViewOption[];
  whiteListOptions: CaseTagViewOption[];
}

export interface CaseTagViewResult {
  formData: CaseTagViewData;
  options: CaseTagViewOptions;
}

interface CaseFlagRaw {
  homeAddr1FlagOn?: string | null;
  homeAddr1Flag?: string | null;
  workAddr1FlagOn?: string | null;
  workAddr1Flag?: string | null;
  permanent1FlagOn?: string | null;
  permanent1Flag?: string | null;
  liabilityFlagOn?: string | null;
  liabilityFlag?: string | null;
  overdueFlagOn?: string | null;
  overdueFlag?: string | null;
  whiteListOn?: string | null;
  whiteList?: string | null;
}

interface CaseTagCodeRaw {
  id?: string | null;
  value?: string | null;
}

interface CaseTagViewRawData {
  CaseFlag?: CaseFlagRaw;
  fraud_avl?: string | null;
  fraudCode?: string | null;
  sensitive_avl?: string | null;
  clientGroupCode?: string | null;
  addrConCode?: CaseTagCodeRaw[];
  fraudCodeList?: CaseTagCodeRaw[];
  clientCodeList?: CaseTagCodeRaw[];
  MultiHeadCode?: CaseTagCodeRaw[];
  OverduecauseCode?: CaseTagCodeRaw[];
  YesOrNo?: CaseTagCodeRaw[];
}

@Injectable({
  providedIn: 'root'
})
export class CaseTagViewService {
  private http = inject(BaseHttpService);

  /**
   * 获取案件标识数据
   */
  getCaseTagData(caseId: string, taskId: string): Observable<CaseTagViewResult> {
    return this.http.get<CaseTagViewRawData>(`/flag/viewFlag`, { caseId, taskId }).pipe(map(data => this.toViewResult(data)));
  }

  private toViewResult(data: CaseTagViewRawData): CaseTagViewResult {
    const caseFlag = data?.CaseFlag ?? {};

    return {
      formData: {
        homeAddressStatus: this.pickFlagValue(caseFlag.homeAddr1FlagOn, caseFlag.homeAddr1Flag),
        unitAddressStatus: this.pickFlagValue(caseFlag.workAddr1FlagOn, caseFlag.workAddr1Flag),
        permanentAddressStatus: this.pickFlagValue(caseFlag.permanent1FlagOn, caseFlag.permanent1Flag),
        fraudCodes: this.parseMultiValue(data?.fraud_avl, data?.fraudCode),
        sensitiveClient: this.pickFlagValue(data?.sensitive_avl, data?.clientGroupCode),
        multiLoadCodes: this.parseMultiValue(caseFlag.liabilityFlagOn, caseFlag.liabilityFlag),
        overdueReason: this.pickFlagValue(caseFlag.overdueFlagOn, caseFlag.overdueFlag),
        whiteList: this.pickFlagValue(caseFlag.whiteListOn, caseFlag.whiteList)
      },
      options: {
        addressOptions: this.mapOptions(data?.addrConCode),
        fraudOptions: this.mapOptions(data?.fraudCodeList),
        sensitiveOptions: this.mapOptions(data?.clientCodeList),
        multiLoadOptions: this.mapOptions(data?.MultiHeadCode),
        overdueOptions: this.mapOptions(data?.OverduecauseCode),
        whiteListOptions: this.mapOptions(data?.YesOrNo)
      }
    };
  }

  private pickFlagValue(flagOn?: string | null, value?: string | null): string {
    return flagOn === 'Y' && value ? value : '';
  }

  private parseMultiValue(flagOn?: string | null, value?: string | null): string[] {
    if (flagOn !== 'Y' || !value) {
      return [];
    }

    return value
      .split(',')
      .map(item => item.trim())
      .filter(Boolean);
  }

  private mapOptions(list?: CaseTagCodeRaw[]): CaseTagViewOption[] {
    if (!Array.isArray(list)) {
      return [];
    }

    return list
      .map(item => ({
        label: item?.value ?? '',
        value: item?.id ?? ''
      }))
      .filter(item => !!item.value);
  }
}
