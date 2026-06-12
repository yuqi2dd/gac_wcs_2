import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { I18nService } from '@core/services/common/i18n.service';

import { NzSafeAny } from 'ng-zorro-antd/core/types';
import { NzModalService, NzModalRef } from 'ng-zorro-antd/modal';

import { FormModalComponent } from './form-modal.component';
import { FormModalConfig, FormModalData } from './form-modal.types';

/**
 * 表单模态框服务
 * 提供便捷的方法打开表单模态框
 */
@Injectable({
  providedIn: 'root'
})
export class FormModalService {
  private modalService = inject(NzModalService);
  private i18nService = inject(I18nService);
  private lastModalRef: NzModalRef | null = null;

  /**
   * 打开表单模态框
   * @param config 表单配置
   * @param additionalData 额外数据（如 accountId, caseId 等）
   * @returns Observable，在模态框关闭时触发
   */
  open(config: FormModalConfig, additionalData?: Partial<FormModalData>): Observable<NzSafeAny> {
    const modalData: FormModalData = {
      config,
      ...additionalData
    };

    const modalRef: NzModalRef = this.modalService.create({
      nzTitle: this.i18nService.translate(config.title),
      nzContent: FormModalComponent,
      nzData: modalData,
      nzFooter: null,
      nzWidth: config.width ?? 600,
      nzMaskClosable: false
    });

    this.lastModalRef = modalRef;
    return modalRef.afterClose;
  }

  /**
   * 打开添加表单模态框
   * @param config 表单配置（会自动设置 isEditMode 为 false）
   * @param additionalData 额外数据
   */
  openAdd(config: Omit<FormModalConfig, 'isEditMode'>, additionalData?: Partial<FormModalData>): Observable<NzSafeAny> {
    return this.open({ ...config, isEditMode: false }, additionalData);
  }

  /**
   * 打开编辑表单模态框
   * @param config 表单配置（会自动设置 isEditMode 为 true）
   * @param initialData 要编辑的初始数据
   * @param additionalData 额外数据
   */
  openEdit(config: Omit<FormModalConfig, 'isEditMode' | 'initialData'>, initialData: Record<string, NzSafeAny>, additionalData?: Partial<FormModalData>): Observable<NzSafeAny> {
    return this.open({ ...config, isEditMode: true, initialData }, additionalData);
  }

  /**
   * 获取最后一个打开的模态框实例
   */
  getLastModalInstance(): NzModalRef | null {
    return this.lastModalRef;
  }
}
