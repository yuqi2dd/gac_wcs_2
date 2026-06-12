import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';

import { BaseHttpService } from '@core/services/http/base-http.service';
import { PageInfo, SearchCommonVO } from '@core/services/types';

export interface FileTemplateItem {
  templateCode: string;
  templateName: string;
  templateType: string;
  templateTypeName?: string | null;
  templateTypeNameI18N?: string | null;
  templatePath?: string | null;
  updateUserId?: string | null;
  updateDt?: string | null;
}

export interface FileTemplateQueryParams {
  templateCode?: string;
  templateName?: string;
  templateType?: string;
}

export interface FileTemplateOption {
  value: string;
  label: string;
}

export interface FileTemplateOptionsResponse {
  contentTypes: FileTemplateOption[];
}

export interface FileTemplateUploadRequest {
  templateCode: string;
  templateName: string;
  templateType: string;
  file: File;
}


@Injectable({
  providedIn: 'root'
})
export class FileTemplateService {
  private http = inject(BaseHttpService);

  query(params: SearchCommonVO<FileTemplateQueryParams>): Observable<PageInfo<FileTemplateItem>> {
    return this.http.post('/template-file/query', params);
  }

  options(): Observable<FileTemplateOptionsResponse> {
    return this.http.get('/template-file/options');
  }

  upload(req: FileTemplateUploadRequest): Observable<void> {
    const formData = new FormData();
    formData.append('templateCode', req.templateCode);
    formData.append('templateName', req.templateName);
    formData.append('templateType', req.templateType);
    formData.append('file', req.file, req.file.name);
    return this.http.post('/template-file/upload', formData, { needSuccessInfo: true });
  }

  reupload(templateCode: string, file: File): Observable<void> {
    const formData = new FormData();
    formData.append('file', file, file.name);
    return this.http.post(`/template-file/reupload/${encodeURIComponent(templateCode)}`, formData, { needSuccessInfo: true });
  }


  delete(templateCode: string): Observable<void> {
    return this.http.delete(`/template-file/delete/${encodeURIComponent(templateCode)}`, undefined, { needSuccessInfo: true });
  }
}
