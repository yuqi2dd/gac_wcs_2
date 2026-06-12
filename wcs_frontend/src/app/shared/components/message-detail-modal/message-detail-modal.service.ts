import { inject, Injectable } from '@angular/core';
import { NzModalRef, NzModalService } from 'ng-zorro-antd/modal';

import { I18nService } from '@core/services/common/i18n.service';
import { MessageDetailModalComponent, MessageDetailModalData } from './message-detail-modal.component';

@Injectable({ providedIn: 'root' })
export class MessageDetailModalService {
  private modal = inject(NzModalService);
  private i18n = inject(I18nService);

  open(data: MessageDetailModalData): NzModalRef {
    return this.modal.create({
      nzTitle: this.i18n.translate('消息详情'),
      nzContent: MessageDetailModalComponent,
      nzData: data,
      nzFooter: null,
      nzMaskClosable: true,
      nzWidth: 720
    });
  }
}
