import { Component, OnInit, ChangeDetectionStrategy, inject, ChangeDetectorRef, DestroyRef, viewChild, TemplateRef, signal } from '@angular/core';
import { finalize } from 'rxjs/operators';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { AntTableConfig } from '@app/shared/components/ant-table/ant-table.component';
import { NzSafeAny } from 'ng-zorro-antd/core/types';
import { SearchCommonVO } from '@core/services/types';
import { NzTableQueryParams } from 'ng-zorro-antd/table';
import { NzMessageService } from 'ng-zorro-antd/message';
import { I18nService } from '@app/core/services/common/i18n.service';
import { DataListComponent } from '@app/shared/components/data-list/data-list.component';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { NzButtonModule } from 'ng-zorro-antd/button';
import { QueryFormComponent } from '@app/shared/components/query-form/query-form.component';
import { TranslatePipe } from '@app/shared/pipes/translate.pipe';
import { QueryFormConfig, QueryFieldType} from '@app/shared/components/query-form/query-form.types';
import { FormModalService } from '@app/shared/components/form-modal/form-modal.service';
import { NzModalService } from 'ng-zorro-antd/modal';
import { PageControl, WaiveOff, WaiveOffService } from './waive-off-approval.service';
import { getWaiveOffApprovalAddFormConfig, getWaiveOffApprovalEditFormConfig, getWaiveOffApprovalViewFormConfig } from './waive-off-approval-form.config';
// import { getOutboundPhoneAddFormConfig, getOutboundPhoneEditFormConfig, getOutboundPhoneViewFormConfig } from './outbound-phone-form.config';


@Component({
  selector: 'app-waive-off-approval',
  templateUrl: './waive-off-approval.component.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [
    CommonModule,
    FormsModule,
    NzButtonModule,
    DataListComponent,
    TranslatePipe,
  ]
})

export class WaiveOffApprovalComponent implements OnInit {
    readonly operationTpl = viewChild.required<TemplateRef<NzSafeAny>>('operationTpl');
    // readonly dateTpl = viewChild.required<TemplateRef<any>>('dateCell');
    tableConfig!: AntTableConfig;
    dataList: Array<WaiveOff> = [];
    queryFormConfig!: QueryFormConfig;
    caseStage: Array<NzSafeAny> = [];
    feeWaiveUserType: Array<NzSafeAny> = [];
    positionType: Array<NzSafeAny> = [];
    private waiveOffService = inject(WaiveOffService);
    private destroyRef = inject(DestroyRef);
    private cdr = inject(ChangeDetectorRef);
    private message = inject(NzMessageService);
    private i18n = inject(I18nService);
    private formModalService = inject(FormModalService);
    private modalSrv = inject(NzModalService);
    ngOnInit(): void {
      this.initTable();
      this.getWaiveOffs();
    }

    private initTable(): void {
      this.tableConfig = {
        headers: [
          { title: '催收阶段', field: 'caseTypeId' },
          { title: '用户类型', field: 'userType' },
          { title: '岗位', field: 'positionId' },
          { title: '减免上限', field: 'maxWaiveAmt'},
          { title: '是否有效', field: 'isvalid'},
          { title: '操作', tdTemplate: this.operationTpl() }
        ],
        total: 0,
        pageIndex: 1,
        pageSize: 10,
        showCheckbox: false,
        loading: false
      };
    }

    public getWaiveOffs(query?: NzTableQueryParams): void{
      this.tableConfig = { ...this.tableConfig, loading: true };
      const req: PageControl = {
        size: this.tableConfig.pageSize,
        page: query?.pageIndex || this.tableConfig.pageIndex,
        // filters: this.searchParam
      };
      this.waiveOffService.getWaiveOff(req)
      .pipe(
          finalize(() => {
          this.tableConfig = { ...this.tableConfig, loading: false };
          this.cdr.detectChanges();
        }),
        takeUntilDestroyed(this.destroyRef)
      )
      .subscribe(waiveOff => {
          this.dataList = (waiveOff.pager.items|| []);
          this.tableConfig = { ...this.tableConfig, total: waiveOff.pager.total, pageIndex: waiveOff.pager.page };
          this.cdr.detectChanges();
      })
  }

    changePageSize(size: number): void {
      this.tableConfig = { ...this.tableConfig, pageSize: size, pageIndex: 1 };
      this.getWaiveOffs({ pageIndex: 1, pageSize: size, sort: [], filter: [] });
   }

    reloadTable(): void {
      this.message.info(this.i18n.translate('刷新成功'));
      this.getWaiveOffs({ pageIndex: this.tableConfig.pageIndex, pageSize: this.tableConfig.pageSize, sort: [], filter: [] });
    }

    add(): void {
      this.waiveOffService
      .preAdd()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe((preAdd) => {
        this.caseStage = [];
        this.feeWaiveUserType = [];
        this.positionType = [];
        preAdd.caseStage.forEach(element => {
          this.caseStage.push({label:element.id, value: element.value});
        });
        preAdd.feeWaiveUserType.forEach(element => {
          this.feeWaiveUserType.push({label:element.id, value: element.value});
        });
        preAdd.positionType.forEach(element => {
          this.positionType.push({label:element.id, value: element.value});
        });
          const config = getWaiveOffApprovalAddFormConfig(this.caseStage, this.feeWaiveUserType, this.positionType);
          this.formModalService
          .openAdd(config)
          .pipe(takeUntilDestroyed(this.destroyRef))
          .subscribe(formValue => {
            if (!formValue) {
              return;
            }
            this.waiveOffService
              .create(formValue)
              .pipe(takeUntilDestroyed(this.destroyRef))
              .subscribe(() => this.getWaiveOffs({ pageIndex: 1, pageSize: this.tableConfig.pageSize, sort: [], filter: [] }));
          });
      })
    }

    view(seq: string): void {
      this.waiveOffService
        .getDetail(seq)
        .pipe(takeUntilDestroyed(this.destroyRef))
        .subscribe(detail => {
          const cfg = getWaiveOffApprovalViewFormConfig();
          cfg.initialData = { ...detail } as Record<string, NzSafeAny>;
          this.formModalService.open(cfg).subscribe();
        });
    }

    edit(seq: string): void {
      this.waiveOffService
      .preUpdate(seq)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(detail => {
        this.caseStage = [];
        this.feeWaiveUserType = [];
        this.positionType = [];
        detail.caseStage.forEach(element => {
          this.caseStage.push({label:element.id, value: element.value});
        });
        detail.feeWaiveUserType.forEach(element => {
          this.feeWaiveUserType.push({label:element.id, value: element.value});
        });
        detail.positionType.forEach(element => {
          this.positionType.push({label:element.id, value: element.value});
        });
        const config = getWaiveOffApprovalEditFormConfig(this.caseStage, this.feeWaiveUserType, this.positionType);
        const initialData: Record<string, NzSafeAny> = { ...detail.record };
        this.formModalService
          .openEdit(config, initialData)
          .pipe(takeUntilDestroyed(this.destroyRef))
          .subscribe(formValue => {
            if (!formValue) {
              return;
            }
            this.waiveOffService
              .update(formValue)
              .pipe(takeUntilDestroyed(this.destroyRef))
              .subscribe(() => this.getWaiveOffs({ pageIndex: this.tableConfig.pageIndex, pageSize: this.tableConfig.pageSize, sort: [], filter: [] }));
          });
      });
    }

    delete(seq: string): void {
        this.modalSrv.confirm({
        nzTitle: this.i18n.translate('确认删除'),
        nzContent: this.i18n.translate('确认删除费用减免配置 {seq} 吗？', { seq }),
        nzOkText: this.i18n.translate('确认'),
        nzOkType: 'primary',
        nzOkDanger: true,
        nzCancelText: this.i18n.translate('取消'),
        nzOnOk: () => {
          this.waiveOffService
            .delete(seq)
            .pipe(takeUntilDestroyed(this.destroyRef))
            .subscribe(() => this.getWaiveOffs({ pageIndex: 1, pageSize: this.tableConfig.pageSize, sort: [], filter: [] }));
        }
      });
    }
}
