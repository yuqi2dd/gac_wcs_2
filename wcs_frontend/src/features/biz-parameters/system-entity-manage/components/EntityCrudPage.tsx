import React from 'react';
import { CrudPage } from '@/shared/crud';
import type {
  CrudPageConfig,
  CrudRecord,
  CrudRemovePayload,
  CrudSavePayload,
} from '@/shared/crud';

type EntityCrudPageProps<
  TRecord extends CrudRecord,
  TSavePayload extends CrudSavePayload,
  TRemovePayload extends CrudRemovePayload,
> = {
  config: CrudPageConfig<TRecord, TSavePayload, TRemovePayload>;
  canManage: boolean;
};

/**
 * 兼容别名：底层已切换到通用 CrudPage。
 * 新代码请直接 import { CrudPage } from '@/shared/crud'。
 */
export const EntityCrudPage = <
  TRecord extends CrudRecord,
  TSavePayload extends CrudSavePayload,
  TRemovePayload extends CrudRemovePayload,
>(
  props: EntityCrudPageProps<TRecord, TSavePayload, TRemovePayload>,
) => <CrudPage {...props} />;
