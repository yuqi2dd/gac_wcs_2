import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';

import { BaseHttpService } from '@core/services/http/base-http.service';

/**
 * 客户信息预览数据
 */
export interface CustomerInfoPreviewData {
  emailList: string;
  wcsEmailList: Array<{
    bpRole: string;
    bpName: string;
    emailDetail: string;
    msgSource: string;
    validateInfo: string;
  }>;
  phoneList: Array<{
    contractId: string;
    bpId: string;
    bpName: string;
    bpRole: string;
    bpRoleCde: string;
    phoneType: string;
    phoneTypeCde: string;
    phoneNo: string;
    countryCode: string | null;
    areaCode: string | null;
    phoneSeq: string;
    msgSource: string;
    validateInfo: string;
  }>;
  defaultSMS: {
    contractId: string;
    bpName: string;
    bpRole: string;
    bpRoleCde: string;
    isDefault: string;
    defaultPhoneNo: string;
    defaultTypeCde: string;
    msgSource: string | null;
  };
  wcsAddressList: any[];
  defaultMailingAddress: {
    contractId: string;
    bpName: string;
    bpRole: string;
    bpRoleCde: string;
    isMailingDefault: string;
    defaultAddressDetail: string;
    defaultTypeCde: string;
    msgSource: string | null;
  };
  addressList: Array<{
    contractId: string;
    bpId: string;
    bpName: string;
    bpRole: string;
    bpRoleCde: string;
    addressType: string;
    addressTypeCde: string;
    addressSeq: string;
    stateCde: string | null;
    stateDsc: string | null;
    cityCde: string | null;
    cityDsc: string | null;
    addressDetail: string;
    msgSource: string;
    postCode: string | null;
    validateInfo: string;
  }>;
  wcsPhoneList: any[];
  caseId: string;
  taskAssignee: string;
  taskId: string;
  type: string;
  accountId: string;
  caseType: {
    caseTypeId: string;
    caseTypeNameCn: string;
    caseTypeNameEn: string;
  };
  taskCategory: {
    taskCategoryId: string;
    caseTypeId: string;
    taskCategoryNameCn: string;
    taskCategoryNameEn: string;
    hangupFlag: string;
    assignMethod: string;
    assignStrategy: string;
    hand: string;
    isSysCategory: string;
    assignUrl: string | null;
    contentTemplates: any[];
    caseDeadEndDate: string | null;
  };
  userList: Array<{
    userId: string;
    userNameCn: string;
    userNameEn: string;
    employeeNum: string;
    phoneNum: string;
  }>;
}

@Injectable({
  providedIn: 'root'
})
export class CustomerInfoApiService extends BaseHttpService {
  /**
   * 获取客户信息预览数据
   */
  getCustomerInfoView(taskId: string, caseId: string): Observable<CustomerInfoPreviewData> {
    return this.get<CustomerInfoPreviewData>('/customer-info/view', { taskId, caseId });
  }
}
