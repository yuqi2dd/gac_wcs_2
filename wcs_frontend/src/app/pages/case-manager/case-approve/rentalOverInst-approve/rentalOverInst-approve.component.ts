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
import { NzRadioModule } from 'ng-zorro-antd/radio';
import { NzSelectModule } from 'ng-zorro-antd/select';

import { rentalOverInstInfoTableConfig } from './rentalOverInst-approve-table.config';
import { ApprovalPayload, rentalOverInstApproveData, rentalOverInstApproveService, traceList, userList, procInst } from './rentalOverInst-approve.service';

@Component({
  selector: 'app-rentalOverInst-approve',
  templateUrl: './rentalOverInst-approve.component.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [
    TranslatePipe,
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
export class rentalOverInstApproveComponent implements AfterViewInit {
  private rentalOverInstApproveService = inject(rentalOverInstApproveService);
  private message = inject(NzMessageService);
  private i18nService = inject(I18nService);
  private modal = inject(NzModalService);
  private cdr = inject(ChangeDetectorRef);
  private fb = inject(FormBuilder);
  private destroyRef = inject(DestroyRef);
  readonly objectName = 'rentalOverInst';

  procInstId = input<string>('');
  caseId = input<string>('');
  private lastLoadedProcInstId = '';

  // --- 状态管理 ---
  loading = signal<boolean>(false);
  approvalForm!: FormGroup;
  submitting = signal<boolean>(false);
  approveData = signal<rentalOverInstApproveData | null>(null);
  displayData = signal<any>({});
  traceList = signal<traceList[]>([]);
  lastApprove = signal<userList[]>([]);
  procInst = signal<procInst>({});

  // --- 表格配置 ---
  rentalOverInstConfig = rentalOverInstInfoTableConfig;

  readonly approverControlTpl = viewChild<TemplateRef<NzSafeAny>>('approverControlTpl');
  readonly commentsControlTpl = viewChild<TemplateRef<NzSafeAny>>('commentsControlTpl');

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
    const findAndSet = (fieldName: string, tpl: TemplateRef<any> | undefined) => {
      const field = this.rentalOverInstConfig.fields.find((f: DataTableField) => f.field === fieldName);
      if (field && tpl) {
        field.template = tpl;
      }
    };
    findAndSet('_approver_control', this.approverControlTpl());
    findAndSet('_comments_control', this.commentsControlTpl());

    this.cdr.detectChanges();
  }

  getDataList(procInstId: string): void {
    this.loading.set(true);
    this.rentalOverInstApproveService
      .getrentalOverInstApproveList(procInstId)
      .pipe(
        takeUntilDestroyed(this.destroyRef),
        finalize(() => {
          this.loading.set(false);
        })
      )
      .subscribe({
        next: response => {
          this.approveData.set(response);
          this.procInst.set(response.procInst ?? {});
          this.traceList.set(response.traceList ?? []);
          this.lastApprove.set(response.lastApprove ?? []);
          const rentalOverAmt = response.rentalOverAmt;
          const waiveOff = response.waiveOff;
          this.displayData.set({
            accountId: response.accountId || '',
            customerName: response.customerName || '',
            RENTAL_ID: rentalOverAmt?.RENTAL_ID || '',
            NET_OVERDUE_AMT: rentalOverAmt?.NET_OVERDUE_AMT || '',
            FROM_OVERDUE_DTE: rentalOverAmt?.FROM_OVERDUE_DTE || '',
            TO_OVERDUE_DTE: rentalOverAmt?.TO_OVERDUE_DTE || '',
            approveStage: waiveOff?.approveStage || '',
            waivePercent: waiveOff?.waivePercent || '',
            waiveAmt: waiveOff ? (((rentalOverAmt?.NET_OVERDUE_AMT || 0) * (waiveOff.waivePercent || 0)) / 100).toFixed(2) : '',
            waiveReason: waiveOff?.waiveReason || ''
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
    const approveStage = this.approveData()?.waiveOff?.approveStage || '';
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
      Reason: this.commentsControl.value
    };
    this.rentalOverInstApproveService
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
    this.rentalOverInstApproveService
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
