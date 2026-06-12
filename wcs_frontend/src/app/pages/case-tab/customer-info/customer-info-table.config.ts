import { AntTableConfig } from '@shared/components/ant-table/ant-table.component';
import { DataTableConfig } from '@shared/components/data-table/data-table.component';

/**
 * F1 客户基本信息 — DataTable 配置（key-value 展示）
 * 既有 15 列 + V2 新增 19 列 = 34 个字段
 */
export const customerBasicInfoTableConfig: DataTableConfig = {
  cardTitle: '基本信息',
  column: 4,
  bordered: true,
  fields: [
    // --- 既有字段 ---
    { title: '客户编号', field: 'customerId' },
    { title: '身份证号', field: 'idNumber' },
    { title: '证件类型', field: 'idType' },
    { title: '客户中文名', field: 'customerNameCn' },
    { title: '客户英文名', field: 'customerNameEn' },
    { title: '出生日期', field: 'dateOfBirth' },
    { title: '性别', field: 'gender' },
    { title: '电子邮件', field: 'email' },
    { title: '公司名称', field: 'companyName' },
    { title: '职业标识', field: 'professionalIdentification' },
    { title: '年收入', field: 'annualIncome' },
    { title: '角色代码', field: 'roleCode' },
    { title: '角色描述', field: 'roleDescription' },
    { title: '账户数量', field: 'accountCount' },
    { title: '逾期日期', field: 'overdueDate' },
    // --- V2 新增字段 ---
    { title: '国籍', field: 'nationality' },
    { title: '客户状态', field: 'customerStatus' },
    { title: '婚姻状况', field: 'maritalStatus' },
    { title: '居住状态', field: 'residencyStatus' },
    { title: '入会日期', field: 'memberSince' },
    { title: '账单周期', field: 'billingCycle' },
    { title: '冻结代码', field: 'blockCode' },
    { title: 'CIF编号', field: 'cifNumber' },
    { title: '来源渠道', field: 'sourceChannel' },
    { title: '风险评分', field: 'riskScore' },
    { title: 'TU风险评级', field: 'tuRiskRating' },
    { title: '行为评分', field: 'behaviouralScore' },
    { title: '最后维护日期', field: 'lastMaintenanceDate' },
    { title: '信用额度', field: 'creditLimit' },
    { title: '信用额度符号', field: 'creditLimitSign' },
    { title: '公司电话', field: 'companyPhoneNumber' },
    { title: '公司座机', field: 'companyTelPhone' },
    { title: '公司手机', field: 'companyCellPhone' },
    { title: '公司邮箱', field: 'companyEmail', span: 3 }
  ]
};

/**
 * F1 电话列表 — AntTable 配置
 * wcs_cm_phone 全量 8 列
 */
export const phoneListTableConfig: AntTableConfig = {
  headers: [
    { title: '电话号码', field: 'phoneNumber' },
    { title: '电话类型代码', field: 'phoneTypeCode' },
    { title: '电话类型描述', field: 'phoneTypeDescription' },
    { title: '关系代码', field: 'relationshipCode' },
    { title: '关系描述', field: 'relationshipDescription' },
    { title: '联系人证件号', field: 'idNumber' },
    { title: '联系人客户编号', field: 'customerId' },
    { title: '电话创建日期', field: 'createDate' }
  ],
  total: 0,
  showCheckbox: false,
  showPagination: false,
  isNormalTable: false,
  loading: false,
  pageSize: 10,
  pageIndex: 1
};

/**
 * F1 地址列表 — AntTable 配置
 * wcs_cm_address 既有 10 列 + V2 新增 5 列 = 15 列
 */
export const addressListTableConfig: AntTableConfig = {
  headers: [
    { title: '地址详情', field: 'addressDetail' },
    { title: '地址类型代码', field: 'addressTypeCode' },
    { title: '地址类型描述', field: 'addressTypeDescription' },
    { title: '州/省代码', field: 'stateCode' },
    { title: '州/省描述', field: 'stateDescription' },
    { title: '城市代码', field: 'cityCode' },
    { title: '城市描述', field: 'cityDescription' },
    { title: '邮政编码', field: 'zipCode' },
    { title: '地址行1', field: 'addressLine1' },
    { title: '地址行2', field: 'addressLine2' },
    { title: '地址行3', field: 'addressLine3' },
    { title: '地址行4', field: 'addressLine4' },
    { title: '地址证件号', field: 'idNumber' },
    { title: '地址客户编号', field: 'customerId' },
    { title: '地址创建日期', field: 'createDate' }
  ],
  total: 0,
  showCheckbox: false,
  showPagination: false,
  isNormalTable: false,
  loading: false,
  pageSize: 10,
  pageIndex: 1
};
