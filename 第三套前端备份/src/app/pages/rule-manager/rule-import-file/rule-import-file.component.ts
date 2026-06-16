import { CommonModule } from '@angular/common';
import { Component, ChangeDetectionStrategy, computed, effect, inject, input, signal } from '@angular/core';
import { Router } from '@angular/router';
import { finalize } from 'rxjs/operators';

import { CardTableWrapComponent } from '@app/shared/components/card-table-wrap/card-table-wrap.component';
import { I18nService } from '@core/services/common/i18n.service';
import { TranslatePipe } from '@shared/pipes/translate.pipe';

import { NzButtonModule } from 'ng-zorro-antd/button';
import { NzIconModule } from 'ng-zorro-antd/icon';
import { NzMessageService } from 'ng-zorro-antd/message';
import { NzPopconfirmModule } from 'ng-zorro-antd/popconfirm';
import { NzSpinModule } from 'ng-zorro-antd/spin';
import { NzTableModule } from 'ng-zorro-antd/table';
import { NzUploadFile, NzUploadModule } from 'ng-zorro-antd/upload';

import { RuleImportFileItem, RuleImportFileService } from './rule-import-file.service';

@Component({
  selector: 'app-rule-import-file',
  standalone: true,
  templateUrl: './rule-import-file.component.html',
  styleUrls: ['./rule-import-file.component.less'],
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [CommonModule, NzButtonModule, NzIconModule, NzPopconfirmModule, NzSpinModule, NzTableModule, NzUploadModule, CardTableWrapComponent, TranslatePipe]
})
export class RuleImportFileComponent {
  ruleType = input<string>('');
  tableName = input<string>('');
  ruleKey = input<string>('');

  fileList = signal<RuleImportFileItem[]>([]);
  error = signal<string | null>(null);
  isLoading = signal(false);
  uploading = signal(false);
  selectedUploadFile = signal<NzUploadFile | null>(null);
  previewLoadingMap = signal<Record<string, boolean>>({});

  uploadFileList = computed(() => (this.selectedUploadFile() ? [this.selectedUploadFile()!] : []));

  private service = inject(RuleImportFileService);
  private message = inject(NzMessageService);
  private router = inject(Router);
  private i18n = inject(I18nService);

  constructor() {
    effect(() => {
      const ruleType = this.ruleType();
      const tableName = this.tableName();
      if (ruleType && tableName) {
        this.loadFileList(ruleType, tableName);
      }
    });
  }

  beforeUpload = (file: NzUploadFile): boolean => {
    const fileName = file.name || '';
    if (!fileName.toLowerCase().endsWith('.csv')) {
      this.message.error(this.i18n.translate('仅支持CSV文件'));
      return false;
    }

    this.selectedUploadFile.set(file);
    return false;
  };

  clearSelectedFile(): void {
    this.selectedUploadFile.set(null);
  }

  uploadSelectedFile(): void {
    const selected = this.selectedUploadFile();
    const ruleType = this.ruleType();
    const tableName = this.tableName();
    const file = selected?.originFileObj as File | undefined;

    if (!file || !ruleType || !tableName) {
      this.message.error(this.i18n.translate('请先选择CSV文件'));
      return;
    }

    this.uploading.set(true);
    this.service
      .uploadFile(file, ruleType, tableName)
      .pipe(
        finalize(() => {
          this.uploading.set(false);
        })
      )
      .subscribe({
        next: () => {
          this.message.success(this.i18n.translate('上传成功'));
          this.selectedUploadFile.set(null);
          this.loadFileList(ruleType, tableName);
        },
        error: err => {
          const msg = String(err?.message || this.i18n.translate('上传失败'));
          if (msg.includes('duplicate') || msg.includes('重名') || msg.includes('已存在')) {
            this.message.error(this.i18n.translate('文件重名，请重新命名后上传'));
            return;
          }
          this.message.error(msg);
        }
      });
  }

  viewFile(row: RuleImportFileItem): void {
    const fileName = row.fileName;
    const ruleType = this.ruleType();
    const tableName = this.tableName();
    const ruleKey = this.ruleKey();
    if (!fileName || !ruleType || !tableName) {
      return;
    }

    this.setPreviewLoading(fileName, true);
    this.service
      .preImport(fileName, ruleType, tableName)
      .pipe(finalize(() => this.setPreviewLoading(fileName, false)))
      .subscribe({
        next: () => {
          this.router.navigate(['/default/rule-manager/rule-import-file-result'], {
            queryParams: {
              fileName,
              ruleType,
              tableName,
              ruleKey
            }
          });
        },
        error: () => {
          this.message.error(this.i18n.translate('预览失败'));
        }
      });
  }

  deleteFile(row: RuleImportFileItem): void {
    const ruleType = this.ruleType();
    const tableName = this.tableName();
    if (!ruleType || !tableName) {
      return;
    }

    this.service.deleteFile(row.fileName, ruleType, tableName).subscribe({
      next: () => {
        this.message.success(this.i18n.translate('删除成功'));
        this.loadFileList(ruleType, tableName);
      },
      error: () => {
        this.message.error(this.i18n.translate('删除失败'));
      }
    });
  }

  goBack(): void {
    const ruleType = this.ruleType();
    const ruleKey = this.ruleKey();

    if (ruleType && ruleKey) {
      this.router.navigate(['/default/rule-manager/rule-edit-detail'], {
        queryParams: { ruleType, ruleKey }
      });
      return;
    }

    this.router.navigate(['/default/rule-manager/rule-edit']);
  }

  private loadFileList(ruleType: string, tableName: string): void {
    this.isLoading.set(true);
    this.error.set(null);

    this.service
      .getImportFiles(ruleType, tableName)
      .pipe(
        finalize(() => {
          this.isLoading.set(false);
        })
      )
      .subscribe({
        next: response => {
          this.fileList.set(response.fileList || []);
          this.error.set(response.error || null);
        },
        error: err => {
          this.fileList.set([]);
          this.error.set(String(err?.message || this.i18n.translate('加载文件列表失败')));
        }
      });
  }

  private setPreviewLoading(fileName: string, loading: boolean): void {
    this.previewLoadingMap.update(map => ({
      ...map,
      [fileName]: loading
    }));
  }
}
