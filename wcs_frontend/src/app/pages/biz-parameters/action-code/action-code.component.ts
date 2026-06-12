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
import { ActionCode, ActionCodeService, PageControl } from './action-code.service';
import { getActionCodeAddFormConfig, getActionCodeEditFormConfig, getActionCodeViewFormConfig } from './action-code-form.config';

@Component({
  selector: 'app-action-code',
  templateUrl: './action-code.component.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [
    CommonModule,
    FormsModule,
    NzButtonModule,
    DataListComponent,
    TranslatePipe,
  ]
})

export class ActionCodeComponent implements OnInit {
    readonly operationTpl = viewChild.required<TemplateRef<NzSafeAny>>('operationTpl');
    readonly dateTpl = viewChild.required<TemplateRef<any>>('dateCell');
    tableConfig!: AntTableConfig;
    dataList: Array<ActionCode> = [];
    // searchParam: Partial<Pick<AgentPhone, 'phoneNo' | 'updateUserId'>> = {};
    queryFormConfig!: QueryFormConfig;
    private actionCodeService = inject(ActionCodeService);
    private destroyRef = inject(DestroyRef);
    private cdr = inject(ChangeDetectorRef);
    private message = inject(NzMessageService);
    private i18n = inject(I18nService);
    private formModalService = inject(FormModalService);
    private modalSrv = inject(NzModalService);
      ngOnInit(): void {
        this.initTable();
        // this.getActionCodes();
      }
      private initTable(): void {
      this.tableConfig = {
        headers: [
          { title: '行动代码ID', field: 'collectionCodeId' },
          { title: '行动代码名称', field: 'collectionCodeName' },
          { title: '行动代码注释', field: 'collectionCodeComment' },
          { title: '行动代码分值', field: 'score'},
          { title: '是否可联系', field: 'isContactable'},
          { title: '是否有效', field: 'isEffectable'},
          { title: '是否具有承诺金额属性', field: 'isPtpAmount'},
          { title: '是否统计工作量', field: 'isStatble'},
          { title: '每日一次联系', field: 'oneContactPerDay'},
          { title: '重排时间单位', field: 'timeUnit'},
          { title: '约会天数', field: 'appointmentDay'},
          { title: '更新人员', field: 'modifyUser'},
          { title: '更新时间', field: 'modifyDatetime', tdTemplate: this.dateTpl()},
          { title: '操作', tdTemplate: this.operationTpl(), width:180 }
        ],
        total: 0,
        pageIndex: 1,
        pageSize: 10,
        showCheckbox: false,
        loading: false
      };
    }

  public getActionCodes(query?: NzTableQueryParams): void{
      this.tableConfig = { ...this.tableConfig, loading: true };
      const req: PageControl = {
      size: this.tableConfig.pageSize,
      page: query?.pageIndex || this.tableConfig.pageIndex,
      // filters: this.searchParam
    };
    this.actionCodeService.getActionCode(req)
    .pipe(
      finalize(() => {
        this.tableConfig = { ...this.tableConfig, loading: false };
        this.cdr.detectChanges();
      }),
      takeUntilDestroyed(this.destroyRef)
    )
    .subscribe(actionCode => {
        this.dataList = (actionCode.pager.items|| []);
        this.tableConfig = { ...this.tableConfig, total: actionCode.pager.total, pageIndex: actionCode.pager.page };
        this.cdr.detectChanges();
    })

  }
    changePageSize(size: number): void {
      this.tableConfig = { ...this.tableConfig, pageSize: size, pageIndex: 1 };
      this.getActionCodes({ pageIndex: 1, pageSize: size, sort: [], filter: [] });
   }

    reloadTable(): void {
      this.message.info(this.i18n.translate('刷新成功'));
      this.getActionCodes({ pageIndex: this.tableConfig.pageIndex, pageSize: this.tableConfig.pageSize, sort: [], filter: [] });
    }

    add(): void {
      this.actionCodeService
            .preAdd()
            .pipe(takeUntilDestroyed(this.destroyRef))
            .subscribe((preAdd) => {
                const config = getActionCodeAddFormConfig();
                this.formModalService
                  .openAdd(config)
                  .pipe(takeUntilDestroyed(this.destroyRef))
                  .subscribe(formValue => {
                    if (!formValue) {
                      return;
                    }
                    this.actionCodeService
                      .create(formValue)
                      .pipe(takeUntilDestroyed(this.destroyRef))
                      .subscribe(() => this.getActionCodes({ pageIndex: 1, pageSize: this.tableConfig.pageSize, sort: [], filter: [] }));
                  });
            })
    }

    view(sapId: string): void {
      this.actionCodeService
        .getDetail(sapId)
        .pipe(takeUntilDestroyed(this.destroyRef))
        .subscribe(detail => {
          const cfg = getActionCodeViewFormConfig();
          cfg.initialData = { ...detail } as Record<string, NzSafeAny>;
          this.formModalService.open(cfg).subscribe();
        });
    }

    edit(collectionCodeId: string): void {
      this.actionCodeService
              .preUpdate(collectionCodeId)
              .pipe(takeUntilDestroyed(this.destroyRef))
              .subscribe(detail => {
                const config = getActionCodeEditFormConfig();
                const initialData: Record<string, NzSafeAny> = { ...detail.record };
                this.formModalService
                  .openEdit(config, initialData)
                  .pipe(takeUntilDestroyed(this.destroyRef))
                  .subscribe(formValue => {
                    if (!formValue) {
                      return;
                    }
                    this.actionCodeService
                      .update(formValue)
                      .pipe(takeUntilDestroyed(this.destroyRef))
                      .subscribe(() => this.getActionCodes({ pageIndex: this.tableConfig.pageIndex, pageSize: this.tableConfig.pageSize, sort: [], filter: [] }));
                  });
              });
    }

    delete(collectionCodeId: string): void {
        this.modalSrv.confirm({
        nzTitle: this.i18n.translate('确认删除'),
        nzContent: this.i18n.translate('确认删除行动代码 {collectionCodeId} 吗？', { collectionCodeId }),
        nzOkText: this.i18n.translate('确认'),
        nzOkType: 'primary',
        nzOkDanger: true,
        nzCancelText: this.i18n.translate('取消'),
        nzOnOk: () => {
          this.actionCodeService
            .delete(collectionCodeId)
            .pipe(takeUntilDestroyed(this.destroyRef))
            .subscribe(() => this.getActionCodes({ pageIndex: 1, pageSize: this.tableConfig.pageSize, sort: [], filter: [] }));
        }
      });
    }
}
