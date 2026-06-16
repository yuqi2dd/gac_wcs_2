import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { BaseHttpService } from '@services/base-http.service';

// --- F1 客户基本信息 ---
export interface CustomerBasicInfo {
  // 既有 15 列
  customerId: string;
  idNumber: string;
  customerNameCn: string;
  customerNameEn: string;
  dateOfBirth: string;
  gender: string;
  idType: string;
  email: string;
  companyName: string;
  professionalIdentification: string;
  annualIncome: number | null;
  roleCode: string;
  roleDescription: string;
  accountCount: number | null;
  overdueDate: string;
  // V2 新增 19 列
  nationality: string;
  customerStatus: string;
  maritalStatus: string;
  residencyStatus: string;
  memberSince: string;
  billingCycle: number | null;
  blockCode: string;
  cifNumber: string;
  sourceChannel: string;
  riskScore: string;
  tuRiskRating: string;
  behaviouralScore: number | null;
  lastMaintenanceDate: string;
  creditLimit: number | null;
  creditLimitSign: string;
  companyPhoneNumber: string;
  companyTelPhone: string;
  companyCellPhone: string;
  companyEmail: string;
}

// --- F1 电话列表项 ---
export interface PhoneItem {
  customerId: string;
  idNumber: string;
  phoneNumber: string;
  phoneTypeCode: string;
  phoneTypeDescription: string;
  relationshipCode: string;
  relationshipDescription: string;
  createDate: string;
}

// --- F1 地址列表项 ---
export interface AddressItem {
  customerId: string;
  idNumber: string;
  addressDetail: string;
  addressTypeCode: string;
  addressTypeDescription: string;
  stateCode: string;
  stateDescription: string;
  cityCode: string;
  cityDescription: string;
  createDate: string;
  // V2 新增 5 列
  zipCode: string;
  addressLine1: string;
  addressLine2: string;
  addressLine3: string;
  addressLine4: string;
}

// --- F1 整体响应 ---
export interface CustomerInfoResponse {
  caseId: string;
  customerId: string;
  basicInfo: CustomerBasicInfo;
  phoneList: PhoneItem[];
  addressList: AddressItem[];
}

@Injectable({
  providedIn: 'root'
})
export class CustomerInfoService {
  http = inject(BaseHttpService);

  getCustomerInfo(caseId: string): Observable<CustomerInfoResponse> {
    return this.http.get<CustomerInfoResponse>(`/api/task-detail/customer-info/${caseId}`);
  }
}
