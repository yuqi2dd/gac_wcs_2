import { ChangeDetectionStrategy, ChangeDetectorRef, Component, OnInit, TemplateRef, inject, viewChild } from '@angular/core';
import { Router } from '@angular/router';
import { finalize } from 'rxjs/operators';

import { AntTableConfig, SortFile } from '@shared/components/ant-table/ant-table.component';
import { DataListComponent } from '@shared/components/data-list/data-list.component';
import { QueryFormComponent } from '@shared/components/query-form/query-form.component';
import { QueryFieldType, QueryFormConfig, SelectOption } from '@shared/components/query-form/query-form.types';
import { TranslatePipe } from '@shared/pipes/translate.pipe';

import { NzButtonModule } from 'ng-zorro-antd/button';
import { NzSafeAny } from 'ng-zorro-antd/core/types';
import { NzIconModule } from 'ng-zorro-antd/icon';
import { NzMessageService } from 'ng-zorro-antd/message';
import { NzTableQueryParams } from 'ng-zorro-antd/table';

import { AccountQueryData, AccountQueryService, SearchCommonVO } from './account-query.service';

interface SearchParam {
  accountId?: string;
  customerName?: string;
  paymentDD?: string;
  financialProductNme?: string;
  orderBy?: string;
  orderDir?: 'ASC' | 'DESC';
}

@Component({
  selector: 'app-account-query',
  templateUrl: './account-query.component.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [QueryFormComponent, DataListComponent, NzButtonModule, NzIconModule, TranslatePipe]
})
export class AccountQueryComponent implements OnInit {
  readonly operationTpl = viewChild.required<TemplateRef<NzSafeAny>>('operationTpl');

  searchParam: Partial<SearchParam> = {};
  queryFormConfig!: QueryFormConfig;
  tableConfig!: AntTableConfig;

  checkedArray: AccountQueryData[] = [];
  dataList: AccountQueryData[] = [];

  private message = inject(NzMessageService);
  private router = inject(Router);
  private cdr = inject(ChangeDetectorRef);
  private dataService = inject(AccountQueryService);

  private productTypeOptions: SelectOption[] = [];

  ngOnInit(): void {
    this.initTable();
    this.initQueryForm();
    this.loadEnums();
    this.getDataList();
  }

  selectedChecked(e: NzSafeAny): void {
    this.checkedArray = [...e];
  }

  reloadTable(): void {
    this.getDataList();
  }

  tableChangeDectction(): void {
    this.dataList = [...this.dataList];
    this.cdr.detectChanges();
  }

  tableLoading(isLoading: boolean): void {
    this.tableConfig.loading = isLoading;
    this.tableChangeDectction();
  }

  getDataList(e?: NzTableQueryParams): void {
    this.tableConfig.loading = true;
    const params: SearchCommonVO<SearchParam> = {
      pageSize: this.tableConfig.pageSize!,
      pageIndex: e?.pageIndex || this.tableConfig.pageIndex!,
      filters: {
        accountId: this.searchParam.accountId,
        customerName: this.searchParam.customerName,
        paymentDD: this.searchParam.paymentDD,
        financialProductNme: this.searchParam.financialProductNme
      },
      orderBy: this.searchParam.orderBy,
      orderDir: this.searchParam.orderDir
    };

    this.dataService
      .getAccountQueryList(params)
      .pipe(
        finalize(() => {
          this.tableLoading(false);
        })
      )
      .subscribe(data => {
        const { items, total, page } = data;
        this.dataList = [...items];
        this.tableConfig.total = total!;
        this.tableConfig.pageIndex = page!;
        this.tableChangeDectction();
      });
  }

  handleSearch(params: Record<string, NzSafeAny>): void {
    this.searchParam = {
      ...params,
      orderBy: this.searchParam.orderBy,
      orderDir: this.searchParam.orderDir
    };
    this.tableConfig.pageIndex = 1;
    this.getDataList();
  }

  handleParamsChange(params: Record<string, NzSafeAny>): void {
    this.searchParam = {
      ...this.searchParam,
      ...params
    };
  }

  handleReset(): void {
    this.searchParam = {};
    this.tableConfig.pageIndex = 1;
    this.getDataList();
  }

  view(accountId: string, caseId: string | null): void {
    if (!caseId) {
      this.message.warning('无法打开详情：该账户未绑定案件');
      return;
    }
    this.router.navigate(['/default/collection-query/case-view', accountId, caseId], {
      queryParams: {
        mode: 'account-only',
        tab: 2,
        from: 'account-query'
      }
    });
  }

  exportAccounts(): void {
    const params: SearchCommonVO<SearchParam> = {
      pageSize: this.tableConfig.pageSize!,
      pageIndex: this.tableConfig.pageIndex!,
      filters: {
        accountId: this.searchParam.accountId,
        customerName: this.searchParam.customerName,
        paymentDD: this.searchParam.paymentDD,
        financialProductNme: this.searchParam.financialProductNme
      },
      orderBy: this.searchParam.orderBy,
      orderDir: this.searchParam.orderDir
    };

    this.dataService.exportAccountQueryList(params).subscribe(blob => {
      const fileName = `account-query-${new Date().getTime()}.csv`;
      const url = window.URL.createObjectURL(blob);
      const link = document.createElement('a');
      link.href = url;
      link.download = fileName;
      link.click();
      window.URL.revokeObjectURL(url);
    });
  }

  changeSort(e: SortFile): void {
    this.searchParam.orderBy = e.fileName;
    this.searchParam.orderDir = e.sortDir === 'desc' ? 'DESC' : 'ASC';
    this.tableConfig.pageIndex = 1;
    this.getDataList();
  }

  changePageSize(e: number): void {
    this.tableConfig.pageSize = e;
    this.tableConfig.pageIndex = 1;
    this.getDataList();
  }

  private loadEnums(): void {
    this.dataService.getEnumByType('productType').subscribe({
      next: data => {
        this.productTypeOptions = (data || []).map(item => ({
          label: item.value,
          value: item.id
        }));
        this.initQueryForm();
      }
    });
  }

  private initQueryForm(): void {
    this.queryFormConfig = {
      collapsible: true,
      defaultCollapsed: true,
      fields: [
        {
          field: '银行账号',
          label: '账户号',
          type: QueryFieldType.INPUT,
          placeholder: '请输入'
        },
        {
          field: 'customerName',
          label: '客户名称',
          type: QueryFieldType.INPUT,
          placeholder: '请输入'
        },
        {
          field: 'paymentDD',
          label: '还款日',
          type: QueryFieldType.SELECT,
          options: ['01','02','03','04','05','06','07','08','09','10','11','12','13','14','15','16','17','18','19','20','21','22','23','24','25','26','27','28','29','30','31'],
          placeholder: '请输入',
          isCollapsible: true
        },
        {
          field: 'financialProductNme',
          label: '金融产品',
          type: QueryFieldType.SELECT,
          options: this.productTypeOptions,
          placeholder: '请选择',
          isCollapsible: true
        }
      ]
    };
  }

  private initTable(): void {
    this.tableConfig = {
      headers: [
        {
          title: '操作',
          tdTemplate: this.operationTpl(),
          width: 80,
          fixed: true,
          fixedDir: 'left'
        },
        {
          title: '账户号',
          field: '银行账号',
          showSort: true
        },
        {
          title: '客户名称',
          field: 'customerName',
          showSort: true
        },
        {
          title: '证件号码',
          field: 'idNo'
        },
        {
          title: '逾期日期',
          field: 'overdueDate'
        },
        {
          title: '逾期天数',
          field: 'overdueDays',
          showSort: true
        },
        {
          title: '账户状态',
          field: 'accountStatus'
        },
        {
          title: '入催原因',
          field: 'inCollectionReason'
        },
        {
          title: '入催日期',
          field: 'inCollectionDate'
        },
        {
          title: '借款金额',
          field: 'borrowedAmount'
        },
        {
          title: '账单周期日',
          field: 'accountStatementCycleDate'
        },
        {
          title: '逾期本金',
          field: 'odPrincipleAmount'
        },
        {
          title: '逾期利息',
          field: 'overdueInterest'
        },
        {
          title: '逾期总金额',
          field: 'totalOdAmt',
          showSort: true
        }
      ],
      total: 0,
      showCheckbox: false,
      loading: false,
      pageSize: 10,
      pageIndex: 1
    };
  }
}
