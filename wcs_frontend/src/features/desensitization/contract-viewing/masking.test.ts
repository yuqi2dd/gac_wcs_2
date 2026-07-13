import { describe, expect, it } from 'vitest';
import {
  getSensitiveDisplayValue,
  maskAddress,
  maskBankAccount,
  maskIdCard,
  maskName,
  maskPhone,
} from './masking';

describe('contract-viewing masking', () => {
  it('keeps legacy name masking aligned with old rules', () => {
    expect(maskName('张三')).toBe('张*');
    expect(maskName('张三丰')).toBe('张*丰');
    expect(maskName('欧阳娜娜')).toBe('欧**娜');
  });

  it('masks phone, id card and bank account by type', () => {
    expect(maskPhone('13812345678')).toBe('138*****678');
    expect(maskIdCard('310101199001011234')).toBe('310************234');
    expect(maskBankAccount('6222021234567890')).toBe('622202**********');
  });

  it('masks address with region prefix when possible', () => {
    expect(maskAddress('上海市浦东新区世纪大道100号')).toMatch(/^上海市\*+$/);
  });

  it('uses centralized field config before legacy sensitiveType', () => {
    expect(
      getSensitiveDisplayValue('张三', {
        fieldKey: 'caseInfo.bankAccounts.customerName',
        legacyFieldType: 'phone',
        revealSensitive: false,
      }),
    ).toBe('张*');
  });

  it('falls back to legacy sensitiveType for unconfigured fields', () => {
    expect(
      getSensitiveDisplayValue('13812345678', {
        fieldKey: 'unknown.field',
        legacyFieldType: 'landline',
        revealSensitive: false,
      }),
    ).toBe('138*****678');
  });

  it('shows plaintext when viewing is enabled', () => {
    expect(
      getSensitiveDisplayValue('张三', {
        fieldKey: 'caseInfo.customers.customerName',
        revealSensitive: true,
      }),
    ).toBe('张三');
  });
});
