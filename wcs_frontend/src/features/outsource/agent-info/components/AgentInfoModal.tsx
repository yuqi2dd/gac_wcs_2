import {
  ModalForm,
  ProFormDatePicker,
  ProFormSelect,
  ProFormText,
  ProFormTextArea,
} from '@ant-design/pro-components';
import { App } from 'antd';
import dayjs from 'dayjs';
import React from 'react';
import { checkAgentPosition } from '../api';
import type {
  AgentInfoDto,
  AgentInfoSaveRequest,
  OptionItem,
} from '../types';

type AgentInfoModalProps = {
  mode: 'create' | 'edit';
  open: boolean;
  initialValues?: Partial<AgentInfoDto>;
  agentTypes: OptionItem[];
  partnerShips: OptionItem[];
  yesOrNo: OptionItem[];
  positions: OptionItem[];
  onOpenChange: (open: boolean) => void;
  onSubmit: (values: AgentInfoSaveRequest) => Promise<void>;
};

const toSelectOptions = (items: OptionItem[]) =>
  items.map((item) => ({
    value: item.value,
    label: item.label || item.value,
  }));

/**
 * 外包公司新增/编辑弹窗。
 * 提交前校验合同日期与合作状态一致性，并检查外包岗位是否已被占用。
 */
export const AgentInfoModal: React.FC<AgentInfoModalProps> = ({
  mode,
  open,
  initialValues,
  agentTypes,
  partnerShips,
  yesOrNo,
  positions,
  onOpenChange,
  onSubmit,
}) => {
  const { message } = App.useApp();

  return (
    <ModalForm<AgentInfoSaveRequest>
      title={mode === 'create' ? '新增外包公司信息' : '编辑外包公司信息'}
      open={open}
      initialValues={{
        ...initialValues,
        partnerStartDate: initialValues?.partnerStartDate || undefined,
        partnerEndDate: initialValues?.partnerEndDate || undefined,
      }}
      modalProps={{
        destroyOnHidden: true,
        maskClosable: false,
        width: 800,
      }}
      grid
      colProps={{ span: 12 }}
      onOpenChange={onOpenChange}
      onFinish={async (values) => {
        const start = values.partnerStartDate
          ? dayjs(values.partnerStartDate)
          : null;
        const end = values.partnerEndDate
          ? dayjs(values.partnerEndDate)
          : null;
        if (!start || !end) {
          message.error('请填写合作起始/终止日期');
          return false;
        }
        if (start.isAfter(end, 'day')) {
          message.error('有效起始日期必须小于或等于有效终止日期，请重新填写！');
          return false;
        }
        // 对齐旧 JSP：合同期内只允许合作中状态，到期后必须已终止
        const now = dayjs();
        const inContract =
          !start.isAfter(now, 'day') && !end.isBefore(now, 'day');
        const afterContract = end.isBefore(now, 'day');
        const activeOk =
          values.partnerShip === '合作中正常派案' ||
          values.partnerShip === '合作中但暂停派案';
        if (
          (inContract && !activeOk) ||
          (afterContract && values.partnerShip !== '已终止合作')
        ) {
          message.error('合作状态与合同开始结束日期不符，请重新填写！');
          return false;
        }
        if (!values.positionId) {
          message.error('请选择外包岗位!');
          return false;
        }
        const positionCheck = await checkAgentPosition(
          values.positionId,
          mode === 'edit' ? initialValues?.agentId : undefined,
        );
        if (!positionCheck.available) {
          const positionLabel =
            positions.find((item) => item.value === values.positionId)?.label ||
            values.positionId;
          message.error(
            `外包岗位'${positionLabel}'已经被外包公司'${positionCheck.agentName || ''}'使用!`,
          );
          return false;
        }

        await onSubmit({
          ...values,
          partnerStartDate: start.format('YYYY-MM-DD'),
          partnerEndDate: end.format('YYYY-MM-DD'),
        });
        return true;
      }}
    >
      <ProFormText
        name="agentId"
        label="外包公司ID"
        disabled={mode === 'edit'}
        rules={[
          { required: true, message: '请输入外包公司ID' },
          { len: 10, message: '外包公司ID必须为10位' },
        ]}
      />
      <ProFormText
        name="agentName"
        label="外包公司名称"
        rules={[
          { required: true, message: '请输入外包公司名称' },
          { max: 255, message: '外包公司名称不能超过255位' },
        ]}
      />
      <ProFormText
        name="shortName"
        label="简称"
        rules={[
          { required: true, message: '请输入简称' },
          { max: 8, message: '简称不能超过8位' },
        ]}
      />
      <ProFormSelect
        name="isKey"
        label="是否关键外包"
        options={toSelectOptions(yesOrNo)}
        rules={[{ required: true, message: '请选择是否关键外包' }]}
      />
      <ProFormSelect
        name="agentType"
        label="外包类型"
        options={toSelectOptions(agentTypes)}
        rules={[{ required: true, message: '请选择外包类型' }]}
      />
      <ProFormSelect
        name="positionId"
        label="外包岗位"
        options={toSelectOptions(positions)}
        showSearch
        rules={[{ required: true, message: '请选择外包岗位' }]}
      />
      <ProFormSelect
        name="partnerShip"
        label="合作状态"
        options={toSelectOptions(partnerShips)}
        rules={[{ required: true, message: '请选择合作状态' }]}
      />
      <ProFormDatePicker
        name="partnerStartDate"
        label="合作起始日期"
        fieldProps={{ style: { width: '100%' }, format: 'YYYY-MM-DD' }}
        rules={[{ required: true, message: '请选择合作起始日期' }]}
      />
      <ProFormDatePicker
        name="partnerEndDate"
        label="合作终止日期"
        fieldProps={{ style: { width: '100%' }, format: 'YYYY-MM-DD' }}
        rules={[{ required: true, message: '请选择合作终止日期' }]}
      />
      <ProFormText name="area" label="区域" rules={[{ max: 50 }]} />
      <ProFormText name="state" label="省份" rules={[{ max: 50 }]} />
      <ProFormText
        name="city"
        label="城市"
        rules={[
          { required: true, message: '请输入城市' },
          { max: 255, message: '城市不能超过255位' },
        ]}
      />
      <ProFormText name="phone" label="联系电话" rules={[{ max: 50 }]} />
      <ProFormText name="contactPerson" label="联系人" rules={[{ max: 255 }]} />
      <ProFormText name="director" label="负责人" rules={[{ max: 255 }]} />
      <ProFormText
        name="directorPhone"
        label="负责人电话"
        rules={[{ max: 255 }]}
      />
      <ProFormText
        name="currentPartner"
        label="目前AFC合作伙伴"
        rules={[{ max: 255 }]}
      />
      <ProFormText
        name="advantageRegional"
        label="优势区域"
        rules={[{ max: 255 }]}
      />
      <ProFormText name="skilled" label="擅长" rules={[{ max: 255 }]} />
      <ProFormText
        name="isIntroducer"
        label="是否有其他AFC推荐"
        rules={[{ max: 255 }]}
      />
      <ProFormText name="evaluate" label="其他AFC评价" rules={[{ max: 255 }]} />
      <ProFormTextArea
        name="remark"
        label="备注"
        colProps={{ span: 24 }}
        fieldProps={{ rows: 3, maxLength: 400 }}
      />
    </ModalForm>
  );
};
