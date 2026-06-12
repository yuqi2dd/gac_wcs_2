import { http, HttpResponse } from 'msw';
import { localUrl } from '@env/environment';

const getLitigationInfoView = http.get(`${localUrl}/litiga/detail/view/case`, ({ request }) => {
  const url = new URL(request.url);
  const caseId = url.searchParams.get('caseId');
  const taskId = url.searchParams.get('taskId');
  const accountId = url.searchParams.get('accountId');

  return HttpResponse.json({
    code: 200,
    message: 'OK',
    data: {
      CustomerMapLength: 8,
      lawsuit: {
        advocate: {
          advocateTime: '2023-01-15T00:00:00.000Z',
          advocateResultTime: '2023-01-20T00:00:00.000Z',
          collDocTime: '2023-01-18T00:00:00.000Z',
          fee2MyAccountTime: '2023-02-01T00:00:00.000Z',
          fee2SystemTime: '2023-02-02T00:00:00.000Z',
          advocateResult: '胜诉'
        },
        arbitrationFst: {
          appointArbitration: 'Y',
          caseNbrFst: 'ARB-2023-001',
          docs2CourtTime: '2023-02-10T00:00:00.000Z',
          arbitrationMoney: '50000.00',
          arbitrationPrincipal: '45000.00',
          arbitrationInterest: '3000.00',
          arbitrationPenalty: '2000.00',
          arbitrationFee: '500.00',
          caseDataTime: '2023-02-11T00:00:00.000Z',
          caseAcceptedTime: '2023-02-12T00:00:00.000Z',
          courtOpentimeFst: '2023-03-01T09:00:00.000Z',
          courtOpenAddressFst: '第一法庭',
          courtOpentimeFst2: null,
          courtOpenAddressFst2: null,
          judgmentTime: '2023-03-15T00:00:00.000Z',
          adjustTime: null,
          otherArbitrationTime: null,
          judgmentResult: '支持我方全部请求',
          adjustResult: null,
          otherArbitrationResult: null,
          adjustFinalPaymentTime: null,
          adjustFirstPaymentTime: null,
          fileEffectTime: '2023-03-20T00:00:00.000Z',
          fileSignedTime: '2023-03-18T00:00:00.000Z',
          arbitrationResultFst: '胜诉'
        },
        arbitrationSec: {},
        arbitrationRetrial: {},
        arbitramentResult: {
          abamMyNoteFee: '100.00',
          abamMyEvaluateFee: '200.00',
          abamMyJudgementFee: '300.00',
          abamMyAPF: '400.00',
          abamMyHoldFee: '500.00',
          abamMyOtherFee: '50.00',
          abamMyExecuteFee: '600.00',
          abamMyWinFee: '1000.00'
        },
        propertyProtect: {
          applyPropertyProtectTime: '2023-02-20T00:00:00.000Z',
          propertyProtectType: 1,
          takePropertyProtectTime: '2023-02-25T00:00:00.000Z',
          applyPropertyProtectStatus: '已申请',
          propertyProtectCarUnderControl: 'Y',
          propertyProtectStartTime: '2023-03-01T00:00:00.000Z',
          propertyProtectEndTime: '2024-03-01T00:00:00.000Z'
        },
        caseExecute: {},
        paymentStatus: {},
        operatorInfo: {
          operatorLawyerName: '张三律师',
          operatorLawyerTel: '13800138000',
          operatorLawyerAssistantName: '李四助理',
          operatorLawyerAssistantTel: '13900139000',
          operatorSpecialistName: '王五专家',
          operatorSpecialistTel: '13700137000',
          operatorNote: '无特别备注'
        },
        feeList: [
          {
            feeType: '律师费',
            feeAmount: '5000.00',
            feeDate: '2023-02-01T00:00:00.000Z',
            paymentUser: '公司财务',
            invoiceReimbursementStatus: '已报销',
            enterUserId: 'admin'
          }
        ],
        estimateList: [],
        courtList: []
      },
      regionName: 'CAMARINES SUR',
      CustomerMap: {
        BPMAIN_BUS_PARTNER_NME: 'Customer MVL18',
        CMCASESUM_ACCOUNT_ID: '115961',
        PMLITDE_LAWSUIT_SN: null,
        BPMAIN_BUS_PARTNER_NBR: '510223197703040912',
        PMLIIDE_LAW_STEP: null,
        CMCASESUM_STATE_NME: 'PHCS',
        PMOUTCASE_PLAC_DATE: null,
        PMLITDE_OUTSOURCING: null
      },
      internalContractNbr: '115961',
      agentStartDate: null,
      caseSum: {
        caseId: '15821905939109952589',
        createDate: '2020-02-10T16:00:00.000+00:00',
        accountId: '115961',
        accountNo: null,
        customerId: '510223197703040912',
        customerName: 'Customer MVL18',
        custidnbr: '510223197703040912',
        regionCde: 'PHCS',
        stateCde: 'PHCS',
        cityCde: '00422',
        reasonCode: 'E1',
        specialCode: 'NL',
        inputDate: '2020-02-10T16:00:00.000+00:00',
        outputDate: null,
        updateFlag: 'U',
        updateDate: '2021-06-24T16:00:00.000+00:00',
        collectSeq: 1,
        displayFlag: 'Y',
        riskLevel: 'LL',
        firstInputFlag: null,
        r1OdFlag: null,
        writeOffFlag: 'N',
        writeOffDate: null,
        writeOffReason: null,
        writeOffStatus: null,
        litigaFlag: null,
        litigaFlagDate: null,
        outStatus: null,
        outClosedDate: null,
        odPricipalAmt: 795600.0,
        odInterestAmt: 1000.0,
        odChargeAmt: 200.0,
        odPenaltyAmt: null,
        totalOdAmt: 50337.45,
        unduePrincipalAmt: 30000.0,
        undueInterestAmt: 3000.0,
        residuePrincipalAmt: 0.0,
        residueInterestAmt: 0.0,
        residueTotalAmt: 762986.67,
        preSettleAmt: null,
        lastPaidAmt: null,
        lastPaidDate: null,
        overdueDD: 0,
        overdueDD1: 0,
        financedAmt: null,
        breakPtpDays: 0,
        caseDuePhase: 'M0'
      },
      taskId: '7c6c4045528e499fa1314d44d41fe5fb'
    }
  });
});

export const litigationInfo = [getLitigationInfoView];
