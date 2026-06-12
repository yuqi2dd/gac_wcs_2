import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { NzSafeAny } from 'ng-zorro-antd/core/types';
import { NzModalService } from 'ng-zorro-antd/modal';

import { CustomerInfoModalComponent, CustomerInfoModalData } from './customer-info-modal.component';

export interface CustomerInfoServiceData {
  caseId: string;
  taskId?: string;
}

@Injectable({
  providedIn: 'root'
})
export class CustomerInfoService {
  private modalService = inject(NzModalService);

  /**
   * 打开客户信息模态框
   */
  open(data: CustomerInfoServiceData, title: string = '客户信息'): Observable<NzSafeAny> {
    const modalData: CustomerInfoModalData = {
      caseId: data.caseId,
      taskId: data.taskId
    };

    const modalRef = this.modalService.create({
      nzTitle: title,
      nzContent: CustomerInfoModalComponent,
      nzData: modalData,
      nzFooter: null,
      nzWidth: 1300,
      nzMaskClosable: false
    });

    return modalRef.afterClose;
  }
}
