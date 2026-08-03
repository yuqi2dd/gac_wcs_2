import type { ActionType, ProFormInstance } from '@ant-design/pro-components';
import { PageContainer, ProTable } from '@ant-design/pro-components';
import { Button, message } from 'antd';
import dayjs from 'dayjs';
import React, { useEffect, useMemo, useRef, useState } from 'react';
import { useTranslation } from 'react-i18next';
import {
  exportAutoAssignLogs,
  getAutoAssignLogDefaults,
  queryAutoAssignLogs,
} from './api';
import {
  buildAutoAssignLogColumns,
  SUCCESS_OPTIONS,
} from './config';
import type { AutoAssignLogFilters, AutoAssignLogRow } from './types';

type SearchParams = AutoAssignLogFilters & {
  assignDateRange?: [dayjs.Dayjs, dayjs.Dayjs];
  current?: number;
  pageSize?: number;
};

/**
 * 外包自动派案记录页。
 * 对齐旧 loglist.jsp：派案日期区间 + 是否成功查询、重置、分页与导出。
 */
const AutoAssignLogsPage: React.FC = () => {
  const { t } = useTranslation();
  const actionRef = useRef<ActionType | undefined>(undefined);
  const formRef = useRef<ProFormInstance | undefined>(undefined);
  const [defaults, setDefaults] = useState<AutoAssignLogFilters | null>(null);
  const [exporting, setExporting] = useState(false);

  useEffect(() => {
    // 用后端业务日期初始化默认区间，与旧 Query 回落逻辑一致
    void getAutoAssignLogDefaults()
      .then((result) => {
        const next = {
          assignDateStart: result.assignDateStart,
          assignDateEnd: result.assignDateEnd,
        };
        setDefaults(next);
        formRef.current?.setFieldsValue({
          assignDateRange: [
            dayjs(result.assignDateStart),
            dayjs(result.assignDateEnd),
          ],
          isSuccess: undefined,
        });
      })
      .catch(() => {
        message.error(t('加载默认查询条件失败'));
      });
  }, [t]);

  const tableColumns = useMemo(() => buildAutoAssignLogColumns(t), [t]);

  /**
   * 从 ProTable 参数整理后端过滤条件。
   * 日期区间优先取表单 range，缺省时回落 defaults。
   */
  const buildFilters = (params: SearchParams): AutoAssignLogFilters => {
    const range = params.assignDateRange;
    const startFromRange =
      Array.isArray(range) && range[0]
        ? dayjs(range[0]).format('YYYY-MM-DD')
        : undefined;
    const endFromRange =
      Array.isArray(range) && range[1]
        ? dayjs(range[1]).format('YYYY-MM-DD')
        : undefined;

    return {
      assignDateStart: startFromRange || params.assignDateStart || defaults?.assignDateStart,
      assignDateEnd: endFromRange || params.assignDateEnd || defaults?.assignDateEnd,
      isSuccess: params.isSuccess || undefined,
    };
  };

  /**
   * 前端先校验起止日期顺序，减少无效请求。
   */
  const validateDateRange = (filters: AutoAssignLogFilters) => {
    const { assignDateStart, assignDateEnd } = filters;
    if (
      assignDateStart &&
      assignDateEnd &&
      assignDateStart > assignDateEnd
    ) {
      message.warning(t('派案开始日期不能大于结束日期'));
      return false;
    }
    return true;
  };

  const handleExport = async () => {
    const values = (formRef.current?.getFieldsValue?.() ?? {}) as SearchParams;
    const filters = buildFilters(values);
    if (!validateDateRange(filters)) {
      return;
    }
    setExporting(true);
    try {
      await exportAutoAssignLogs(filters);
      message.success(t('导出成功'));
    } catch (error) {
      const msg =
        error instanceof Error && error.message
          ? error.message
          : t('导出失败');
      message.error(msg);
    } finally {
      setExporting(false);
    }
  };

  return (
    <PageContainer
      title={t('外包自动派案记录')}
      subTitle={t('查询外包自动派案执行记录，支持按派案日期与是否成功筛选并导出。')}
    >
      <ProTable<AutoAssignLogRow, SearchParams>
        rowKey="id"
        actionRef={actionRef}
        formRef={formRef}
        columns={[
          {
            title: t('派案日期'),
            dataIndex: 'assignDateRange',
            valueType: 'dateRange',
            hideInTable: true,
            fieldProps: {
              allowClear: false,
              format: 'YYYY-MM-DD',
            },
            initialValue: defaults
              ? [dayjs(defaults.assignDateStart), dayjs(defaults.assignDateEnd)]
              : undefined,
            search: {
              transform: (value) => {
                const [start, end] = Array.isArray(value)
                  ? (value as [unknown, unknown])
                  : [];
                return {
                  assignDateStart: start
                    ? dayjs(start as dayjs.ConfigType).format('YYYY-MM-DD')
                    : undefined,
                  assignDateEnd: end
                    ? dayjs(end as dayjs.ConfigType).format('YYYY-MM-DD')
                    : undefined,
                };
              },
            },
          },
          {
            title: t('是否成功'),
            dataIndex: 'isSuccess',
            valueType: 'select',
            hideInTable: true,
            fieldProps: {
              allowClear: true,
              options: SUCCESS_OPTIONS.map((item) => ({
                label: t(item.label),
                value: item.value,
              })),
            },
          },
          ...tableColumns,
        ]}
        manualRequest={!defaults}
        params={defaults ?? undefined}
        request={async (params) => {
          // 默认条件尚未返回时不发查询，避免缺少业务日期回落
          if (!defaults) {
            return { data: [], success: true, total: 0 };
          }
          const filters = buildFilters(params);
          if (!validateDateRange(filters)) {
            return { data: [], success: false, total: 0 };
          }
          const page = await queryAutoAssignLogs({
            pageIndex: params.current ?? 1,
            pageSize: params.pageSize ?? 10,
            filters,
          });
          return {
            data: page.list,
            success: true,
            total: page.total,
          };
        }}
        search={{
          labelWidth: 110,
          defaultCollapsed: false,
        }}
        onReset={() => {
          // 重置时恢复默认派案日期，而不是清空成空区间
          if (!defaults) {
            return;
          }
          formRef.current?.setFieldsValue({
            assignDateRange: [
              dayjs(defaults.assignDateStart),
              dayjs(defaults.assignDateEnd),
            ],
            isSuccess: undefined,
          });
        }}
        toolBarRender={() => [
          <Button
            key="export"
            type="primary"
            loading={exporting}
            onClick={() => {
              void handleExport();
            }}
          >
            {t('导出')}
          </Button>,
        ]}
        pagination={{ showSizeChanger: true, defaultPageSize: 10 }}
        scroll={{ x: 1800 }}
      />
    </PageContainer>
  );
};

export default AutoAssignLogsPage;
