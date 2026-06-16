import { Component, ChangeDetectionStrategy, TemplateRef, ChangeDetectorRef, inject, viewChild, input, effect, signal, computed, AfterViewInit, DestroyRef } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormBuilder, FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { finalize } from 'rxjs/operators';

import { ApprovalActionsComponent } from '@app/pages/common/approval-actions/approval-actions.component';
import { CaseLinkComponent } from '@app/pages/common/case-view/case-view.component';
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

import { stageTransferInfoTableConfig } from './stageTransfer-approve-table.config';
import { ApprovalPayload, stageTransferApproveData, stageTransferApproveService, traceList } from './stageTransfer-approve.service';

@Component({
  selector: 'app-stageTransfer-approve',
  templateUrl: './stageTransfer-approve.component.html',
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
    CaseLinkComponent,
    ApprovalActionsComponent,
    ApprovalTraceListComponent
  ]
})
export class StageTransferApproveComponent implements AfterViewInit {
  private stageTransferApproveService = inject(stageTransferApproveService);
  private message = inject(NzMessageService);
  private i18nService = inject(I18nService);
  private modal = inject(NzModalService);
  private cdr = inject(ChangeDetectorRef);
  private fb = inject(FormBuilder);
  private destroyRef = inject(DestroyRef);
  readonly objectName = 'StageTransfer';

  procInstId = input<string>('');
  caseId = input<string>('');
  private lastLoadedProcInstId = '';

  // --- 状态管理 ---
  loading = signal<boolean>(false);
  approvalForm!: FormGroup;
  submitting = signal<boolean>(false);
  approveData = signal<stageTransferApproveData | null>(null);
  traceList = signal<traceList[]>([]);
  displayData = signal<any>({});

  // --- 表格配置 ---
  stageTransferConfig = stageTransferInfoTableConfig;

  private readonly stageKeyMap: Record<string, string> = {
    FIELD_COLL: '现场',
    OUTSR_COLL: '委外',
    LITIG_COLL: '待诉讼',
    Write_off: '待核销',
    INF_REPAIR: '信息修复'
  };

  caseIdLinkTpl = viewChild.required<TemplateRef<any>>('caseIdLinkTpl');
  readonly finalTargetStageTpl = viewChild<TemplateRef<NzSafeAny>>('finalTargetStageTpl');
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

  get stageControl(): FormControl {
    return this.approvalForm.get('stage') as FormControl;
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
      stage: [null, Validators.required],
      comments: [null, [Validators.required]]
    });
  }

  ngAfterViewInit(): void {
    const findAndSet = (fieldName: string, tpl: TemplateRef<any> | undefined) => {
      const field = this.stageTransferConfig.fields.find((f: DataTableField) => f.field === fieldName);
      if (field && tpl) {
        field.template = tpl;
      }
    };
    findAndSet('_finalTargetStage_control', this.finalTargetStageTpl());
    findAndSet('_comments_control', this.commentsControlTpl());
    findAndSet('_caseIdLinkTpl', this.caseIdLinkTpl());

    this.cdr.detectChanges();
  }

  getStageI18nKey = (stageCode?: string): string => {
    if (!stageCode) {
      return ''; // 如果 stageCode 本身就是空的，返回空字符串
    }
    return this.stageKeyMap[stageCode] || stageCode;
  };
  getDataList(procInstId: string): void {
    this.loading.set(true);
    this.stageTransferApproveService
      .getStageTransferApproveList(procInstId)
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
          const stageApplication = response.stageApplication;
          const procInst = response.procInst;

          if (stageApplication?.targetStage) {
            this.approvalForm.patchValue({
              stage: stageApplication.targetStage
            });
          }

          this.displayData.set({
            caseId: procInst.caseId,
            accountId: procInst.accountId,
            currentStage: this.getStageI18nKey(stageApplication?.currentStage),
            targetStage: this.getStageI18nKey(stageApplication?.targetStage),
            applyMan: procInst?.applyMan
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

    if (this.approvalForm.invalid) {
      this.message.error(this.i18nService.translate('请填写所有必填项！'));
      return;
    }
    this.submitting.set(true);
    const payload: ApprovalPayload = {
      stage: this.stageControl.value,
      procInstId: this.procInstId(),
      Reason: this.commentsControl.value
    };
    this.stageTransferApproveService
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
    this.stageTransferApproveService
      .submitReject(this.procInstId(), this.commentsControl.value)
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
