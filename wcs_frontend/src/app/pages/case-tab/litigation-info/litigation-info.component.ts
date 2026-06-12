import { Component, input, signal, effect, inject, ChangeDetectionStrategy } from '@angular/core';

import { TranslatePipe } from '@shared/pipes/translate.pipe';

import { NzCardModule } from 'ng-zorro-antd/card';
import { NzDescriptionsModule } from 'ng-zorro-antd/descriptions';
import { NzTableModule } from 'ng-zorro-antd/table';

import {
  LitigationInfoService,
  Advocate,
  ArbitrationFst,
  ArbitrationSec,
  ArbitrationRetrial,
  ArbitramentResult,
  PropertyProtect,
  CaseExecute,
  PaymentStatus,
  OperatorInfo,
  FeeItem,
  EstimateItem,
  CourtItem
} from './litigation-info.service';

// 用于视图绑定的数据模型，与后端原始模型解耦
export interface CustomerInfoViewModel {
  customerName: string;
  accountId: string;
  lawsuitSn: string;
  customerIdNbr: string;
  lawStep: string;
  province: string;
  outsourcingDate: string;
  packageItem: string;
}

@Component({
  selector: 'app-litigation-info',
  templateUrl: './litigation-info.component.html',
  styleUrls: ['./litigation-info.component.less'],
  changeDetection: ChangeDetectionStrategy.OnPush,
  standalone: true,
  imports: [NzCardModule, NzDescriptionsModule, NzTableModule, TranslatePipe]
})
export class LitigationInfoComponent {
  private litigationInfoService = inject(LitigationInfoService);

  caseId = input<string>('');
  taskId = input<string>('');
  accountId = input<string>('');

  // 各部分信息
  customerInfo = signal<CustomerInfoViewModel>({} as CustomerInfoViewModel);
  advocate = signal<Advocate>({} as Advocate);
  arbitrationFst = signal<ArbitrationFst>({} as ArbitrationFst);
  arbitrationSec = signal<ArbitrationSec>({} as ArbitrationSec);
  arbitrationRetrial = signal<ArbitrationRetrial>({} as ArbitrationRetrial);
  arbitramentResult = signal<ArbitramentResult>({} as ArbitramentResult);
  propertyProtect = signal<PropertyProtect>({} as PropertyProtect);
  caseExecute = signal<CaseExecute>({} as CaseExecute);
  paymentStatus = signal<PaymentStatus>({} as PaymentStatus);
  operatorInfo = signal<OperatorInfo>({} as OperatorInfo);
  feeList = signal<FeeItem[]>([]);
  estimateList = signal<EstimateItem[]>([]);
  courtList = signal<CourtItem[]>([]);

  constructor() {
    effect(() => {
      const caseId = this.caseId();
      const taskId = this.taskId();
      // if (caseId && taskId) {
      this.loadLitigationInfo(caseId, taskId);
      // }
    });
  }

  private loadLitigationInfo(caseId: string, taskId: string): void {
    this.litigationInfoService.getLitigationInfo(caseId, taskId).subscribe({
      next: data => {
        if (data) {
          // --- 数据转换和绑定 ---
          const customerMap = data.CustomerMap;
          this.customerInfo.set({
            customerName: customerMap.BPMAIN_BUS_PARTNER_NME,
            accountId: customerMap.CMCASESUM_ACCOUNT_ID,
            lawsuitSn: customerMap.PMLITDE_LAWSUIT_SN,
            customerIdNbr: customerMap.BPMAIN_BUS_PARTNER_NBR,
            lawStep: customerMap.PMLIIDE_LAW_STEP,
            province: data.regionName, // 从外层获取
            outsourcingDate: customerMap.PMOUTCASE_PLAC_DATE,
            packageItem: customerMap.PMLITDE_OUTSOURCING
          });

          // lawsuit 可能为 null，需要安全处理
          const lawsuitData = data.lawsuit;
          this.advocate.set(lawsuitData?.advocate || ({} as Advocate));
          this.arbitrationFst.set(lawsuitData?.arbitrationFst || ({} as ArbitrationFst));
          this.arbitrationSec.set(lawsuitData?.arbitrationSec || ({} as ArbitrationSec));
          this.arbitrationRetrial.set(lawsuitData?.arbitrationRetrial || ({} as ArbitrationRetrial));
          this.arbitramentResult.set(lawsuitData?.arbitramentResult || ({} as ArbitramentResult));
          this.propertyProtect.set(lawsuitData?.propertyProtect || ({} as PropertyProtect));
          this.caseExecute.set(lawsuitData?.caseExecute || ({} as CaseExecute));
          this.paymentStatus.set(lawsuitData?.paymentStatus || ({} as PaymentStatus));
          this.operatorInfo.set(lawsuitData?.operatorInfo || ({} as OperatorInfo));
          this.feeList.set(lawsuitData?.feeList || []);
          this.estimateList.set(lawsuitData?.estimateList || []);
          this.courtList.set(lawsuitData?.courtList || []);
        }
      },
      error: (error: any) => {
        console.error('加载诉讼信息失败:', error);
        // 在出错时也应该重置所有数据
        this.customerInfo.set({} as CustomerInfoViewModel);
        this.advocate.set({} as Advocate);
        this.arbitrationFst.set({} as ArbitrationFst);
        this.arbitrationSec.set({} as ArbitrationSec);
        this.arbitrationRetrial.set({} as ArbitrationRetrial);
        this.arbitramentResult.set({} as ArbitramentResult);
        this.propertyProtect.set({} as PropertyProtect);
        this.caseExecute.set({} as CaseExecute);
        this.paymentStatus.set({} as PaymentStatus);
        this.operatorInfo.set({} as OperatorInfo);
        this.feeList.set([]);
        this.estimateList.set([]);
        this.courtList.set([]);
      }
    });
  }

  getPropertyProtectTypeText(type: number): string {
    if (type === 1) return 'litigationInfo.propertyProtect.ppLitPre';
    if (type === 2) return 'litigationInfo.propertyProtect.ppLitDoing'; // 假设 2 对应 ppLitDoing
    return '-';
  }

  getYesNoText(value: string): string {
    if (value === 'Y') return '是';
    if (value === 'N') return '否';
    return '-';
  }
}
