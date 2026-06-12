import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { BaseHttpService } from '@app/core/services/http/base-http.service';

export interface RuleImportFileItem {
  fileName: string;
  createTime: string;
  size: string;
}

export interface RuleImportFileListResponse {
  fileList: RuleImportFileItem[];
  error?: string | null;
}

export interface RuleImportPreviewRow {
  row: string[];
  success: boolean;
  totalMessage: string;
}

export interface RuleImportPreviewResult {
  titles: {
    row: string[];
    totalMessage?: string;
  };
  rows: RuleImportPreviewRow[];
  successNum: number;
  faildNum: number;
  flag: boolean;
}

export interface RuleImportPreCheckResponse {
  checkFlag: boolean;
  message: string;
  tableCheName: string;
  conditionNum: number;
  result: RuleImportPreviewResult | null;
}

@Injectable({
  providedIn: 'root'
})
export class RuleImportFileService {
  private http = inject(BaseHttpService);

  getImportFiles(ruleType: string, tableName: string): Observable<RuleImportFileListResponse> {
    return this.http.get<RuleImportFileListResponse>('/api/ruleSetImport/getImportFiles', { ruleType, tableName });
  }

  uploadFile(file: File, ruleType: string, tableName: string): Observable<void> {
    const formData = new FormData();
    formData.append('file', file);
    formData.append('ruleType', ruleType);
    formData.append('tableName', tableName);
    return this.http.post<void>('/api/ruleSetImport/uploadFile', formData);
  }

  preImport(fileName: string, ruleType: string, tableName: string): Observable<RuleImportPreCheckResponse> {
    return this.http.post<RuleImportPreCheckResponse>('/api/ruleSetImport/preImport', {
      fileName,
      ruleType,
      tableName
    });
  }

  deleteFile(fileName: string, ruleType: string, tableName: string): Observable<void> {
    return this.http.post<void>('/api/ruleSetImport/deleteFile', {
      fileName,
      ruleType,
      tableName
    });
  }

  importFile(fileName: string, ruleType: string, tableName: string): Observable<{ success: boolean }> {
    return this.http.post<{ success: boolean }>('/api/ruleSetImport/import', {
      fileName,
      ruleType,
      tableName
    });
  }
}
