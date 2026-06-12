import { Component, input, signal, effect, inject, ChangeDetectionStrategy, TemplateRef, viewChild, ChangeDetectorRef } from '@angular/core';

import { DataListComponent } from '@shared/components/data-list/data-list.component';
import { TranslatePipe } from '@shared/pipes/translate.pipe';

import { NzCardModule } from 'ng-zorro-antd/card';
import { NzTableModule } from 'ng-zorro-antd/table';
import { NzToolTipModule } from 'ng-zorro-antd/tooltip';

import { collectionLogTableConfig, fieldVisitLogTableConfig, caseTrackTableConfig, smsRecordTableConfig, callRecordTableConfig } from './collection-history-table.config';
import { CollectionHistoryService } from './collection-history.service';
import { CallRecordsService, CallRecordRsp } from '../call-records/call-records.service';

@Component({
  selector: 'app-collection-history',
  templateUrl: './collection-history.component.html',
  styleUrls: ['./collection-history.component.less'],
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [NzCardModule, NzTableModule, NzToolTipModule, TranslatePipe, DataListComponent]
})
export class CollectionHistoryComponent {
  private collectionHistoryService = inject(CollectionHistoryService);
  private callRecordsService = inject(CallRecordsService);
  private cdr = inject(ChangeDetectorRef);
  // 表格配置
  readonly collectionLogConfig = collectionLogTableConfig;
  readonly fieldVisitLogConfig = fieldVisitLogTableConfig;
  readonly caseTrackTableConfig = caseTrackTableConfig;
  readonly smsRecordTableConfig = smsRecordTableConfig;
  readonly callRecordTableConfig = { ...callRecordTableConfig };

  caseId = input<string>('');

  // 自定义模板引用
  contactTypeTpl = viewChild<TemplateRef<any>>('contactTypeTpl');
  reminderContentTpl = viewChild<TemplateRef<any>>('reminderContentTpl');
  smsContentTpl = viewChild<TemplateRef<any>>('smsContentTpl');
  operationContentTpl = viewChild<TemplateRef<any>>('operationContentTpl');
  recordingUrlTpl = viewChild<TemplateRef<any>>('recordingUrlTpl');

  // 催收日志数据
  collectionList = signal<any[]>([]);

  // 短信记录数据
  smsList = signal<any[]>([]);

  // 电话记录数据
  callRecordList = signal<CallRecordRsp[]>([]);

  // 外访日志数据
  fieldVisitList = signal<any[]>([]);

  // 案件追踪数据
  caseTrackList = signal<any[]>([]);
  caseTrackTotal = signal<number>(0);
  caseTrackPageIndex = signal<number>(1);
  caseTrackPageSize = signal<number>(10);

  // 联系人映射
  linkManMap = signal<any>({});

  // 加载状态
  loading = signal<boolean>(false);

  constructor() {
    // 使用 effect 监听输入参数变化，自动加载数据
    effect(() => {
      const caseId = this.caseId();

      if (caseId) {
        this.loadCollectionHistory(caseId);
        this.loadCallRecords(caseId);
      }
    });
  }

  // 加载催收历史数据
  private loadCollectionHistory(caseId: string): void {
    this.loading.set(true);
    this.collectionHistoryService.getCollectionHistory(caseId, this.caseTrackPageIndex(), this.caseTrackPageSize()).subscribe({
      next: data => {
        if (data) {
          this.collectionList.set(data.collList || []);
          this.smsList.set(data.smsList || []);
          this.fieldVisitList.set(data.outboundList || []);
          this.linkManMap.set(data.linkManMap || {});

          const caseTrackData = data.caseTrackList;
          if (caseTrackData) {
            this.caseTrackList.set(caseTrackData.items || []);
            this.caseTrackTotal.set(caseTrackData.total || 0);
          }
        }
        this.loading.set(false);
      },
      error: error => {
        console.error('加载催收历史失败:', error);
        this.loading.set(false);
      }
    });
  }

  // 加载电话记录
  private loadCallRecords(caseId: string): void {
    this.callRecordTableConfig.loading = true;
    this.callRecordsService.getRecords(caseId).subscribe({
      next: data => {
        this.callRecordList.set(data || []);
        this.callRecordTableConfig.total = (data || []).length;
        this.callRecordTableConfig.loading = false;
        this.cdr.detectChanges();
      },
      error: error => {
        console.error('加载电话记录失败:', error);
        this.callRecordTableConfig.loading = false;
        this.cdr.detectChanges();
      }
    });
  }

  // 获取联系人名称
  getContactName(type: string): string {
    return this.linkManMap()[type] || type;
  }
}
