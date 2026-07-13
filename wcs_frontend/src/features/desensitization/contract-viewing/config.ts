import type { SensitiveFieldType } from './types';

/** 旧页面纳入统一维护的敏感字段清单全部落在这里，页面层只允许按 key 查配置。 */
const fieldTypeConfig: Record<string, SensitiveFieldType> = {
  'caseInfo.contactGroups.customerName': 'name',
  'caseInfo.contactGroups.contacts.value': 'phone',
  'caseInfo.customers.customerName': 'name',
  'caseInfo.customers.idNo': 'idCard',
  'caseInfo.otherPhones.name': 'name',
  'caseInfo.otherPhones.phoneNo': 'phone',
  'caseInfo.strawBuyerInfo.代购人姓名': 'name',
  'caseInfo.strawBuyerInfo.身份证号': 'idCard',
  'caseInfo.strawBuyerInfo.联系电话': 'phone',
  'caseInfo.strawBuyerInfo.居住地址': 'address',
  'caseInfo.strawBuyerInfo.工作地址': 'address',
  'caseInfo.strawBuyerInfo.单位地址': 'address',
  'caseInfo.bankAccounts.customerName': 'name',
  'caseInfo.bankAccounts.accountNo': 'bankAccount',

  'ddPayment.rows.payerName': 'name',
  'ddPayment.rows.payerAccountNo': 'bankAccount',

  'caseFlag.homeAddress.borrower': 'name',
  'caseFlag.homeAddress.coborrower': 'name',
  'caseFlag.homeAddress.guarantor': 'name',
  'caseFlag.unitAddress.borrower': 'name',
  'caseFlag.unitAddress.coborrower': 'name',
  'caseFlag.unitAddress.guarantor': 'name',

  'viewLitigationInfo.basicInfo.customerName': 'name',
  'viewLitigationInfo.basicInfo.customerIdNo': 'idCard',
  'viewLitigationInfo.basicInfo.coborrowerName': 'name',
  'viewLitigationInfo.basicInfo.coborrowerIdNo': 'idCard',
  'viewLitigationInfo.basicInfo.guaranteeName': 'name',
  'viewLitigationInfo.basicInfo.guaranteeIdNo': 'idCard',
  'viewLitigationInfo.operatorInfo.operatorLawyerName': 'name',
  'viewLitigationInfo.operatorInfo.operatorLawyerTel': 'phone',
  'viewLitigationInfo.operatorInfo.operatorLawyerAssistantName': 'name',
  'viewLitigationInfo.operatorInfo.operatorLawyerAssistantTel': 'phone',
  'viewLitigationInfo.operatorInfo.operatorSpecialistName': 'name',
  'viewLitigationInfo.operatorInfo.operatorSpecialistTel': 'phone',
  'viewLitigationInfo.fees.paymentUser': 'name',
  'viewLitigationInfo.estimates.linkman': 'name',
  'viewLitigationInfo.estimates.phone': 'phone',
  'viewLitigationInfo.estimates.orgAddress': 'address',
  'viewLitigationInfo.courts.justice': 'name',
  'viewLitigationInfo.courts.phone': 'phone',
  'viewLitigationInfo.courts.courtAddress': 'address',

  'contractQuery.paymentAccounts.repaymentPerson': 'name',
  'contractQuery.paymentAccounts.accountNo': 'bankAccount',
  'contractQuery.paymentAccounts.bankName': 'name',
};

const legacyFieldTypeMap: Record<string, SensitiveFieldType> = {
  name: 'name',
  customername: 'name',
  guarantor: 'name',
  coborrower: 'name',
  coborrowername: 'name',
  lawyername: 'name',
  handlername: 'name',
  keykeeper: 'name',
  cartaker: 'name',
  carbuyer: 'name',
  repayer: 'name',
  party: 'name',
  bankname: 'name',

  phone: 'phone',
  mobile: 'phone',
  contactphone: 'phone',
  landline: 'phone',
  fax: 'phone',

  idcard: 'idCard',
  customeridcard: 'idCard',
  guarantoridcard: 'idCard',
  coborroweridcard: 'idCard',
  cartakeridcard: 'idCard',
  carbuyeridcard: 'idCard',

  bankaccount: 'bankAccount',
  accountno: 'bankAccount',

  address: 'address',
  homeaddress: 'address',
  workaddress: 'address',
  companyaddress: 'address',
  residenceaddress: 'address',
};

/** 先以集中字段配置为准，只有未配置字段才回退到旧接口传来的兼容类型。 */
export const getConfiguredSensitiveFieldType = (
  fieldKey: string,
  legacyFieldType?: string | null,
): SensitiveFieldType | undefined => {
  if (fieldTypeConfig[fieldKey]) {
    return fieldTypeConfig[fieldKey];
  }

  const normalizedLegacyFieldType = legacyFieldType?.trim().toLowerCase();
  if (!normalizedLegacyFieldType) {
    return undefined;
  }
  return legacyFieldTypeMap[normalizedLegacyFieldType];
};
