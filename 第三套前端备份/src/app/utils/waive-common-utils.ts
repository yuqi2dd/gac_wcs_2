/**
 * 根据审批状态码获取对应的国际化键名
 * @param isApprove 审批状态码 ('0', '1', '2', '3')
 * @returns 国际化键名或空字符串
 */
export function getApprovalStatusKey(isApprove?: string | null): string {
  switch (isApprove) {
    case '0':
      return '已通过';
    case '1':
      return '已驳回';
    case '2':
      return '不需审批';
    case '3':
      return '待审批';
    default:
      return '';
  }
}

/**
 * 根据同步状态码获取对应的国际化键名
 * @param isSyn 同步状态码 ('Y', 'N')
 * @returns 国际化键名或空字符串
 */
export function getSyncStatusKey(isSyn?: string | null): string {
  switch (isSyn) {
    case 'Y':
      return '已同步';
    case 'N':
      return '未同步';
    default:
      return '';
  }
}

const waiveTypeMap: { [key: string]: string } = {
  '1': 'feeWaiveOff',
  '2': 'rentalOverInst',
  '3': 'rentalInst',
  '4': 'packagePrincipal',
  '5': 'packageInterest',
  '6': 'packageCharge',
  '7': 'wcsInterest',
  '8': 'wcsCharge'
};

/**
 * @param type 减免类型码 ('1' to '8')
 * @returns 完整的国际化键名或空字符串
 */
export function getWaiveTypeKey(type?: string | null): string {
  if (!type) return '';
  const keySuffix = waiveTypeMap[type];
  // 如果找到后缀，则拼接前缀并返回完整的键名
  return keySuffix ? `waiveHistory.field.${keySuffix}` : '';
}
