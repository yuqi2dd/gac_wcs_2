import { CommonModule } from '@angular/common';
import { Component, ChangeDetectionStrategy, computed, effect, inject, input, signal } from '@angular/core';
import { Router } from '@angular/router';
import { finalize } from 'rxjs/operators';

import { CardTableWrapComponent } from '@app/shared/components/card-table-wrap/card-table-wrap.component';

import { NzButtonModule } from 'ng-zorro-antd/button';
import { NzMessageService } from 'ng-zorro-antd/message';
import { NzPopconfirmModule } from 'ng-zorro-antd/popconfirm';
import { NzSpinModule } from 'ng-zorro-antd/spin';
import { NzTableModule } from 'ng-zorro-antd/table';

import { RuleImportFileService, RuleImportPreviewResult } from '../rule-import-file/rule-import-file.service';

@Component({
  selector: 'app-rule-import-file-result',
  standalone: true,
  templateUrl: './rule-import-file-result.component.html',
  styleUrls: ['./rule-import-file-result.component.less'],
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [CommonModule, NzButtonModule, NzPopconfirmModule, NzSpinModule, NzTableModule, CardTableWrapComponent]
})
export class RuleImportFileResultComponent {
  ruleType = input<string>('');
  tableName = input<string>('');
  fileName = input<string>('');
  ruleKey = input<string>('');

  checkFlag = signal(false);
  message = signal('');
  tableCheName = signal('');
  conditionNum = signal(0);
  result = signal<RuleImportPreviewResult | null>(null);
  isLoading = signal(false);
  importing = signal(false);

  headerRow = computed(() => this.result()?.titles?.row ?? []);
  dataRows = computed(() => this.result()?.rows ?? []);

  private service = inject(RuleImportFileService);
  private messageService = inject(NzMessageService);
  private router = inject(Router);

  constructor() {
    effect(() => {
      const fileName = this.fileName();
      const ruleType = this.ruleType();
      const tableName = this.tableName();
      if (fileName && ruleType && tableName) {
        this.loadPreview(fileName, ruleType, tableName);
      }
    });
  }

  isConditionColumn(colIndex: number): boolean {
    return colIndex < this.conditionNum();
  }

  doImport(): void {
    const fileName = this.fileName();
    const ruleType = this.ruleType();
    const tableName = this.tableName();

    if (!fileName || !ruleType || !tableName) {
      return;
    }

    this.importing.set(true);
    this.service
      .importFile(fileName, ruleType, tableName)
      .pipe(
        finalize(() => {
          this.importing.set(false);
        })
      )
      .subscribe({
        next: () => {
          this.messageService.success('导入成功');
          this.router.navigate(['/default/rule-manager/rule-edit-table'], {
            queryParams: {
              ruleType,
              tableName,
              ruleKey: tableName
            }
          });
        },
        error: () => {
          this.messageService.error('导入失败');
        }
      });
  }

  backToImportFile(): void {
    this.router.navigate(['/default/rule-manager/rule-import-file'], {
      queryParams: {
        ruleType: this.ruleType(),
        tableName: this.tableName(),
        ruleKey: this.ruleKey()
      }
    });
  }

  private loadPreview(fileName: string, ruleType: string, tableName: string): void {
    this.isLoading.set(true);

    this.service
      .preImport(fileName, ruleType, tableName)
      .pipe(
        finalize(() => {
          this.isLoading.set(false);
        })
      )
      .subscribe({
        next: data => {
          this.checkFlag.set(!!data.checkFlag);
          this.message.set(data.message || '');
          this.tableCheName.set(data.tableCheName || tableName);
          this.conditionNum.set(Number(data.conditionNum || 0));
          this.result.set(data.result || null);
        },
        error: err => {
          this.checkFlag.set(false);
          this.message.set(String(err?.message || '预校验失败'));
          this.result.set(null);
        }
      });
  }
}
