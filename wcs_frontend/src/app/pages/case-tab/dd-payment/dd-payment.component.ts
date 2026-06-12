import { Component, input, signal, effect, inject, ChangeDetectionStrategy, ChangeDetectorRef, OnInit } from '@angular/core';
import { finalize } from 'rxjs/operators';

import { AntTableConfig } from '@shared/components/ant-table/ant-table.component';
import { DataListComponent } from '@shared/components/data-list/data-list.component';
import { QueryFormComponent } from '@shared/components/query-form/query-form.component';
import { QueryFormConfig, QueryFieldType } from '@shared/components/query-form/query-form.types';
import { TranslatePipe } from '@shared/pipes/translate.pipe';

import { NzSafeAny } from 'ng-zorro-antd/core/types';

import { DDPaymentService, DDPaymentItem } from './dd-payment.service';

interface SearchParam {
  accountId?: string;
  deductionResult?: string;
}

@Component({
  selector: 'app-dd-payment',
  templateUrl: './dd-payment.component.html',
  styleUrls: ['./dd-payment.component.less'],
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [QueryFormComponent, DataListComponent, TranslatePipe]
})
export class DDPaymentComponent implements OnInit {
  private ddPaymentService = inject(DDPaymentService);
  private cdr = inject(ChangeDetectorRef);

  caseId = input<string>('');
  taskId = input<string>('');

  // 查询参数
  searchParam: Partial<SearchParam> = {};

  // 扣款流水列表
  dataList = signal<DDPaymentItem[]>([]);

  // 账户选项列表
  accountOptions = signal<string[]>([]);

  // 表格配置
  tableConfig!: AntTableConfig;

  // 查询表单配置
  queryFormConfig!: QueryFormConfig;

  constructor() {
    // 使用 effect 监听输入参数变化，自动加载数据
    effect(() => {
      const caseId = this.caseId();

      if (caseId) {
        this.loadInitialData();
      }
    });
  }

  ngOnInit(): void {
    this.initQueryForm();
    this.initTable();
  }

  // 初始化查询表单
  private initQueryForm(): void {
    this.queryFormConfig = {
      collapsible: false,
      fields: [
        {
          field: '银行账号',
          label: '账户列表',
          type: QueryFieldType.SELECT,
          placeholder: '请选择账户',
          options: [] // 将在加载数据后更新
        },
        {
          field: 'deductionResult',
          label: '扣款结果',
          type: QueryFieldType.SELECT,
          placeholder: '请选择扣款结果',
          options: [
            { label: '成功', value: 'S' },
            { label: '失败', value: 'F' }
          ]
        }
      ]
    };
  }

  // 初始化表格
  private initTable(): void {
    this.tableConfig = {
      headers: [
        {
          title: '扣款时间',
          field: 'buckle_time'
        },
        {
          title: '扣款日期',
          field: 'chargebacks_date'
        },
        {
          title: '扣款金额',
          field: 'chargebacks_amount'
        },
        {
          title: '还款人',
          field: 'payer'
        },
        {
          title: '银行编号',
          field: 'bank_number'
        },
        {
          title: '银行账号',
          field: 'bank_account'
        },
        {
          title: '扣款结果',
          field: 'chargebacks_result'
        },
        {
          title: '银行备注',
          field: 'bank_memo'
        },
        {
          title: '银行摘要',
          field: 'bank_summary'
        }
      ],
      total: 0,
      showCheckbox: false,
      showPagination: false,
      isNormalTable: false,
      loading: false,
      pageSize: 10,
      pageIndex: 1
    };
  }

  // 加载初始数据（获取账户列表）
  private loadInitialData(): void {
    const caseId = this.caseId();

    this.tableConfig.loading = true;
    this.ddPaymentService.getDDPaymentView(caseId).subscribe({
      next: data => {
        if (data) {
          const accounts = data.conList?.map(item => item.account_id) || [];
          this.accountOptions.set(accounts);

          // 更新 queryFormConfig 中的账户选项
          const accountField = this.queryFormConfig.fields.find(f => f.field === '银行账号');
          if (accountField) {
            accountField.options = accounts;
          }

          if (data.accountId) {
            this.searchParam.accountId = data.accountId;
          }

          if (data.deductionResult) {
            this.searchParam.deductionResult = data.deductionResult;
          }

          // 加载数据列表
          this.dataList.set(data.chargeList || []);
          this.tableConfig.total = data.chargeList?.length || 0;
        }
        this.tableConfig.loading = false;
        this.tableChangeDectction();
      },
      error: (error: any) => {
        console.error('加载扣款流水数据失败:', error);
        this.tableConfig.loading = false;
        this.tableChangeDectction();
      }
    });
  }

  // 加载扣款流水数据
  private loadDDPaymentData(): void {
    const caseId = this.caseId();
    const accountId = this.searchParam.accountId;
    const deductionResult = this.searchParam.deductionResult;

    this.tableConfig.loading = true;
    this.ddPaymentService
      .getDDPaymentView(caseId, accountId, deductionResult)
      .pipe(
        finalize(() => {
          this.tableConfig.loading = false;
          this.tableChangeDectction();
        })
      )
      .subscribe({
        next: data => {
          if (data) {
            this.dataList.set(data.chargeList || []);
            this.tableConfig.total = data.chargeList?.length || 0;
          }
        },
        error: (error: any) => {
          console.error('加载扣款流水数据失败:', error);
        }
      });
  }

  /** 处理查询 */
  handleSearch(params: Record<string, NzSafeAny>): void {
    this.searchParam = params;
    this.loadDDPaymentData();
  }

  /** 处理重置 */
  handleReset(): void {
    this.searchParam = {};
    this.loadDDPaymentData();
  }

  // 触发表格变更检测
  private tableChangeDectction(): void {
    this.dataList.set([...this.dataList()]);
    this.cdr.detectChanges();
  }
}
