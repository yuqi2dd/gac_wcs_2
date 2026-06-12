import { Component, ChangeDetectionStrategy, TemplateRef, ChangeDetectorRef, inject, viewChild, input, effect, signal, computed, AfterViewInit, DestroyRef } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormBuilder, FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { finalize } from 'rxjs/operators';

import { WaiveOffAttachmentComponent, WaiveOffAttachmentModalData } from '@app/pages/case-tab/fee-waive-off/waive-off-apply/waive-off-attachment/waive-off-attachment.component';
import { ApprovalActionsComponent } from '@app/pages/common/approval-actions/approval-actions.component';
import { ApprovalTraceListComponent } from '@app/pages/common/trace-list/trace-list.component';
import { DataTableComponent, DataTableField } from '@app/shared/components/data-table/data-table.component';
import { TranslatePipe } from '@app/shared/pipes/translate.pipe';
import { I18nService } from '@core/services/common/i18n.service';
import { DataListComponent } from '@shared/components/data-list/data-list.component';

import { NzButtonModule } from 'ng-zorro-antd/button';
import { NzSafeAny } from 'ng-zorro-antd/core/types';
import { NzFormModule } from 'ng-zorro-antd/form';
import { NzIconModule } from 'ng-zorro-antd/icon';
import { NzInputModule } from 'ng-zorro-antd/input';
import { NzMessageService } from 'ng-zorro-antd/message';
import { NzModalService } from 'ng-zorro-antd/modal';
import { NzSelectModule } from 'ng-zorro-antd/select';

import { WaiveOffSubmitComponent } from './waiveoff-approve-finish/waiveoff-approve-finish.component';
import { waiveoffApproveInfoConfig, waiveoffApproveTableConfig } from './waiveoff-approve-table.config';
import {
  waiveoffApproveService,
  WaiveoffApproveData,
  ApprovalPayload,
  WaiveoffSubmitData,
  traceList,
  chargeFee,
  userList,
  WaiveoffTableDisplayData,
  WaiveoffRejectPayload
} from './waiveoff-approve.service';

@Component({
  selector: 'app-waiveoff-approve',
  templateUrl: './waiveoff-approve.component.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [
    TranslatePipe,
    DataListComponent,
    DataTableComponent,
    NzFormModule,
    NzInputModule,
    NzButtonModule,
    NzIconModule,
    NzSelectModule,
    ReactiveFormsModule,
    ApprovalActionsComponent,
    ApprovalTraceListComponent
  ]
})
export class WaiveoffApproveComponent implements AfterViewInit {
  private waiveoffApproveService = inject(waiveoffApproveService);
  private message = inject(NzMessageService);
  private i18nService = inject(I18nService);
  private modal = inject(NzModalService);
  private cdr = inject(ChangeDetectorRef);
  private fb = inject(FormBuilder);
  private destroyRef = inject(DestroyRef);
  readonly objectName = 'FeeWaiveoff';

  procInstId = input<string>('');
  caseId = input<string>('');
  private lastLoadedProcInstId = '';

  // --- 状态管理 ---
  loading = signal<boolean>(false);
  approveData = signal<WaiveoffApproveData | null>(null);
  approvalForm!: FormGroup;
  submitting = signal<boolean>(false);

  chargeFee = signal<chargeFee[]>([]);
  traceList = signal<traceList[]>([]);
  userList = signal<userList[]>([]);
  waiveOffDetailForTable = signal<WaiveoffTableDisplayData>({} as WaiveoffTableDisplayData);

  // --- 表格配置 ---
  writeoffInfoConfig = waiveoffApproveInfoConfig;
  approveTableConfig = waiveoffApproveTableConfig;

  readonly fileIdTpl = viewChild<TemplateRef<NzSafeAny>>('fileIdTpl');
  readonly approverControlTpl = viewChild<TemplateRef<NzSafeAny>>('approverControlTpl');
  readonly commentsControlTpl = viewChild<TemplateRef<NzSafeAny>>('commentsControlTpl');

  approverOptions = computed(() => {
    const users = this.userList();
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

  // 【新增】为表单控件创建 Getter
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

    effect(() => {
      const data = this.approveData();
      if (data) {
        const isOverMaxAmt = data.overMaxWaiveAmt === 'Y';
        if (!isOverMaxAmt) {
          this.approverControl.setValidators([Validators.required]);
        } else {
          this.approverControl.clearValidators();
        }
      } else {
        this.approverControl.setValidators([Validators.required]);
      }
      this.approverControl.updateValueAndValidity();
    });
  }

  private initForm(): void {
    this.approvalForm = this.fb.group({
      approver: [null, [Validators.required]],
      comments: [null, [Validators.required]]
    });
  }

  ngAfterViewInit(): void {
    const findAndSet = (fieldName: string, tpl: TemplateRef<NzSafeAny> | undefined): void => {
      const field = this.approveTableConfig.fields.find((f: DataTableField) => f.field === fieldName);
      if (field && tpl) {
        field.template = tpl;
      }
    };

    findAndSet('fileId', this.fileIdTpl());
    findAndSet('_approver_control', this.approverControlTpl());
    findAndSet('_comments_control', this.commentsControlTpl());

    this.cdr.detectChanges();
  }

  getDataList(procInstId: string): void {
    this.loading.set(true);
    this.waiveOffDetailForTable.set({} as WaiveoffTableDisplayData);
    this.waiveoffApproveService
      .getWaiveoffApproveList(procInstId)
      .pipe(
        takeUntilDestroyed(this.destroyRef),
        finalize(() => {
          this.loading.set(false);
        })
      )
      .subscribe({
        next: response => {
          this.approveData.set(response);

          const waiveOffDetail = response.waiveOff;
          const procInstDetail = response.procInst;
          this.waiveOffDetailForTable.set({ ...(waiveOffDetail ?? {}), ...(procInstDetail ?? {}) } as WaiveoffTableDisplayData);

          const approverUsers = response.userList ?? [];
          this.chargeFee.set(response.chargeFee ?? []);
          this.traceList.set(response.traceList ?? []);
          this.userList.set(approverUsers);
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
      waiveType: '1',
      id: this.waiveOffDetailForTable().id ?? '',
      overMaxWaiveAmt: this.approveData()?.overMaxWaiveAmt || 'N',
      waiveReason: this.commentsControl.value,
      procInstId: this.procInstId(),
      approver: this.approverControl.value
    };
    this.waiveoffApproveService
      .submitApproval(payload)
      .pipe(
        finalize(() => this.submitting.set(false)),
        takeUntilDestroyed(this.destroyRef)
      )
      .subscribe({
        next: (resultData: WaiveoffSubmitData) => {
          this.modal.create({
            nzTitle: this.i18nService.translate('审批操作已提交成功。'),
            nzContent: WaiveOffSubmitComponent,
            nzData: resultData,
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
    const payload: WaiveoffRejectPayload = {
      procInstId: this.procInstId(),
      comments: this.commentsControl.value ?? ''
    };

    this.waiveoffApproveService
      .submitReject(payload)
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

  getAttachment(): void {
    const fileId = this.waiveOffDetailForTable()?.fileId;
    if (!fileId) {
      this.message.warning(this.i18nService.translate('缺少文件ID'));
      return;
    }
    this.modal.create<WaiveOffAttachmentComponent, WaiveOffAttachmentModalData>({
      nzTitle: this.i18nService.translate('附件信息'),
      nzContent: WaiveOffAttachmentComponent,
      nzData: {
        caseId: this.caseId(),
        fileId,
        waiveOff: 'Y'
      },
      nzBodyStyle: {
        padding: '10px 10px'
      },
      nzWidth: '60%',
      nzFooter: null
    });
  }
}
