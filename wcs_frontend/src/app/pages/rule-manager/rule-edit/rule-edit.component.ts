import { Component, OnInit, ChangeDetectionStrategy, TemplateRef, ChangeDetectorRef, inject, viewChild, AfterViewInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { finalize } from 'rxjs/operators';

import { UserInfoStoreService } from '@app/core/services/store/common-store/userInfo-store.service';
import { TranslatePipe } from '@app/shared/pipes/translate.pipe';
import { I18nService } from '@core/services/common/i18n.service';
import { AntTableComponent } from '@shared/components/ant-table/ant-table.component';
import { CardTableWrapComponent } from '@shared/components/card-table-wrap/card-table-wrap.component';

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
import { NzMessageService } from 'ng-zorro-antd/message';
import { NzTableQueryParams } from 'ng-zorro-antd/table';

import { ruleEditConfig } from './rule-edit.config';
import { RulesEditService, rulesItem } from './rule-edit.service';

@Component({
  selector: 'app-rule-edit',
  templateUrl: './rule-edit.component.html',
  standalone: true,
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
    NzDatePickerModule
  ]
})
export class RuleEditComponent implements OnInit, AfterViewInit {
  readonly operationTpl = viewChild.required<TemplateRef<NzSafeAny>>('operationTpl');
  ruleEditConfig = ruleEditConfig;
  dataList = [] as rulesItem[];

  private message = inject(NzMessageService);
  private router = inject(Router);
  private cdr = inject(ChangeDetectorRef);
  private rulesEditService = inject(RulesEditService);
  private userInfoService = inject(UserInfoStoreService);
  private i18nService = inject(I18nService);

  public getCurrentUserId(): string | number {
    return this.userInfoService.$userInfo()?.userId;
  }

  public getCurrentPositionId(): string {
    return this.userInfoService.$userInfo()?.positionId;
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
    this.ruleEditConfig.loading = isLoading;
    this.tableChangeDectction();
  }

  ngOnInit(): void {
    this.getDataList();
  }

  ngAfterViewInit(): void {
    const operationColumn = this.ruleEditConfig.headers.find(f => f.field === 'operationTpl');
    if (operationColumn) {
      operationColumn.tdTemplate = this.operationTpl();
      this.cdr.detectChanges();
    }
  }

  getDataList(e?: NzTableQueryParams): void {
    this.tableLoading(true);
    const userId = this.getCurrentUserId();
    const positionId = this.getCurrentPositionId();
    this.rulesEditService
      .getRuleEditList(userId, positionId)
      .pipe(
        finalize(() => {
          this.tableLoading(false);
        })
      )
      .subscribe({
        next: data => {
          const processedData = (data.rules || []).map(item => {
            return {
              ...item
            };
          });
          this.dataList = processedData;
          this.cdr.detectChanges();
        },
        error: err => {
          this.message.error(this.i18nService.translate('规则集信息加载失败'));
          this.dataList = [];
          this.cdr.detectChanges();
        }
      });
  }

  edit(data: rulesItem): void {
    const ruleType = data.seq;
    const ruleKey = data.curRuleSetSeq;
    if (!ruleType) {
      console.error('无法导航：ruleType 为空！', data);
      this.message.error(this.i18nService.translate('规则集信息加载失败'));
      return;
    }
    this.router.navigate([`/default/rule-manager/rule-edit-detail`], {
      queryParams: {
        ruleType: ruleType,
        ruleKey: ruleKey
      }
    });
  }

  history(data: rulesItem): void {
    const ruleType = data.seq;
    const ruleKey = data.ruleSetName;
    if (!ruleType) {
      console.error('无法导航：ruleType 为空！', data);
      this.message.error(this.i18nService.translate('规则集信息加载失败'));
      return;
    }
    this.router.navigate([`/default/rule-manager/rule-edit-history`], {
      queryParams: {
        ruleType: ruleType,
        ruleKey: ruleKey
      }
    });
  }
}
