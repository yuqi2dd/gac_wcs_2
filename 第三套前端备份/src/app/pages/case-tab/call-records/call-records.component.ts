import { Component, input, signal, effect, inject, ChangeDetectionStrategy, TemplateRef, viewChild, ChangeDetectorRef } from '@angular/core';

import { DataListComponent } from '@shared/components/data-list/data-list.component';
import { TranslatePipe } from '@shared/pipes/translate.pipe';

import { NzButtonModule } from 'ng-zorro-antd/button';

import { callRecordsTableConfig } from './call-records-table.config';
import { CallRecordsService, CallRecordRsp } from './call-records.service';

@Component({
  selector: 'app-call-records',
  templateUrl: './call-records.component.html',
  styleUrls: ['./call-records.component.less'],
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [DataListComponent, TranslatePipe, NzButtonModule]
})
export class CallRecordsComponent {
  private callRecordsService = inject(CallRecordsService);
  private cdr = inject(ChangeDetectorRef);

  // 表格配置（克隆一份以免共享引用）
  readonly tableConfig = { ...callRecordsTableConfig };

  caseId = input<string>('');

  // 自定义模板引用
  recordingUrlTpl = viewChild<TemplateRef<any>>('recordingUrlTpl');

  // 通话记录数据
  recordList = signal<CallRecordRsp[]>([]);

  // 加载状态
  loading = signal<boolean>(false);

  constructor() {
    // 使用 effect 监听输入参数变化，自动加载数据
    effect(() => {
      const caseId = this.caseId();
      if (caseId) {
        this.loadRecords(caseId);
      }
    });
  }

  // 加载通话记录
  private loadRecords(caseId: string): void {
    this.loading.set(true);
    this.tableConfig.loading = true;
    this.callRecordsService.getRecords(caseId).subscribe({
      next: data => {
        this.recordList.set(data || []);
        this.tableConfig.total = (data || []).length;
        this.tableConfig.loading = false;
        this.loading.set(false);
        this.cdr.detectChanges();
      },
      error: err => {
        console.error('加载通话记录失败:', err);
        this.tableConfig.loading = false;
        this.loading.set(false);
        this.cdr.detectChanges();
      }
    });
  }
}
