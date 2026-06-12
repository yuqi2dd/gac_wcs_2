import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { BaseHttpService } from '@app/core/services/http/base-http.service';

export interface RelatedCustomersResponse {
  case_id: string;
  account_id: string;
  customer_name: string;
  customer_id: string;
  cust_id_nbr: string;
  cust_mobile_phone: string;
  reside_due_principal_amt: string;
  overdue_dd: string;
  address_detail: string;
  state_dsc: string;
  city_dsc: string;
  phone_relate: 'Y' | 'N';
  customer_id_nbr_relate: 'Y' | 'N';
  address_relate: 'Y' | 'N';
  relate_num: string;
}

export interface ApiResponse<T> {
  code: number;
  message: string;
  data: T;
}

@Injectable({
  providedIn: 'root'
})
export class RelatedCustomersService {
  http = inject(BaseHttpService);

  /**
   * 获取关联客户列表
   */
  getRelatedCustomersLList(caseId: string): Observable<RelatedCustomersResponse[]> {
    const params = {
      caseId
    };
    return this.http.get<RelatedCustomersResponse[]>(`/supplement/customer/relations`, params);
  }
}
