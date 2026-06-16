import type { FieldCityMappingType } from './types';

export const FIELD_CITY_TEXT: Record<
  FieldCityMappingType,
  {
    title: string;
    tableTitle: string;
    createTitle: string;
  }
> = {
  FIELD: {
    title: '实地工作区域管理',
    tableTitle: '实地工作区域列表',
    createTitle: '新增实地工作区域',
  },
  CONTROLLER: {
    title: '征信员工作区域管理',
    tableTitle: '征信员工作区域列表',
    createTitle: '新增征信员工作区域',
  },
};
