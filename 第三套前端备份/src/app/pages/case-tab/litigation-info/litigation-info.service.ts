import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { BaseHttpService } from '@services/base-http.service';

// (保留) 详细的诉讼信息表单的接口定义
export interface Advocate {
  advocateTime: string;
  advocateResultTime: string;
  collDocTime: string;
  fee2MyAccountTime: string;
  fee2SystemTime: string;
  advocateResult: string;
}

export interface ArbitrationFst {
  appointArbitration: string;
  caseNbrFst: string;
  docs2CourtTime: string;
  arbitrationMoney: string;
  arbitrationPrincipal: string;
  arbitrationInterest: string;
  arbitrationPenalty: string;
  arbitrationFee: string;
  caseDataTime: string;
  caseAcceptedTime: string;
  courtOpentimeFst: string;
  courtOpenAddressFst: string;
  courtOpentimeFst2: string;
  courtOpenAddressFst2: string;
  judgmentTime: string;
  adjustTime: string;
  otherArbitrationTime: string;
  judgmentResult: string;
  adjustResult: string;
  otherArbitrationResult: string;
  adjustFinalPaymentTime: string;
  adjustFirstPaymentTime: string;
  fileEffectTime: string;
  fileSignedTime: string;
  arbitrationResultFst: string;
}

export interface ArbitrationSec {
  caseNbrSec: string;
  appellor: string;
  appellatePetitionSubmitedTime: string;
  appellatePetitionReceivedTime: string;
  courtOpentimeSec: string;
  courtOpenAddressSec: string;
  courtOpentimeSec2: string;
  courtOpenAddressSec2: string;
  fileEffectTimeSec: string;
  fileSignedTimeSec: string;
  arbitrationResultSec: string;
}

export interface ArbitrationRetrial {
  caseNbrRetrial: string;
  retrialAppellor: string;
  retrialAppellatePetitionSubmitedTime: string;
  feeReturnedAfterJudgment: string;
  feeReturnedDoc2CourtTime: string;
  fee2AccountTime: string;
  courtOpentimeRetrial: string;
  courtOpenAddressRetrial: string;
  courtOpentimeRetrial2: string;
  courtOpenAddressRetrial2: string;
  fileEffectTimeRetrial: string;
  fileSignedTimeRetrial: string;
  arbitrationResultRetrial: string;
}

export interface ArbitramentResult {
  abamMyNoteFee: string;
  abamMyEvaluateFee: string;
  abamMyJudgementFee: string;
  abamMyAPF: string;
  abamMyHoldFee: string;
  abamMyOtherFee: string;
  abamMyExecuteFee: string;
  abamMyWinFee: string;
}

export interface PropertyProtect {
  applyPropertyProtectTime: string;
  propertyProtectType: number;
  takePropertyProtectTime: string;
  applyPropertyProtectStatus: string;
  propertyProtectCarUnderControl: string;
  propertyProtectStartTime: string;
  propertyProtectEndTime: string;
}

export interface CaseExecute {
  executeCaseNbr: string;
  executeMoney2AccountTime: string;
  executeArbitrationForceTime: string;
  executeJudgementTime: string;
  executeAdjustPaymentTime: string;
  executePayment2BorrowerAccountTime: string;
  executeAdjustContent: string;
  executeResult: string;
}

export interface PaymentStatus {
  paymentTime: string;
  paymentAmount: string;
  paymentReturnDays: string;
}

export interface OperatorInfo {
  operatorLawyerName: string;
  operatorLawyerTel: string;
  operatorLawyerAssistantName: string;
  operatorLawyerAssistantTel: string;
  operatorSpecialistName: string;
  operatorSpecialistTel: string;
  operatorNote: string;
}

export interface FeeItem {
  feeType: string;
  feeAmount: string;
  feeDate: string;
  paymentUser: string;
  invoiceReimbursementStatus: string;
  enterUserId: string;
}

export interface EstimateItem {
  orgName: string;
  agencyProperty: string;
  orgAddress: string;
  linkman: string;
  phone: string;
  estimateTime: string;
  estimateAmount: string;
  enterUserId: string;
  enterTime: string;
}

export interface CourtItem {
  courtName: string;
  courtType: string;
  justice: string;
  phone: string;
  courtAddress: string;
  city: string;
  district: string;
  enterUserId: string;
  enterTime: string;
}

// 实际后端返回的 lawsuit 对象结构
export interface Lawsuit {
  advocate: Advocate;
  arbitrationFst: ArbitrationFst;
  arbitrationSec: ArbitrationSec;
  arbitrationRetrial: ArbitrationRetrial;
  arbitramentResult: ArbitramentResult;
  propertyProtect: PropertyProtect;
  caseExecute: CaseExecute;
  paymentStatus: PaymentStatus;
  operatorInfo: OperatorInfo;
  feeList: FeeItem[];
  estimateList: EstimateItem[];
  courtList: CourtItem[];
}

// 按照 mock 报文更新 CustomerMap 和 CaseSum 接口
export interface CustomerMap {
  BPMAIN_BUS_PARTNER_NME: string;
  CMCASESUM_ACCOUNT_ID: string;
  PMLITDE_LAWSUIT_SN: string;
  BPMAIN_BUS_PARTNER_NBR: string;
  PMLIIDE_LAW_STEP: string;
  CMCASESUM_STATE_NME: string;
  PMOUTCASE_PLAC_DATE: string;
  PMLITDE_OUTSOURCING: string;
}

export interface CaseSum {
  caseId: string;
  createDate: string;
  accountId: string;
  accountNo: string;
  customerId: string;
  customerName: string;
  custidnbr: string;
  regionCde: string;
  stateCde: string;
  cityCde: string;
  reasonCode: string;
  specialCode: string;
  inputDate: string;
  outputDate: string;
  updateFlag: string;
  updateDate: string;
  collectSeq: number;
  displayFlag: string;
  riskLevel: string;
  firstInputFlag: string;
  r1OdFlag: string;
  writeOffFlag: string;
  writeOffDate: string;
  writeOffReason: string;
  writeOffStatus: string;
  litigaFlag: string;
  litigaFlagDate: string;
  outStatus: string;
  outClosedDate: string;
  odPricipalAmt: number;
  odInterestAmt: number;
  odChargeAmt: number;
  odPenaltyAmt: number;
  totalOdAmt: number;
  unduePrincipalAmt: number;
  undueInterestAmt: number;
  residuePrincipalAmt: number;
  residueInterestAmt: number;
  residueTotalAmt: number;
  preSettleAmt: number;
  lastPaidAmt: number;
  lastPaidDate: string;
  overdueDD: number;
  overdueDD1: number;
  financedAmt: number;
  breakPtpDays: number;
  caseDuePhase: string;
}

// 根数据结构
export interface LitigationInfoData {
  CustomerMapLength: number;
  lawsuit: Lawsuit | null;
  regionName: string;
  CustomerMap: CustomerMap;
  internalContractNbr: string;
  agentStartDate: string | null;
  caseSum: CaseSum;
  taskId: string;
}

@Injectable({
  providedIn: 'root'
})
export class LitigationInfoService {
  http = inject(BaseHttpService);

  getLitigationInfo(caseId: string, taskId: string): Observable<LitigationInfoData> {
    return this.http.get<LitigationInfoData>(`/litiga/detail/view/case/${caseId}`, { caseId, taskId });
  }
}
