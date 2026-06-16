import { CommonModule } from '@angular/common';
import { AfterViewInit, ChangeDetectionStrategy, ChangeDetectorRef, Component, DestroyRef, OnInit, TemplateRef, inject, viewChild } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormsModule } from '@angular/forms';
import { finalize } from 'rxjs/operators';

import { I18nService } from '@core/services/common/i18n.service';
import { SearchCommonVO } from '@core/services/types';
import { AntTableConfig } from '@shared/components/ant-table/ant-table.component';
import { DataListComponent } from '@shared/components/data-list/data-list.component';
import { QueryFormComponent } from '@shared/components/query-form/query-form.component';
import { QueryFieldType, QueryFormConfig, SelectOption } from '@shared/components/query-form/query-form.types';
import { MessageDetailModalService } from '@shared/components/message-detail-modal/message-detail-modal.service';
import { TranslatePipe } from '@shared/pipes/translate.pipe';
import { formatDateTime } from '@utils/date';
import { formatEllipsis } from '@utils/format';

import { NzButtonModule } from 'ng-zorro-antd/button';
import { NzSafeAny } from 'ng-zorro-antd/core/types';
import { NzFormModule } from 'ng-zorro-antd/form';
import { NzInputModule } from 'ng-zorro-antd/input';
import { NzMessageService } from 'ng-zorro-antd/message';
import { NzModalService } from 'ng-zorro-antd/modal';
import { NzSelectModule } from 'ng-zorro-antd/select';
import { NzTableQueryParams } from 'ng-zorro-antd/table';
import { NzTabsModule } from 'ng-zorro-antd/tabs';

import {
  MessageCreateRequest,
  MessageManagementService,
  MessageReceiveListItem,
  MessageReceiveQueryRequest,
  MessageSendListItem,
  MessageSendQueryRequest,
  MessageUserOption
} from './message-management.service';

interface ReceiveSearchParam {
  messageTitle?: string;
  senderId?: string;
  msgRead?: string;
  dateRange?: Date[] | null;
}

interface SendSearchParam {
  messageTitle?: string;
  receiverId?: string;
  dateRange?: Date[] | null;
}

@Component({
  selector: 'app-message-management',
  templateUrl: './message-management.component.html',
  styleUrls: ['./message-management.component.less'],
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [CommonModule, FormsModule, NzTabsModule, NzButtonModule, NzFormModule, NzInputModule, NzSelectModule, QueryFormComponent, DataListComponent, TranslatePipe]
})
export class MessageManagementComponent implements OnInit, AfterViewInit {
  readonly receiveOperationTpl = viewChild.required<TemplateRef<NzSafeAny>>('receiveOperationTpl');
  readonly sendOperationTpl = viewChild.required<TemplateRef<NzSafeAny>>('sendOperationTpl');
  readonly replyTpl = viewChild.required<TemplateRef<NzSafeAny>>('replyTpl');
  readonly createTpl = viewChild.required<TemplateRef<NzSafeAny>>('createTpl');

  receiveQueryFormConfig!: QueryFormConfig;
  sendQueryFormConfig!: QueryFormConfig;
  receiveTableConfig: AntTableConfig = {
    headers: [],
    total: 0,
    pageIndex: 1,
    pageSize: 10,
    showCheckbox: false,
    loading: false
  };
  sendTableConfig: AntTableConfig = {
    headers: [],
    total: 0,
    pageIndex: 1,
    pageSize: 10,
    showCheckbox: false,
    loading: false
  };

  receiveList: Array<MessageReceiveListItem & { id: number }> = [];
  sendList: Array<MessageSendListItem & { id: number }> = [];

  receiveSearchParam: ReceiveSearchParam = {};
  sendSearchParam: SendSearchParam = {};

  replyForm: { messageId: number | null; replyBody: string } = { messageId: null, replyBody: '' };
  createForm: MessageCreateRequest = { messageTitle: '', messageBody: '', receiverIds: [] };

  userOptions: MessageUserOption[] = [];
  readonly readStatusOptions: SelectOption[] = [
    { label: '未读', value: 'N' },
    { label: '已读', value: 'Y' }
  ];

  private service = inject(MessageManagementService);
  private destroyRef = inject(DestroyRef);
  private cdr = inject(ChangeDetectorRef);
  private modal = inject(NzModalService);
  private message = inject(NzMessageService);
  private i18n = inject(I18nService);
  private messageDetailModal = inject(MessageDetailModalService);

  constructor() {
    this.initQueryForms();
  }

  ngOnInit(): void {
    this.loadOptions();
  }

  ngAfterViewInit(): void {
    this.initTables();
    this.loadReceiveList({ pageIndex: 1, pageSize: 10, sort: [], filter: [] });
    this.loadSendList({ pageIndex: 1, pageSize: 10, sort: [], filter: [] });
    this.cdr.detectChanges();
  }

  handleReceiveParamsChange(params: ReceiveSearchParam): void {
    this.receiveSearchParam = { ...this.receiveSearchParam, ...params };
    this.cdr.detectChanges();
  }

  handleSendParamsChange(params: SendSearchParam): void {
    this.sendSearchParam = { ...this.sendSearchParam, ...params };
    this.cdr.detectChanges();
  }

  handleReceiveSearch(params: ReceiveSearchParam): void {
    this.receiveSearchParam = { ...this.receiveSearchParam, ...params };
    this.loadReceiveList({ pageIndex: 1, pageSize: this.receiveTableConfig.pageSize, sort: [], filter: [] });
  }

  handleSendSearch(params: SendSearchParam): void {
    this.sendSearchParam = { ...this.sendSearchParam, ...params };
    this.loadSendList({ pageIndex: 1, pageSize: this.sendTableConfig.pageSize, sort: [], filter: [] });
  }

  handleReceiveReset(): void {
    this.receiveSearchParam = {};
    this.loadReceiveList({ pageIndex: 1, pageSize: this.receiveTableConfig.pageSize, sort: [], filter: [] });
  }

  handleSendReset(): void {
    this.sendSearchParam = {};
    this.loadSendList({ pageIndex: 1, pageSize: this.sendTableConfig.pageSize, sort: [], filter: [] });
  }

  changeReceivePageSize(size: number): void {
    this.receiveTableConfig = { ...this.receiveTableConfig, pageSize: size, pageIndex: 1 };
    this.loadReceiveList({ pageIndex: 1, pageSize: size, sort: [], filter: [] });
  }

  changeSendPageSize(size: number): void {
    this.sendTableConfig = { ...this.sendTableConfig, pageSize: size, pageIndex: 1 };
    this.loadSendList({ pageIndex: 1, pageSize: size, sort: [], filter: [] });
  }

  reloadReceiveTable(): void {
    this.message.info(this.i18n.translate('刷新成功'));
    this.loadReceiveList({ pageIndex: this.receiveTableConfig.pageIndex, pageSize: this.receiveTableConfig.pageSize, sort: [], filter: [] });
  }

  reloadSendTable(): void {
    this.message.info(this.i18n.translate('刷新成功'));
    this.loadSendList({ pageIndex: this.sendTableConfig.pageIndex, pageSize: this.sendTableConfig.pageSize, sort: [], filter: [] });
  }

  viewReceive(item: MessageReceiveListItem): void {
    this.messageDetailModal.open({ messageId: item.messageId, receiveId: item.receiveId });
    item.msgRead = 'Y';
    this.cdr.detectChanges();
  }

  viewSend(item: MessageSendListItem): void {
    this.messageDetailModal.open({ messageId: item.messageId });
  }

  markRead(item: MessageReceiveListItem): void {
    this.service
      .markRead(item.receiveId)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(() => {
        item.msgRead = 'Y';
        this.cdr.detectChanges();
      });
  }

  deleteReceive(item: MessageReceiveListItem): void {
    this.modal.confirm({
      nzTitle: this.i18n.translate('确认删除收件消息？'),
      nzContent: this.i18n.translate('消息标题：{title}', { title: item.messageTitle }),
      nzOkText: this.i18n.translate('确认'),
      nzOkType: 'primary',
      nzOkDanger: true,
      nzCancelText: this.i18n.translate('取消'),
      nzOnOk: () => {
        this.service
          .deleteReceive(item.receiveId)
          .pipe(takeUntilDestroyed(this.destroyRef))
          .subscribe(() => this.loadReceiveList({ pageIndex: 1, pageSize: this.receiveTableConfig.pageSize, sort: [], filter: [] }));
      }
    });
  }

  deleteSend(item: MessageSendListItem): void {
    this.modal.confirm({
      nzTitle: this.i18n.translate('确认删除发件消息？'),
      nzContent: this.i18n.translate('消息标题：{title}', { title: item.messageTitle }),
      nzOkText: this.i18n.translate('确认'),
      nzOkType: 'primary',
      nzOkDanger: true,
      nzCancelText: this.i18n.translate('取消'),
      nzOnOk: () => {
        this.service
          .deleteSend(item.messageId)
          .pipe(takeUntilDestroyed(this.destroyRef))
          .subscribe(() => this.loadSendList({ pageIndex: 1, pageSize: this.sendTableConfig.pageSize, sort: [], filter: [] }));
      }
    });
  }

  openReply(item: MessageReceiveListItem | MessageSendListItem): void {
    this.replyForm = { messageId: item.messageId, replyBody: '' };
    this.modal.create({
      nzTitle: this.i18n.translate('回复消息'),
      nzContent: this.replyTpl(),
      nzMaskClosable: false,
      nzOnOk: () => this.submitReply()
    });
  }

  openReplyById(messageId: number): void {
    this.replyForm = { messageId, replyBody: '' };
    this.modal.create({
      nzTitle: this.i18n.translate('回复消息'),
      nzContent: this.replyTpl(),
      nzMaskClosable: false,
      nzOnOk: () => this.submitReply()
    });
  }

  openCreate(): void {
    this.createForm = { messageTitle: '', messageBody: '', receiverIds: [] };
    this.modal.create({
      nzTitle: this.i18n.translate('新建消息'),
      nzContent: this.createTpl(),
      nzMaskClosable: false,
      nzOnOk: () => this.submitCreate()
    });
  }

  private submitReply(): boolean {
    if (!this.replyForm.messageId) {
      return false;
    }
    const body = (this.replyForm.replyBody || '').trim();
    if (!body) {
      this.message.warning(this.i18n.translate('请输入回复内容'));
      return false;
    }
    this.service
      .reply({ messageId: this.replyForm.messageId, replyBody: body })
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe();
    return true;
  }

  private submitCreate(): boolean {
    const title = (this.createForm.messageTitle || '').trim();
    const body = (this.createForm.messageBody || '').trim();
    if (!title) {
      this.message.warning(this.i18n.translate('请输入消息标题'));
      return false;
    }
    if (!body) {
      this.message.warning(this.i18n.translate('请输入消息内容'));
      return false;
    }
    if (!this.createForm.receiverIds || this.createForm.receiverIds.length === 0) {
      this.message.warning(this.i18n.translate('请选择收件人'));
      return false;
    }
    this.service
      .create({ messageTitle: title, messageBody: body, receiverIds: this.createForm.receiverIds })
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(() => this.loadSendList({ pageIndex: 1, pageSize: this.sendTableConfig.pageSize, sort: [], filter: [] }));
    return true;
  }


  loadReceiveList(query: NzTableQueryParams): void {
    this.receiveTableConfig = { ...this.receiveTableConfig, loading: true };
    const filters = this.buildReceiveFilters(this.receiveSearchParam);
    const req: SearchCommonVO<MessageReceiveQueryRequest> = {
      pageSize: this.receiveTableConfig.pageSize,
      pageIndex: query.pageIndex || this.receiveTableConfig.pageIndex,
      filters
    };

    this.service
      .queryReceive(req)
      .pipe(
        finalize(() => {
          this.receiveTableConfig = { ...this.receiveTableConfig, loading: false };
          this.cdr.detectChanges();
        }),
        takeUntilDestroyed(this.destroyRef)
      )
      .subscribe(page => {
        this.receiveList = (page.list || []).map(item => ({ ...item, id: item.receiveId }));
        this.receiveTableConfig = { ...this.receiveTableConfig, total: page.total, pageIndex: page.pageIndex };
        this.cdr.detectChanges();
      });
  }

  loadSendList(query: NzTableQueryParams): void {
    this.sendTableConfig = { ...this.sendTableConfig, loading: true };
    const filters = this.buildSendFilters(this.sendSearchParam);
    const req: SearchCommonVO<MessageSendQueryRequest> = {
      pageSize: this.sendTableConfig.pageSize,
      pageIndex: query.pageIndex || this.sendTableConfig.pageIndex,
      filters
    };

    this.service
      .querySend(req)
      .pipe(
        finalize(() => {
          this.sendTableConfig = { ...this.sendTableConfig, loading: false };
          this.cdr.detectChanges();
        }),
        takeUntilDestroyed(this.destroyRef)
      )
      .subscribe(page => {
        this.sendList = (page.list || []).map(item => ({ ...item, id: item.messageId }));
        this.sendTableConfig = { ...this.sendTableConfig, total: page.total, pageIndex: page.pageIndex };
        this.cdr.detectChanges();
      });
  }

  private initQueryForms(): void {
    this.receiveQueryFormConfig = {
      collapsible: true,
      defaultCollapsed: true,
      fields: [
        { field: 'messageTitle', label: '消息标题', type: QueryFieldType.INPUT },
        { field: 'senderId', label: '发件人', type: QueryFieldType.INPUT },
        { field: 'msgRead', label: '已读状态', type: QueryFieldType.SELECT, options: this.readStatusOptions },
        { field: 'dateRange', label: '发送时间', type: QueryFieldType.DATE_RANGE, isCollapsible: true }
      ]
    };

    this.sendQueryFormConfig = {
      collapsible: true,
      defaultCollapsed: true,
      fields: [
        { field: 'messageTitle', label: '消息标题', type: QueryFieldType.INPUT },
        { field: 'receiverId', label: '收件人', type: QueryFieldType.INPUT },
        { field: 'dateRange', label: '发送时间', type: QueryFieldType.DATE_RANGE, isCollapsible: true }
      ]
    };
  }

  private initTables(): void {
    this.receiveTableConfig = {
      headers: [
        { title: '已读', field: 'msgRead', formatter: value => this.formatReadStatus(value) },
        { title: '发件人', field: 'senderId' },
        { title: '消息标题', field: 'messageTitle' },
        { title: '发送时间', field: 'createTime', formatter: value => formatDateTime(value) },
        { title: '内容', field: 'messageBody', formatter: value => formatEllipsis(value, 40) },
        { title: '操作', tdTemplate: this.receiveOperationTpl() }
      ],
      total: 0,
      pageIndex: 1,
      pageSize: 10,
      showCheckbox: false,
      loading: false
    };

    this.sendTableConfig = {
      headers: [
        { title: '消息标题', field: 'messageTitle' },
        { title: '内容', field: 'messageBody', formatter: value => formatEllipsis(value, 40) },
        { title: '发送时间', field: 'createTime', formatter: value => formatDateTime(value) },
        { title: '收件人', field: 'receiverIds' },
        { title: '操作', tdTemplate: this.sendOperationTpl() }
      ],
      total: 0,
      pageIndex: 1,
      pageSize: 10,
      showCheckbox: false,
      loading: false
    };
  }

  private loadOptions(): void {
    this.service
      .options()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(res => {
        this.userOptions = res.users || [];
        this.cdr.detectChanges();
      });
  }

  private buildReceiveFilters(params: ReceiveSearchParam): MessageReceiveQueryRequest {
    const { startDate, endDate } = this.mapDateRange(params.dateRange);
    return {
      messageTitle: params.messageTitle?.trim() || undefined,
      senderId: params.senderId?.trim() || undefined,
      msgRead: params.msgRead || undefined,
      startDate,
      endDate
    };
  }

  private buildSendFilters(params: SendSearchParam): MessageSendQueryRequest {
    const { startDate, endDate } = this.mapDateRange(params.dateRange);
    return {
      messageTitle: params.messageTitle?.trim() || undefined,
      receiverId: params.receiverId?.trim() || undefined,
      startDate,
      endDate
    };
  }

  private mapDateRange(range?: Date[] | null): { startDate?: string; endDate?: string } {
    if (!range || range.length < 2 || !range[0] || !range[1]) {
      return {};
    }
    const start = new Date(range[0]);
    const end = new Date(range[1]);
    end.setHours(23, 59, 59, 999);
    return {
      startDate: formatDateTime(start),
      endDate: formatDateTime(end)
    };
  }

  private formatReadStatus(value: NzSafeAny): string {
    const upper = String(value || '').toUpperCase();
    if (upper === 'Y') {
      return this.i18n.translate('已读');
    }
    if (upper === 'N') {
      return this.i18n.translate('未读');
    }
    return '-';
  }
}
