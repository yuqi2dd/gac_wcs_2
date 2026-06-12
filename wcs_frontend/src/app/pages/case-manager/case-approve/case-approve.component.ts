import { Component, OnInit, ChangeDetectionStrategy, TemplateRef, ChangeDetectorRef, inject, viewChild } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { finalize } from 'rxjs/operators';

import { CaseApproveService, CaseApproveData, CaseApproveListApiResponse } from '@app/pages/case-manager/case-approve/case-approve.service';
import { TranslatePipe } from '@app/shared/pipes/translate.pipe';
import { formatDate } from '@app/utils/date';
import { I18nService } from '@core/services/common/i18n.service';
import { AntTableConfig, AntTableComponent } from '@shared/components/ant-table/ant-table.component';
import { CardTableWrapComponent } from '@shared/components/card-table-wrap/card-table-wrap.component';
import { UserInfoStoreService } from '@store/common-store/userInfo-store.service';

import { NzBadgeModule } from 'ng-zorro-antd/badge';
import { NzButtonModule } from 'ng-zorro-antd/button';
import { NzCardModule } from 'ng-zorro-antd/card';
import { NzSafeAny } from 'ng-zorro-antd/core/types';
import { NzWaveModule } from 'ng-zorro-antd/core/wave';
import { NzDatePickerModule } from 'ng-zorro-antd/date-picker';
import { NzFormModule } from 'ng-zorro-antd/form';
import { NzGridModule } from 'ng-zorro-antd/grid';
import { NzIconModule } from 'ng-zorro-antd/icon';
import { NzInputModule } from 'ng-zorro-antd/input';
import { NzInputNumberModule } from 'ng-zorro-antd/input-number';
import { NzMessageService } from 'ng-zorro-antd/message';
import { NzSelectModule } from 'ng-zorro-antd/select';
import { NzTableQueryParams } from 'ng-zorro-antd/table';

interface SearchParam {
  userId: string | number;
  positionId: string;
  pageSize: number;
  pageNo: number;
}

@Component({
  selector: 'app-case-approve',
  templateUrl: './case-approve.component.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [
    NzCardModule,
    FormsModule,
    TranslatePipe,
    NzFormModule,
    NzGridModule,
    NzInputModule,
    NzButtonModule,
    NzWaveModule,
    NzIconModule,
    CardTableWrapComponent,
    AntTableComponent,
    NzBadgeModule,
    NzSelectModule,
    NzDatePickerModule,
    NzInputNumberModule
  ]
})
export class CaseApproveComponent implements OnInit {
  searchParam: Partial<SearchParam> = {};
  readonly statusTpl = viewChild.required<TemplateRef<NzSafeAny>>('statusTpl');
  readonly operationTpl = viewChild.required<TemplateRef<NzSafeAny>>('operationTpl');
  isCollapse = true;
  tableConfig!: AntTableConfig;

  checkedCashArray: CaseApproveData[] = [];
  dataList: CaseApproveData[] = [];
  procDefMap: CaseApproveListApiResponse['procDefMap'] = {};

  private message = inject(NzMessageService);
  private router = inject(Router);
  private cdr = inject(ChangeDetectorRef);
  private dataService = inject(CaseApproveService);
  private userInfoService = inject(UserInfoStoreService);
  private i18nService = inject(I18nService);

  public getCurrentUserId(): string | number {
    return this.userInfoService.$userInfo()?.userId;
  }

  public getCurrentPositionId(): string {
    return this.userInfoService.$userInfo()?.positionId;
  }

  // 最左侧复选框选中触发
  selectedChecked(e: NzSafeAny): void {
    this.checkedCashArray = [...e];
  }

  reloadTable(): void {
    this.message.info('已经刷新了');
    this.getDataList();
  }

  // 触发表格变更检测
  tableChangeDectction(): void {
    // 改变引用触发变更检测。
    this.dataList = [...this.dataList];
    this.cdr.detectChanges();
  }

  tableLoading(isLoading: boolean): void {
    this.tableConfig.loading = isLoading;
    this.tableChangeDectction();
  }

  getDataList(e?: NzTableQueryParams): void {
    this.tableConfig.loading = true;
    const pageNo = e?.pageIndex || this.tableConfig.pageIndex;
    const pageSize = e?.pageSize || this.tableConfig.pageSize;
    this.dataService
      .getCaseApproveList(pageNo, pageSize)
      .pipe(
        finalize(() => {
          this.tableLoading(false);
        })
      )
      .subscribe({
        next: (data: CaseApproveListApiResponse) => {
          const taskList = data?.taskList || ({ items: [], total: 0, page: 1, size: this.tableConfig.pageSize, pages: 0, first: true, last: true } as CaseApproveListApiResponse['taskList']);
          this.dataList = (taskList.items || []).map(item => this.normalizeCaseApproveItem(item as NzSafeAny));
          this.procDefMap = data?.procDefMap || ((data as NzSafeAny)?.taskList?.procDefMap ?? {});
          this.tableConfig.total = taskList.total!;
          this.tableConfig.pageIndex = taskList.page!;
          this.tableChangeDectction();
        }
      });
  }

  /*重置*/
  resetForm(): void {
    this.searchParam = {};
    this.getDataList();
  }

  /*展开*/
  toggleCollapse(): void {
    this.isCollapse = !this.isCollapse;
  }

  /*查看*/
  handle(item: CaseApproveData): void {
    const procInstId = item.proc_inst_id || (item as NzSafeAny).procInstId;
    const caseId = item.case_id || (item as NzSafeAny).caseId;
    const procDefKey = item.proc_def_key || (item as NzSafeAny).procDefKey;
    const approveRoute = this.getApproveRouteByProcDefKey(procDefKey);

    if (!procInstId || !approveRoute) {
      console.error('无法导航：proc_inst_id 为空！', item);
      this.message.error(this.i18nService.translate('减免审批信息加载失败'));
      return;
    }
    this.router.navigate([`/default/case-manager/case-approve/${approveRoute}`], {
      queryParams: {
        procInstId: procInstId,
        caseId: caseId
      }
    });
  }

  private getApproveRouteByProcDefKey(procDefKey?: string | null): string | null {
    if (!procDefKey) {
      return null;
    }
    const routeMap: Record<string, string> = {
      WAIVEOFF_FEE: 'waiveoff-approve',
      AGENT_RATE: 'agentRate-approve',
      DELAY_CASE: 'delayCase-approve',
      STAGE_TRAN: 'stageTransfer-approve',
      TRANSMIT_CASE: 'transmitCase-approve',
      WAIVEOFF_OVDUE: 'rentalOverInst-approve',
      WAIVEOFF_RENT: 'rentalInst-approve',
      WAIVE_BATCH: 'batchwaive-approve'
    };
    return routeMap[procDefKey] ?? null;
  }

  private normalizeCaseApproveItem(item: NzSafeAny): CaseApproveData {
    return {
      proc_inst_id: item.proc_inst_id ?? item.procInstId ?? '',
      proc_def_key: item.proc_def_key ?? item.procDefKey ?? null,
      curr_node_def_key: item.curr_node_def_key ?? item.currNodeDefKey ?? null,
      title: item.title ?? null,
      case_id: item.case_id ?? item.caseId ?? null,
      account_id: item.account_id ?? item.accountId ?? null,
      current_user_id: item.current_user_id ?? item.currentUserId ?? null,
      status: item.status ?? null,
      create_date: item.create_date ?? item.createDate ?? null,
      apply_man: item.apply_man ?? item.applyMan ?? null,
      last_approve_date: item.last_approve_date ?? item.lastApproveDate ?? null,
      current_position: item.current_position ?? item.currentPosition ?? null,
      memo: item.memo ?? null,
      institute: item.institute ?? null,
      user_name_cn: item.user_name_cn ?? item.userNameCn ?? null
    };
  }

  // 修改一页几条
  changePageSize(e: number): void {
    this.tableConfig.pageSize = e;
  }

  /**
   * 获取状态显示文本
   * @param status 状态码
   */
  getStatusText(status?: string | null): string {
    switch (status) {
      case '0':
        return this.i18nService.translate('审批中');
      case '1':
        return this.i18nService.translate('审批通过');
      case '2':
        return this.i18nService.translate('审批拒绝');
      case '3':
        return this.i18nService.translate('审批取消');
      default:
        return '-';
    }
  }
  /**
   * 获取操作列显示文本 (Handle/View)
   * @param status 状态码
   */
  getOperationText(status?: string | null): string {
    if (status === '0') {
      return this.i18nService.translate('处理');
    } else {
      return this.i18nService.translate('查看');
    }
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
          title: '标题',
          field: 'title',
          showSort: false
        },
        {
          title: '申请人',
          field: 'apply_man',
          showSort: false
        },
        {
          title: '备注',
          field: 'memo',
          showSort: false
        },
        {
          title: '创建日期',
          field: 'create_date',
          showSort: false,
          formatter: value => formatDate(value, 'yyyy-MM-dd')
        },
        {
          title: '最后提交日期',
          field: 'last_approve_date',
          showSort: false,
          formatter: value => formatDate(value, 'yyyy-MM-dd')
        },
        {
          title: '状态',
          tdTemplate: this.statusTpl()
        }
      ],
      total: 0,
      showCheckbox: false,
      loading: false,
      pageSize: 10,
      pageIndex: 1,
      showPagination: true
    };
  }

  ngOnInit(): void {
    this.initTable();
    this.getDataList();
  }
}
