import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { BaseHttpService } from '@core/services/http/base-http.service';

export interface CollectionHistoryData {
  smsList: any[];
  outboundList: any[];
  collList: any[];
  linkManMap: any;
  caseTrackList: {
    items: any[];
    total: number;
    page: number;
    size: number;
    pages: number;
    first: boolean;
    last: boolean;
  };
  caseId: string;
  taskList: any[];
  taskId: string | null;
}

@Injectable({
  providedIn: 'root'
})
export class CollectionHistoryService {
  private http = inject(BaseHttpService);

  getCollectionHistory(caseId: string, pageNo: number = 1, pageSize: number = 10): Observable<CollectionHistoryData> {
    return this.http.get<CollectionHistoryData>(`/case/query/collection/hs/${caseId}`, { pageNo, pageSize });
  }
}
