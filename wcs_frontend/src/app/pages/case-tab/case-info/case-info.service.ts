import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { BaseHttpService } from '@services/base-http.service';

import { NzSafeAny } from 'ng-zorro-antd/core/types';

export interface CustomerCaseInfoViewData {
  accountId: string;
  taskId: string;
  caseId: string;
  phoneList: Array<{
    phoneSeq: string;
    phoneType: string;
    phoneTypeCde: string;
    bpRole: string;
    bpName: string;
    phoneNo: string;
    msgSource: string;
    validateInfo: string;
  }>;
  addressList: Array<{
    addressSeq: string;
    addressType: string;
    addressTypeCde: string;
    bpRole: string;
    bpName: string;
    addressDetail: string;
    msgSource: string;
    validateInfo: string;
  }>;
  wcsEmailList: Array<{
    id: string;
    emailTypeCde: string;
    status: string;
    bpRole: string;
    bpName: string;
    emailDetail: string;
    msgSource: string;
    validateInfo: string;
  }>;
  defaultSMS?: {
    bpRole: string;
    bpName: string;
    defaultPhoneNo: string;
  };
  defaultMailingAddress?: {
    bpRole: string;
    bpName: string;
    defaultAddressDetail: string;
  };
}

export interface CmsPhoneItem {
  customer_id: string;
  cust_id_nbr: string;
  cust_mobile_phone: string;
  phone_type_code: string | null;
  phone_type_dsc: string | null;
  relativeship: string | null;
  relativeship_dsc: string | null;
  create_date: string | null;
}

export interface WcsPhoneItem {
  account_id: string;
  business_partner_role_cde: string;
  phone_type_code: string | null;
  PHONE_NBR: string;
}

export interface SmsDefaultSetQueryData {
  borName: string;
  mobileList: CmsPhoneItem[];
  mobileWcs: WcsPhoneItem[];
  accountId: string;
  caseId?: string;
  taskId?: string;
}

export interface SmsDefaultSetSaveParams {
  caseId: string;
  accountId: string;
  taskId?: string;
  phoneNo: string;
  smsdefault: string;
}

export interface CmsAddressItem {
  customer_id: string;
  cust_id_nbr: string;
  address_detail: string;
  address_type_code: string | null;
  address_type_dsc: string | null;
  state_code: string | null;
  state_dsc: string | null;
  city_code: string | null;
  city_dsc: string | null;
  create_date: string | null;
}

export interface WcsAddressItem {
  account_id: string;
  business_partner_role_cde: string;
  address_type_code: string | null;
  address_type_dsc: string | null;
  address_detail: string;
  state_code: string | null;
  state_dsc: string | null;
  city_code: string | null;
  city_dsc: string | null;
  create_date: string | null;
}

export interface MailingDefaultSetQueryData {
  borName: string;
  accountId: string;
  addressList: CmsAddressItem[];
  addressWcs: WcsAddressItem[];
  caseId?: string;
  taskId?: string;
}

export interface MailingDefaultSetSaveParams {
  caseId: string;
  accountId: string;
  taskId?: string;
  addressdefault: string;
}

export interface WcsAddressEditQuery {
  accountId: string;
  taskId: string;
  caseId: string;
  id: string;
}

export interface CustomerCaseInfoPhoneEditQuery {
  accountId: string;
  taskId: string;
  caseId: string;
  id: string;
}

export interface CustomerCaseInfoEmailEditQuery {
  accountId: string;
  taskId: string;
  caseId: string;
  id: string;
}

export interface CustomerCaseInfoPhoneDeleteRequest {
  accountId: string;
  taskId: string;
  caseId: string;
  id: string;
  phoneTypeCde: string;
}

export interface CustomerCaseInfoEmailDeleteRequest {
  accountId: string;
  taskId: string;
  caseId: string;
  id: string;
  emailTypeCde: string;
}

export interface CustomerCaseInfoAddressDeleteRequest {
  accountId: string;
  taskId: string;
  caseId: string;
  id: string;
  addressTypeCde: string;
}

export interface CustomerCaseInfoAddressSaveRequest {
  accountId: string;
  taskId: string;
  caseId: string;
  id?: string;
  role?: string;
  bpRoleCde?: string;
  name?: string;
  addressDetail?: string;
  addressType?: string;
  addressTypeCde?: string;
  stateName?: string;
  cityName?: string;
  cityCde?: string;
  stateCde?: string;
  postCode?: string;
  isValid?: string;
  roleDsc?: string;
  addressTypeDsc?: string;
  bpId?: string;
}

@Injectable({
  providedIn: 'root'
})
export class CaseInfoService {
  http = inject(BaseHttpService);

  getCustomerCaseInfoView(taskId: string, caseId: string): Observable<CustomerCaseInfoViewData> {
    return this.http.get<CustomerCaseInfoViewData>('/wcs/customerCaseInfo/customerCaseInfo/view', { taskId, caseId });
  }

  getSmsDefaultSet(accountId: string, caseId: string, taskId: string): Observable<SmsDefaultSetQueryData> {
    return this.http.get<SmsDefaultSetQueryData>('/wcs/customerCaseInfo/customerCaseInfo/sms-default-set', { accountId, caseId, taskId });
  }

  saveSmsDefaultSet(params: SmsDefaultSetSaveParams): Observable<unknown> {
    return this.http.post<unknown>('/wcs/customerCaseInfo/customerCaseInfo/sms-default-set-save', params);
  }

  getMailingDefaultSet(accountId: string, caseId: string, taskId: string): Observable<MailingDefaultSetQueryData> {
    return this.http.get<MailingDefaultSetQueryData>('/wcs/customerCaseInfo/customerCaseInfo/addr-default-set', { accountId, caseId, taskId });
  }

  saveMailingDefaultSet(params: MailingDefaultSetSaveParams): Observable<unknown> {
    return this.http.post<unknown>('/wcs/customerCaseInfo/customerCaseInfo/mailing-default-set-save', params);
  }

  getWcsAddressEdit(params: WcsAddressEditQuery): Observable<Record<string, NzSafeAny>> {
    return this.http.get<Record<string, NzSafeAny>>('/wcs/customerCaseInfo/customerCaseInfo/wcs-address-edit', params);
  }

  getWcsAddressAdd(params: { accountId: string; taskId: string; caseId: string }): Observable<Record<string, NzSafeAny>> {
    return this.http.get<Record<string, NzSafeAny>>('/wcs/customerCaseInfo/customerCaseInfo/address-add', params);
  }

  getWcsPhoneEdit(params: CustomerCaseInfoPhoneEditQuery): Observable<Record<string, NzSafeAny>> {
    return this.http.get<Record<string, NzSafeAny>>('/wcs/customerCaseInfo/customerCaseInfo/wcs-phone-edit', params);
  }

  getWcsEmailEdit(params: CustomerCaseInfoEmailEditQuery): Observable<Record<string, NzSafeAny>> {
    return this.http.get<Record<string, NzSafeAny>>('/wcs/customerCaseInfo/customerCaseInfo/wcs-email-edit', params);
  }

  getWcsPhoneAdd(params: { accountId: string; taskId: string; caseId: string }): Observable<Record<string, NzSafeAny>> {
    return this.http.get<Record<string, NzSafeAny>>('/wcs/customerCaseInfo/customerCaseInfo/add', params);
  }

  getWcsEmailAdd(params: { accountId: string; taskId: string; caseId: string }): Observable<Record<string, NzSafeAny>> {
    return this.http.get<Record<string, NzSafeAny>>('/wcs/customerCaseInfo/customerCaseInfo/email-add', params);
  }

  deleteWcsAddress(req: CustomerCaseInfoAddressDeleteRequest): Observable<Record<string, NzSafeAny>> {
    return this.http.post<Record<string, NzSafeAny>>('/wcs/customerCaseInfo/customerCaseInfo/address-del', req);
  }

  saveWcsAddressAdd(req: CustomerCaseInfoAddressSaveRequest): Observable<Record<string, NzSafeAny>> {
    return this.http.post<Record<string, NzSafeAny>>('/wcs/customerCaseInfo/customerCaseInfo/address-add-save', req);
  }

  saveWcsAddressEdit(req: WcsAddressEditQuery): Observable<Record<string, NzSafeAny>> {
    return this.http.get<Record<string, NzSafeAny>>('/wcs/customerCaseInfo/customerCaseInfo/wcs-address-edit', req);
  }

  saveWcsPhoneAdd(req: Record<string, NzSafeAny>): Observable<Record<string, NzSafeAny>> {
    return this.http.post<Record<string, NzSafeAny>>('/wcs/customerCaseInfo/customerCaseInfo/add-save', req);
  }

  saveWcsPhoneEdit(req: Record<string, NzSafeAny>): Observable<Record<string, NzSafeAny>> {
    return this.http.post<Record<string, NzSafeAny>>('/wcs/customerCaseInfo/customerCaseInfo/add-save', req);
  }

  deleteWcsPhone(req: CustomerCaseInfoPhoneDeleteRequest): Observable<Record<string, NzSafeAny>> {
    return this.http.post<Record<string, NzSafeAny>>('/wcs/customerCaseInfo/customerCaseInfo/phone-del', req);
  }

  saveWcsEmailAdd(req: Record<string, NzSafeAny>): Observable<Record<string, NzSafeAny>> {
    return this.http.post<Record<string, NzSafeAny>>('/wcs/customerCaseInfo/customerCaseInfo/email-add-save', req);
  }

  saveWcsEmailEdit(req: Record<string, NzSafeAny>): Observable<Record<string, NzSafeAny>> {
    return this.http.post<Record<string, NzSafeAny>>('/wcs/customerCaseInfo/customerCaseInfo/email-add-save', req);
  }

  deleteWcsEmail(req: CustomerCaseInfoEmailDeleteRequest): Observable<Record<string, NzSafeAny>> {
    return this.http.post<Record<string, NzSafeAny>>('/wcs/customerCaseInfo/customerCaseInfo/email-del', req);
  }
}
