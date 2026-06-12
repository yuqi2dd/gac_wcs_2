import { DecimalPipe } from '@angular/common';
import { Component, OnInit, inject, signal, TemplateRef, ViewChild, AfterViewInit, ChangeDetectionStrategy, ChangeDetectorRef } from '@angular/core';
import { FormBuilder, FormGroup, FormArray, ReactiveFormsModule, Validators } from '@angular/forms';
import { Observable, of, startWith } from 'rxjs';
import { finalize } from 'rxjs/operators';

import { AntTableConfig } from '@app/shared/components/ant-table/ant-table.component';
import { DataListComponent } from '@app/shared/components/data-list/data-list.component';
import { PositionIdKey, UserIdKey } from '@config/constant';
import { I18nService } from '@core/services/common/i18n.service';
import { WindowService } from '@core/services/common/window.service';
import { FormModalComponent } from '@shared/components/form-modal/form-modal.component';
import { FormModalConfig, FormFieldType } from '@shared/components/form-modal/form-modal.types';
import { TranslatePipe } from '@shared/pipes/translate.pipe';

import { NzButtonModule } from 'ng-zorro-antd/button';
import { NzFormModule } from 'ng-zorro-antd/form';
import { NzIconModule } from 'ng-zorro-antd/icon';
import { NzInputModule } from 'ng-zorro-antd/input';
import { NzMessageService } from 'ng-zorro-antd/message';
import { NZ_MODAL_DATA, NzModalRef, NzModalService } from 'ng-zorro-antd/modal';
import { NzTableModule } from 'ng-zorro-antd/table';
import { NzUploadModule, NzUploadFile } from 'ng-zorro-antd/upload';

import { FeeWaiveRequestDto, PreWaiveOffUserItem, ReWaiveOffResponse, WaiveOffApplyService, accountIdsMapItem } from './waive-off-apply.service';
import { FeeResultItem } from '../fee-waive-off.service';
import { getWaiveOffApplyFormConfig, getAccountFormValidators, fileSizeValidator } from './waive-off-apply-form.config';

interface WaiveOffApplyData {
  apiData: ReWaiveOffResponse;
  originalSelections: FeeResultItem[];
}

@Component({
  selector: 'app-waive-off-apply',
  templateUrl: './waive-off-apply.component.html',
  styleUrls: ['./waive-off-apply.component.less'],
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [ReactiveFormsModule, NzFormModule, NzInputModule, NzTableModule, DataListComponent, NzButtonModule, NzUploadModule, NzIconModule, TranslatePipe, FormModalComponent, DecimalPipe]
})
export class WaiveOffApplyComponent implements OnInit, AfterViewInit {
  private fb = inject(FormBuilder);
  private modalRef = inject(NzModalRef);
  private modal = inject(NzModalService);
  private message = inject(NzMessageService);
  private i18nService = inject(I18nService);
  private windowService = inject(WindowService);
  private applyService = inject(WaiveOffApplyService);
  private receivedData = inject(NZ_MODAL_DATA) as WaiveOffApplyData;
  private cdr = inject(ChangeDetectorRef);

  // 表单和配置
  form!: FormGroup;
  formConfig: FormModalConfig | null = null;
  accountsTableConfig: AntTableConfig | null = null;
  accountsTableData: accountIdsMapItem[] = [];
  // 数据
  selectedAccounts: accountIdsMapItem[] = [];
  approverOptions$: Observable<Array<{ label: string; value: string }>> = of([]);
  hasApprovers = false;

  // 状态
  submitting = signal(false);
  totalWaiveAmount = signal(0);
  // 文件列表
  fileList = signal<NzUploadFile[]>([]);

  // 模板引用
  @ViewChild('accountsTable') accountsTableTemplate!: TemplateRef<unknown>;
  @ViewChild('fileUpload') fileUploadTemplate!: TemplateRef<unknown>;
  @ViewChild('principleInputTpl') principleInputTpl!: TemplateRef<unknown>;
  @ViewChild('lxInputTpl') lxInputTpl!: TemplateRef<unknown>;
  @ViewChild('fxInputTpl') fxInputTpl!: TemplateRef<unknown>;

  constructor() {
    this.selectedAccounts = this.receivedData.apiData.accountIdsMap || [];
    const approverOptions = this.buildApproverOptions(this.receivedData.apiData.userList || []);
    this.hasApprovers = approverOptions.length > 0;
    this.approverOptions$ = of(approverOptions);
  }

  ngOnInit(): void {
    this.buildForm();
    this.setupTotalAmountCalculation();

    if (!this.hasApprovers) {
      this.message.warning(this.i18nService.translate('当前无可选审批人，暂不可提交'));
    }
  }

  ngAfterViewInit(): void {
    this.buildTableConfig();
    this.buildFormConfig();
    this.cdr.detectChanges();
  }

  private buildTableConfig(): void {
    this.accountsTableConfig = {
      headers: [
        {
          title: '银行账号',
          field: 'account_id'
        },
        {
          title: '减免本金',
          tdTemplate: this.principleInputTpl
        },
        {
          title: '减免利息',
          tdTemplate: this.lxInputTpl
        },
        {
          title: '减免罚息',
          tdTemplate: this.fxInputTpl,
          thClassList: ['required-mark-header']
        }
      ],
      pageIndex: 1,
      pageSize: 0,
      total: 0,
      loading: false,
      showPagination: false
    };
  }

  /**
   * 构建响应式表单
   */
  private buildForm(): void {
    // 创建账户表单数组
    const accountControls = this.selectedAccounts.map(acc => {
      const validators = getAccountFormValidators(acc);
      return this.fb.group({
        accountId: [{ value: acc.account_id, disabled: true }],
        waiveOffPrinciple: validators.waiveOffPrinciple,
        waiveOffLx: validators.waiveOffLx,
        waiveOffFx: validators.waiveOffFx
      });
    });

    // 创建主表单
    this.form = this.fb.group({
      accounts: this.fb.array(accountControls),
      chargeTypeName: [null],
      approver: [null, this.hasApprovers ? [Validators.required] : []],
      waiveReason: [''],
      fileUp: [null, [fileSizeValidator(15)]]
    });
  }

  /**
   * 构建表单配置
   */
  private buildFormConfig(): void {
    const baseConfig = getWaiveOffApplyFormConfig(this.approverOptions$, this.hasApprovers);

    this.formConfig = {
      ...baseConfig,
      fields: [
        {
          field: 'accounts',
          type: FormFieldType.CUSTOM,
          label: '账户减免明细',
          template: this.accountsTableTemplate
        },
        ...(baseConfig.fields || []),
        {
          field: 'fileUp',
          label: '附件上传',
          type: FormFieldType.CUSTOM,
          template: this.fileUploadTemplate,
          helpText: '附件大小不超过15MB'
        }
      ],
      customButtons: [
        {
          text: '取消',
          type: 'default',
          onClick: () => this.handleCancel()
        },
        {
          text: '提交',
          type: 'primary',
          disabled: !this.hasApprovers,
          onClick: () => this.handleSubmit(),
          loading: this.submitting()
        }
      ]
    } as FormModalConfig;
  }

  private buildApproverOptions(userList: PreWaiveOffUserItem[]): Array<{ label: string; value: string }> {
    const currentLocale = this.i18nService.getlocale();

    return (userList || [])
      .map(user => {
        const firstPosition = user.positions?.[0];
        const positionId = firstPosition?.positionId || firstPosition?.position_id;
        const value = positionId ? `${user.userId}:${positionId}` : user.userId;

        const cnName = (user.userNameCn || '').trim();
        const enName = (user.userNameEn || '').trim();
        const displayName = currentLocale === 'en-US' ? enName || cnName : cnName || enName;
        const label = displayName ? `${displayName} (${user.userId})` : user.userId;

        return {
          label,
          value
        };
      })
      .filter(item => !!item.value);
  }

  /**
   * 设置总金额计算
   */
  private setupTotalAmountCalculation(): void {
    this.accountsFormArray.valueChanges.pipe(startWith(this.accountsFormArray.value)).subscribe(values => {
      const total = values.reduce((sum: number, acc: unknown) => {
        const account = acc as {
          waiveOffPrinciple?: number;
          waiveOffLx?: number;
          waiveOffFx?: number;
        };
        return sum + (Number(account.waiveOffPrinciple) || 0) + (Number(account.waiveOffLx) || 0) + (Number(account.waiveOffFx) || 0);
      }, 0);
      this.totalWaiveAmount.set(total);
    });
  }

  /**
   * 提交表单
   */
  handleSubmit(): void {
    if (!this.hasApprovers) {
      this.message.warning(this.i18nService.translate('当前无可选审批人，暂不可提交'));
      return;
    }

    if (this.form.invalid) {
      this.form.markAllAsTouched();
      this.message.error(this.i18nService.translate('请完善表单信息'));
      return;
    }

    // 检查总减免金额
    if (this.totalWaiveAmount() <= 0) {
      this.message.warning(this.i18nService.translate('减免总金额必须大于0'));
      return;
    }

    this.submitting.set(true);

    const { feeWaiveRequestDto, fileUp } = this.buildSubmitParams();

    this.applyService
      .submitWaiveOff(feeWaiveRequestDto, fileUp)
      .pipe(finalize(() => this.submitting.set(false)))
      .subscribe({
        next: () => {
          this.message.success(this.i18nService.translate('提交成功'));
          this.modalRef.close('success');
        },
        error: err => {
          console.error('提交减免申请失败:', err);
          this.message.error(this.i18nService.translate('提交失败'));
        }
      });
  }

  /**
   * 构建提交参数
   */
  private buildSubmitParams(): { feeWaiveRequestDto: FeeWaiveRequestDto; fileUp?: File } {
    const formValue = this.form.getRawValue();

    // 账户减免信息
    const contractEtc = formValue.accounts
      .map(
        (acc: { accountId: string; waiveOffPrinciple?: number; waiveOffLx?: number; waiveOffFx?: number }) =>
          `${acc.accountId},${acc.waiveOffPrinciple || 0},${acc.waiveOffLx || 0},${acc.waiveOffFx || 0}`
      )
      .join(';');

    const waiveType = formValue.chargeTypeName || '';
    const userId = this.windowService.getSessionStorage(UserIdKey) || '';
    const positionId = this.windowService.getSessionStorage(PositionIdKey) || '';
    const feeWaiveRequestDto: FeeWaiveRequestDto = {
      userId,
      positionId,
      caseId: this.receivedData.apiData.caseId,
      realName: '',
      taskId: this.receivedData.apiData.taskId,
      contractEtc,
      waiveAmt: this.totalWaiveAmount().toString(),
      waiveType,
      waivePercent: '',
      chargeTypeName: waiveType,
      approver: formValue.approver || '',
      waiveReason: formValue.waiveReason || '',
      parentPositionId: this.receivedData.apiData.parentPositionId || '',
      odiFromdte: '',
      odiTodte: ''
    };

    const uploadValue = formValue.fileUp as NzUploadFile | File | null;
    const fileUp = (uploadValue as NzUploadFile | null)?.originFileObj || ((uploadValue as File | null) ?? undefined);

    return { feeWaiveRequestDto, fileUp };
  }

  /**
   * 取消操作
   */
  handleCancel(): void {
    this.modalRef.close();
  }
  /**
   * 上传前处理
   */
  beforeUpload = (file: NzUploadFile): boolean => {
    // 验证文件大小
    const fileSizeInMB = file.size! / (1024 * 1024);
    if (fileSizeInMB > 15) {
      this.message.error(
        this.i18nService.translate('文件大小超过{size}', {
          size: '15MB'
        })
      );
      return false;
    }

    this.form.patchValue({ fileUp: file as unknown as File });
    this.form.get('fileUp')?.markAsDirty();
    this.form.get('fileUp')?.updateValueAndValidity();

    // 更新文件列表
    this.fileList.set([file]);

    // 返回 false 阻止自动上传
    return false;
  };

  /**
   * 移除文件
   */
  handleRemove = (): boolean => {
    this.form.patchValue({ fileUp: null });
    this.fileList.set([]);
    return true;
  };
  /**
   * 获取账户表单数组
   */
  get accountsFormArray(): FormArray {
    return this.form.get('accounts') as FormArray;
  }

  /**
   * 获取账户表单组数组
   */
  get accountsControls(): FormGroup[] {
    return this.accountsFormArray.controls as FormGroup[];
  }
}
