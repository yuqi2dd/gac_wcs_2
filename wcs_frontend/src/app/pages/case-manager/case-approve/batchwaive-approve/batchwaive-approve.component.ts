import { CommonModule } from '@angular/common';
import { Component, ChangeDetectionStrategy, TemplateRef, ChangeDetectorRef, inject, viewChild, input, effect, signal, computed, AfterViewInit, DestroyRef } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormBuilder, FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { finalize } from 'rxjs/operators';

import { ApprovalActionsComponent } from '@app/pages/common/approval-actions/approval-actions.component';
import { ApprovalTraceListComponent } from '@app/pages/common/trace-list/trace-list.component';
import { DataListComponent } from '@app/shared/components/data-list/data-list.component';
import { DataTableComponent, DataTableField } from '@app/shared/components/data-table/data-table.component';
import { TranslatePipe } from '@app/shared/pipes/translate.pipe';
import { getWaiveTypeKey } from '@app/utils/waive-common-utils';
import { I18nService } from '@core/services/common/i18n.service';

import { NzSafeAny } from 'ng-zorro-antd/core/types';
import { NzDatePickerModule } from 'ng-zorro-antd/date-picker';
import { NzFormModule } from 'ng-zorro-antd/form';
import { NzInputModule } from 'ng-zorro-antd/input';
import { NzMessageService } from 'ng-zorro-antd/message';
import { NzModalService } from 'ng-zorro-antd/modal';
import { NzRadioModule } from 'ng-zorro-antd/radio';
import { NzSelectModule } from 'ng-zorro-antd/select';

import { BatchwaiveSubmitComponent } from './batchwaive-approve-finish/batchwaive-approve-finish.component';
import { batchWaiveInfoTableConfig, waivehistoryModalConfig } from './batchwaive-approve-table.config';
import { ApprovalPayload, batchwaiveApproveData, batchwaiveApproveService, batchwaiveSubmitData, procInst, traceList, userList, waiverlist } from './batchwaive-approve.service';
import { WaiverHistoryComponent } from './waiver-History/waiver-history.component';

@Component({
  selector: 'app-batchwaive-approve',
  templateUrl: './batchwaive-approve.component.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [
    CommonModule,
    TranslatePipe,
    DataListComponent,
    DataTableComponent,
    NzFormModule,
    NzInputModule,
    NzSelectModule,
    NzRadioModule,
    NzDatePickerModule,
    ReactiveFormsModule,
    ApprovalActionsComponent,
    ApprovalTraceListComponent
  ]
})
export class batchwaiveApproveComponent implements AfterViewInit {
  private batchwaiveApproveService = inject(batchwaiveApproveService);
  private message = inject(NzMessageService);
  private i18nService = inject(I18nService);
  private modal = inject(NzModalService);
  private cdr = inject(ChangeDetectorRef);
  private fb = inject(FormBuilder);
  private destroyRef = inject(DestroyRef);
  readonly objectName = 'batchwaive';

  procInstId = input<string>('');
  caseId = input<string>('');
  private lastLoadedProcInstId = '';

  // --- 状态管理 ---
  loading = signal<boolean>(false);
  approvalForm!: FormGroup;
  submitting = signal<boolean>(false);
  approveData = signal<batchwaiveApproveData | null>(null);
  displayData = signal<any>({});
  procInst = signal<procInst>({});
  traceList = signal<traceList[]>([]);
  lastApprove = signal<userList[]>([]);
  waiverList = signal<waiverlist[]>([]);

  // --- 表格配置 ---
  batchwaiveConfig = batchWaiveInfoTableConfig;
  waivehistoryConfig = waivehistoryModalConfig;

  readonly approverControlTpl = viewChild<TemplateRef<NzSafeAny>>('approverControlTpl');
  readonly commentsControlTpl = viewChild<TemplateRef<NzSafeAny>>('commentsControlTpl');
  readonly waiverListTpl = viewChild<TemplateRef<NzSafeAny>>('waiverListTpl');
  readonly accountIdLinkTpl = viewChild<TemplateRef<NzSafeAny>>('accountIdLinkTpl');

  approverOptions = computed(() => {
    const users = this.lastApprove();
    return users.map(user => ({
      label: user.userNameI18N!,
      value: user.userId!
    }));
  });

  approvalTraceList = computed<traceList[]>(() => {
    return this.traceList().map(item => ({
      nodeDefName: item.nodeDefName,
      userNameCn: item.userNameCn,
      handleTime: item.handleTime,
      comments: item.comments
    }));
  });
  static getIsSynText: any;

  get approverControl(): FormControl {
    return this.approvalForm.get('approver') as FormControl;
  }

  get commentsControl(): FormControl {
    return this.approvalForm.get('comments') as FormControl;
  }

  constructor() {
    this.initForm();

    effect(() => {
      const currentProcInstId = this.procInstId();
      if (currentProcInstId && currentProcInstId !== this.lastLoadedProcInstId) {
        this.lastLoadedProcInstId = currentProcInstId;
        this.getDataList(currentProcInstId);
      } else if (!currentProcInstId) {
        this.lastLoadedProcInstId = '';
        this.approveData.set(null);
      }
    });
  }

  private initForm(): void {
    this.approvalForm = this.fb.group({
      approver: [null],
      comments: [null, [Validators.required]]
    });
  }

  ngAfterViewInit(): void {
    const waiveTypeHeader = this.waivehistoryConfig.headers.find(h => h.field === 'waiveType');
    if (waiveTypeHeader) {
      waiveTypeHeader.formatter = (value: string) => {
        const key = getWaiveTypeKey(value);
        return key ? this.i18nService.translate(key) : '-';
      };
    }

    const findAndSet = (fieldName: string, tpl: TemplateRef<any> | undefined) => {
      const field = this.batchwaiveConfig.fields.find((f: DataTableField) => f.field === fieldName);
      if (field && tpl) {
        field.template = tpl;
      }
    };
    findAndSet('_approver_control', this.approverControlTpl());
    findAndSet('_comments_control', this.commentsControlTpl());
    findAndSet('_waiver_list', this.waiverListTpl());
    findAndSet('银行账号', this.accountIdLinkTpl());

    this.cdr.detectChanges();
  }

  openHistoryModal(): void {
    if (!this.procInstId()) {
      console.error('procInstId is not available.');
      return;
    }

    this.modal.create<WaiverHistoryComponent>({
      nzTitle: this.i18nService.translate('费用减免历史记录'),
      nzContent: WaiverHistoryComponent,
      nzData: {
        procInstId: this.procInstId()
      },
      nzBodyStyle: {
        padding: '10px 10px'
      },
      nzWidth: '60%',
      nzFooter: null
    });
  }

  getDataList(procInstId: string): void {
    this.loading.set(true);
    this.batchwaiveApproveService
      .getBatchwaiveApproveList(procInstId)
      .pipe(
        takeUntilDestroyed(this.destroyRef),
        finalize(() => {
          this.loading.set(false);
        })
      )
      .subscribe({
        next: response => {
          this.approveData.set(response);
          this.procInst.set(response.procInstId ?? {});
          this.traceList.set(response.traceList ?? []);
          this.lastApprove.set(response.lastApprove ?? []);
          this.waiverList.set(response.waiverlist ?? []);

          this.displayData.set({
            accountId: response.accountId || '',
            customerName: response.customerName || '',
            totalWaiveAmt: response.totalWaiveAmt || 0,
            waiveReason: response.waiveReason || ''
          });
        },
        error: () => {
          this.message.error(this.i18nService.translate('获取审批详情失败'));
          this.approveData.set(null);
        }
      });
  }

  submitApproval(): void {
    this.approvalForm.markAllAsTouched();
    this.approvalForm.updateValueAndValidity();
    if (this.commentsControl.invalid) {
      this.message.error(this.i18nService.translate('请填写所有必填项！'));
      return;
    }

    const isOverMaxAmt = this.approveData()?.overMaxWaiveAmt || 'N';
    const approverValue = this.approverControl.value;
    const approveStage = this.approveData()?.approveStage || '';
    if (!approverValue && isOverMaxAmt !== 'N') {
      this.message.error(this.i18nService.translate('请填写所有必填项！'));
      return;
    }

    if (approveStage !== '1' && !approverValue) {
      this.message.error(this.i18nService.translate('请填写所有必填项！'));
      return;
    }

    this.submitting.set(true);
    const payload: ApprovalPayload = {
      id: this.caseId(),
      overMaxWaiveAmt: isOverMaxAmt,
      approver: approverValue,
      procInstId: this.procInstId(),
      comments: this.commentsControl.value
    };
    this.batchwaiveApproveService
      .submitApproval(payload)
      .pipe(
        finalize(() => this.submitting.set(false)),
        takeUntilDestroyed(this.destroyRef)
      )
      .subscribe({
        next: (response: batchwaiveSubmitData) => {
          this.message.success(this.i18nService.translate('审批操作已提交成功。'));

          this.modal.create<BatchwaiveSubmitComponent>({
            nzTitle: this.i18nService.translate('减免完成'),
            nzContent: BatchwaiveSubmitComponent,
            nzData: response,
            nzBodyStyle: {
              padding: '10px 10px'
            },
            nzWidth: '60%',
            nzFooter: null
          });
        },
        error: err => {
          this.modal.error({
            nzTitle: this.i18nService.translate('操作失败'),
            nzContent: err.message || this.i18nService.translate('提交时发生错误，请稍后重试。')
          });
        }
      });
  }

  submitReject(): void {
    this.approvalForm.markAllAsTouched();
    this.approvalForm.updateValueAndValidity();

    // if (this.approvalForm.invalid) {
    //   this.message.error(this.i18nService.translate('请填写所有必填项！'));
    //   return;
    // }
    this.submitting.set(true);
    this.batchwaiveApproveService
      .submitReject(this.procInstId())
      .pipe(
        finalize(() => this.submitting.set(false)),
        takeUntilDestroyed(this.destroyRef)
      )
      .subscribe({
        next: () => {
          this.message.success(this.i18nService.translate('驳回操作已提交成功。'));
          this.approveData.set(null);
          this.cdr.detectChanges();
        },
        error: err => {
          this.modal.error({
            nzTitle: this.i18nService.translate('操作失败'),
            nzContent: err.message || this.i18nService.translate('提交时发生错误，请稍后重试。')
          });
        }
      });
  }
}
