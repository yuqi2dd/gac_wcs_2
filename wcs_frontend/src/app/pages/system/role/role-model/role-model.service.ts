import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';

import { BaseHttpService } from '@core/services/http/base-http.service';

export interface RoleAssignedModel {
  modelId: string;
  modelName?: string | null;
  modelNameEng?: string | null;
}

@Injectable({
  providedIn: 'root'
})
export class RoleModelService {
  private http = inject(BaseHttpService);

  getModels(roleId: string): Observable<RoleAssignedModel[]> {
    return this.http.get(`/role/${encodeURIComponent(roleId)}/models`);
  }

  updateModels(roleId: string, modelIds: string[]): Observable<void> {
    return this.http.put(`/role/${encodeURIComponent(roleId)}/models`, { modelIds }, { needSuccessInfo: true });
  }
}
