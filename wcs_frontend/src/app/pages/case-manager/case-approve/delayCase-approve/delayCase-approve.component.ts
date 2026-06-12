import { Component, ChangeDetectionStrategy, TemplateRef, ChangeDetectorRef, inject, viewChild, input, effect, signal, computed, AfterViewInit, DestroyRef } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormBuilder, FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { finalize } from 'rxjs/operators';

import { ApprovalActionsComponent } from '@app/pages/common/approval-actions/approval-actions.component';
import { ApprovalTraceListComponent } from '@app/pages/common/trace-list/trace-list.component';
import { DataTableComponent, DataTableField } from '@app/shared/components/data-table/data-table.component';
import { TranslatePipe } from '@app/shared/pipes/translate.pipe';
import { I18nService } from '@core/services/common/i18n.service';

import { NzSafeAny } from 'ng-zorro-antd/core/types';
import { NzDatePickerModule } from 'ng-zorro-antd/date-picker';
import { NzFormModule } from 'ng-zorro-antd/form';
import { NzInputModule } from 'ng-zorro-antd/input';
import { NzMessageService } from 'ng-zorro-antd/message';
import { NzModalService } from 'ng-zorro-antd/modal';
import { NzSelectModule } from 'ng-zorro-antd/select';

import { delayCaseInfoTableConfig } from './delayCase-approve-table.config';
import { ApprovalPayload, DelayCaseApproveData, delayCaseApproveService, traceList } from './delayCase-approve.service';

@Component({
  selector: 'app-delayCase-approve',
  templateUrl: './delayCase-approve.component.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [TranslatePipe, DataTableComponent, NzFormModule, NzInputModule, NzSelectModule, NzDatePickerModule, ReactiveFormsModule, ApprovalActionsComponent, ApprovalTraceListComponent]
})
export class DelayCaseApproveComponent implements AfterViewInit {
  private delayCaseApproveService = inject(delayCaseApproveService);
  private message = inject(NzMessageService);
  private i18nService = inject(I18nService);
  private modal = inject(NzModalService);
  private cdr = inject(ChangeDetectorRef);
  private fb = inject(FormBuilder);
  private destroyRef = inject(DestroyRef);
  readonly objectName = 'DelayCase';

  procInstId = input<string>('');
  caseId = input<string>('');
  private lastLoadedProcInstId = '';

  // --- 状态管理 ---
  loading = signal<boolean>(false);
  approvalForm!: FormGroup;
  submitting = signal<boolean>(false);
  approveData = signal<DelayCaseApproveData | null>(null);
  displayData = signal<any>({});
  traceList = signal<traceList[]>([]);

  // --- 表格配置 ---
  delayCaseConfig = delayCaseInfoTableConfig;

  readonly commentsControlTpl = viewChild<TemplateRef<NzSafeAny>>('commentsControlTpl');

  approvalTraceList = computed<traceList[]>(() => {
    return this.traceList().map(item => ({
      nodeDefName: item.nodeDefName,
      userNameCn: item.userNameCn,
      handleTime: item.handleTime,
      comments: item.comments
    }));
  });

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
      comments: [null, [Validators.required]]
    });
  }

  ngAfterViewInit(): void {
    const findAndSet = (fieldName: string, tpl: TemplateRef<any> | undefined) => {
      const field = this.delayCaseConfig.fields.find((f: DataTableField) => f.field === fieldName);
      if (field && tpl) {
        field.template = tpl;
      }
    };
    findAndSet('_comments_control', this.commentsControlTpl());

    this.cdr.detectChanges();
  }

  getDataList(procInstId: string): void {
    this.loading.set(true);
    this.delayCaseApproveService
      .getDelayCaseApproveList(procInstId)
      .pipe(
        takeUntilDestroyed(this.destroyRef),
        finalize(() => {
          this.loading.set(false);
        })
      )
      .subscribe({
        next: response => {
          this.traceList.set(response.traceList ?? []);
          this.approveData.set(response);

          const caseSumNewJoinData = response.caseSumNewJoin;
          const caseSumNewData = response.caseSumNew;

          const aggregatedData = {
            ...(response.procInst ?? {}),
            caseDeadEndDate: caseSumNewJoinData?.caseDeadEndDate ?? null,
            delay_date: response.delay_date ?? null,
            overdueDD: caseSumNewData?.overdueDD ?? null
          };

          this.displayData.set(aggregatedData);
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

    if (this.approvalForm.invalid) {
      this.message.error(this.i18nService.translate('请填写所有必填项！'));
      return;
    }
    this.submitting.set(true);
    const payload: ApprovalPayload = {
      procInstId: this.procInstId(),
      Reason: this.commentsControl.value
    };
    this.delayCaseApproveService
      .submitApproval(payload)
      .pipe(
        finalize(() => this.submitting.set(false)),
        takeUntilDestroyed(this.destroyRef)
      )
      .subscribe({
        next: () => {
          this.message.success(this.i18nService.translate('审批操作已提交成功。'));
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

  submitReject(): void {
    this.approvalForm.markAllAsTouched();
    this.approvalForm.updateValueAndValidity();

    // if (this.approvalForm.invalid) {
    //   this.message.error(this.i18nService.translate('请填写所有必填项！'));
    //   return;
    // }
    this.submitting.set(true);
    this.delayCaseApproveService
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
