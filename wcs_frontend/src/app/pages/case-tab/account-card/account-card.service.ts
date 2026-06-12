import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { BaseHttpService } from '@services/base-http.service';

export interface AccountCardData {
  crdnbr: string;
  crdacct: string;
  crdcustnm: string;
  crdcust: string;
  crdbank: string;
  crdembl1: string;
  crdpinbase: string;
  crdnewnbr: string;
  crdfirstopendt: string;
  crdexpdte: string;
  crddtmemb: string;
  crdprvblk: string;
  crdprvbldt: string;
  crdprvbdte: string;
  crdfmtid: string;
  cardcpgcde: string;
  crdpdtnbr: string;
  cardsrccde: string;
  crdabuser: string;
  crdblkdte: string;
}

export interface AccountCardListItem {
  crdnbr: string;
  crdacct: string;
  crdcustnm: string;
  crdcust: string;
  crdbank: string;
  crdpdtnbr: string;
}

export interface AccountCardListResponse {
  caseId: string;
  outList: AccountCardListItem[];
}

export interface AccountCardResponse {
  allList: AccountCardData;
}

@Injectable({
  providedIn: 'root'
})
export class AccountCardService {
  http = inject(BaseHttpService);

  getAccountCardList(accountId: string, caseId: string): Observable<AccountCardListResponse> {
    return this.http.get<AccountCardListResponse>(`/contract/account/list`, { accountId, caseId });
  }

  getAccountCardDetail(accountId: string, caseId: string): Observable<AccountCardResponse> {
    return this.http.get<AccountCardResponse>(`/contract/account/detail`, { accountId, caseId });
  }
}
