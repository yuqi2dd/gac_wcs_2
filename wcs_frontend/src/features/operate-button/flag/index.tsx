import {
  getCollectionTaskFlagOptions,
  submitCollectionTaskFlag,
} from './api';
import type {
  CollectionTaskFlagOptionsResponse,
  CollectionTaskFlagRequest,
} from './types';
import { App, Button, Checkbox, Col, Drawer, Form, Row, Select, Space, Typography } from 'antd';
import React, { useEffect, useMemo, useState } from 'react';
import { useTranslation } from 'react-i18next';

type FlagDrawerProps = {
  open: boolean;
  taskId: string;
  onClose: () => void;
  /** 保存成功回调：按 refreshScope 决定刷新详情或返回任务列表。 */
  onSuccess?: (refreshScope: 'detail' | 'taskList' | 'caseList') => Promise<void> | void;
};

type FlagFormValues = CollectionTaskFlagRequest;

const FLAG_FAKE_ADDR = '00003';
const FLAG_FRAUD_10005 = '10005';

const bool = (value?: boolean | null) => value === true;

/**
 * 任务详情「标识维护」抽屉。
 * 对齐旧 flagmaintain.jsp：加载字典+当前值，保存后按后端 refreshScope 回传页面行为。
 */
const FlagDrawer: React.FC<FlagDrawerProps> = ({
  open,
  taskId,
  onClose,
  onSuccess,
}) => {
  const { t } = useTranslation();
  const { message } = App.useApp();
  const [form] = Form.useForm<FlagFormValues>();
  const [loading, setLoading] = useState(false);
  const [submitting, setSubmitting] = useState(false);
  const [options, setOptions] = useState<CollectionTaskFlagOptionsResponse>();

  const loadOptions = async () => {
    setLoading(true);
    try {
      const response = await getCollectionTaskFlagOptions(taskId);
      setOptions(response);
      form.setFieldsValue({
        homeAddr1Enabled: response.homeAddr1Enabled,
        homeAddr1Flag: response.homeAddr1Flag ?? undefined,
        homeAddr2Enabled: response.homeAddr2Enabled,
        homeAddr2Flag: response.homeAddr2Flag ?? undefined,
        homeAddr3Enabled: response.homeAddr3Enabled,
        homeAddr3Flag: response.homeAddr3Flag ?? undefined,
        workAddr1Enabled: response.workAddr1Enabled,
        workAddr1Flag: response.workAddr1Flag ?? undefined,
        workAddr2Enabled: response.workAddr2Enabled,
        workAddr2Flag: response.workAddr2Flag ?? undefined,
        workAddr3Enabled: response.workAddr3Enabled,
        workAddr3Flag: response.workAddr3Flag ?? undefined,
        strawBuyerEnabled: response.strawBuyerEnabled,
        strawBuyerFlag: response.strawBuyerFlag ?? undefined,
        fieldEnabled: response.fieldEnabled,
        fieldFlag: response.fieldFlag ?? undefined,
        vehicleEnabled: response.vehicleEnabled,
        vehicleFlag: response.vehicleFlag ?? undefined,
        gpsFlag: response.gpsFlag,
        fraudEnabled: response.fraudEnabled,
        fraudCodes: response.fraudCodes ?? [],
        sensitiveEnabled: response.sensitiveEnabled,
        clientGroupCode: response.clientGroupCode ?? undefined,
        collectionPauseFlag: response.collectionPauseFlag,
        ncaWriteoffFlag: response.ncaWriteoffFlag,
        manualRiskFlag: response.manualRiskFlag,
        signJurisdictionFlag: response.signJurisdictionFlag,
        lostContactFlag: response.lostContactFlag,
        odLBFlag: response.odLBFlag,
        outsourceLitigaFlag: response.outsourceLitigaFlag,
        deathFlag: response.deathFlag,
      });
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    if (!open) {
      setOptions(undefined);
      form.resetFields();
      return;
    }
    void loadOptions();
  }, [form, open, taskId]);

  const homeAddr1Flag = Form.useWatch('homeAddr1Flag', form);
  const homeAddr2Flag = Form.useWatch('homeAddr2Flag', form);
  const homeAddr3Flag = Form.useWatch('homeAddr3Flag', form);
  const workAddr1Flag = Form.useWatch('workAddr1Flag', form);
  const workAddr2Flag = Form.useWatch('workAddr2Flag', form);
  const workAddr3Flag = Form.useWatch('workAddr3Flag', form);
  const fraudEnabled = Form.useWatch('fraudEnabled', form);
  const fraudCodes = Form.useWatch('fraudCodes', form);

  const requireFraud10005 = useMemo(() => {
    return [
      homeAddr1Flag,
      homeAddr2Flag,
      homeAddr3Flag,
      workAddr1Flag,
      workAddr2Flag,
      workAddr3Flag,
    ].some((value) => value === FLAG_FAKE_ADDR);
  }, [homeAddr1Flag, homeAddr2Flag, homeAddr3Flag, workAddr1Flag, workAddr2Flag, workAddr3Flag]);

  useEffect(() => {
    if (!requireFraud10005) {
      return;
    }
    const nextCodes = Array.isArray(fraudCodes) ? [...fraudCodes] : [];
    if (!nextCodes.includes(FLAG_FRAUD_10005)) {
      nextCodes.push(FLAG_FRAUD_10005);
      form.setFieldValue('fraudCodes', nextCodes);
    }
    if (!bool(fraudEnabled)) {
      form.setFieldValue('fraudEnabled', true);
    }
  }, [form, fraudCodes, fraudEnabled, requireFraud10005]);

  const toSelectOptions = (items?: { value: string; label?: string | null }[]) =>
    (items ?? []).map((item) => ({ value: item.value, label: item.label || item.value }));

  const handleSubmit = async () => {
    const values = await form.validateFields();
    if (requireFraud10005) {
      if (!values.fraudEnabled) {
        message.warning(t('存在“虚假地址”时必须勾选欺诈标识'));
        return;
      }
      if (!(values.fraudCodes ?? []).includes(FLAG_FRAUD_10005)) {
        message.warning(t('存在“虚假地址”时必须包含欺诈码 10005'));
        return;
      }
    }
    setSubmitting(true);
    try {
      const response = await submitCollectionTaskFlag(taskId, {
        ...values,
        fraudCodes: values.fraudCodes ?? [],
      });
      message.success(t('标识维护已保存'));
      onClose();
      await onSuccess?.(response.refreshScope);
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <Drawer
      title={t('标识维护')}
      width={860}
      open={open}
      onClose={onClose}
      destroyOnClose
      loading={loading}
      footer={
        <Space>
          <Button onClick={onClose}>{t('取消')}</Button>
          <Button type="primary" loading={submitting} onClick={() => void handleSubmit()}>
            {t('确定')}
          </Button>
        </Space>
      }
    >
      <Form
        form={form}
        layout="vertical"
        onValuesChange={(changedValues) => {
          // 勾选开关关闭时清空对应值，避免提交无效旧值污染。
          const clearWhenOff: Array<[keyof FlagFormValues, keyof FlagFormValues]> = [
            ['homeAddr1Enabled', 'homeAddr1Flag'],
            ['homeAddr2Enabled', 'homeAddr2Flag'],
            ['homeAddr3Enabled', 'homeAddr3Flag'],
            ['workAddr1Enabled', 'workAddr1Flag'],
            ['workAddr2Enabled', 'workAddr2Flag'],
            ['workAddr3Enabled', 'workAddr3Flag'],
            ['strawBuyerEnabled', 'strawBuyerFlag'],
            ['fieldEnabled', 'fieldFlag'],
            ['vehicleEnabled', 'vehicleFlag'],
            ['sensitiveEnabled', 'clientGroupCode'],
          ];
          for (const [enabledKey, valueKey] of clearWhenOff) {
            if (enabledKey in changedValues && !changedValues[enabledKey]) {
              form.setFieldValue(valueKey, undefined);
            }
          }
          if ('fraudEnabled' in changedValues && !changedValues.fraudEnabled) {
            form.setFieldValue('fraudCodes', []);
          }
        }}
      >
        <Typography.Title level={5}>{t('家庭地址标识')}</Typography.Title>
        <Row gutter={12}>
          <Col span={8}>
            <Form.Item name="homeAddr1Enabled" valuePropName="checked">
              <Checkbox>{t('借款人家庭地址')}</Checkbox>
            </Form.Item>
            <Form.Item noStyle shouldUpdate>
              {() => (
                <Form.Item name="homeAddr1Flag">
                  <Select
                    placeholder={t('请选择')}
                    options={toSelectOptions(options?.addrConCode)}
                    disabled={!bool(form.getFieldValue('homeAddr1Enabled'))}
                    allowClear
                  />
                </Form.Item>
              )}
            </Form.Item>
          </Col>
          <Col span={8}>
            <Form.Item name="homeAddr2Enabled" valuePropName="checked">
              <Checkbox>{t('共借人家庭地址')}</Checkbox>
            </Form.Item>
            <Form.Item noStyle shouldUpdate>
              {() => (
                <Form.Item name="homeAddr2Flag">
                  <Select
                    placeholder={t('请选择')}
                    options={toSelectOptions(options?.addrConCode)}
                    disabled={!bool(form.getFieldValue('homeAddr2Enabled'))}
                    allowClear
                  />
                </Form.Item>
              )}
            </Form.Item>
          </Col>
          <Col span={8}>
            <Form.Item name="homeAddr3Enabled" valuePropName="checked">
              <Checkbox>{t('担保人家庭地址')}</Checkbox>
            </Form.Item>
            <Form.Item noStyle shouldUpdate>
              {() => (
                <Form.Item name="homeAddr3Flag">
                  <Select
                    placeholder={t('请选择')}
                    options={toSelectOptions(options?.addrConCode)}
                    disabled={!bool(form.getFieldValue('homeAddr3Enabled'))}
                    allowClear
                  />
                </Form.Item>
              )}
            </Form.Item>
          </Col>
        </Row>

        <Typography.Title level={5}>{t('单位地址标识')}</Typography.Title>
        <Row gutter={12}>
          <Col span={8}>
            <Form.Item name="workAddr1Enabled" valuePropName="checked">
              <Checkbox>{t('借款人单位地址')}</Checkbox>
            </Form.Item>
            <Form.Item noStyle shouldUpdate>
              {() => (
                <Form.Item name="workAddr1Flag">
                  <Select
                    placeholder={t('请选择')}
                    options={toSelectOptions(options?.addrConCode)}
                    disabled={!bool(form.getFieldValue('workAddr1Enabled'))}
                    allowClear
                  />
                </Form.Item>
              )}
            </Form.Item>
          </Col>
          <Col span={8}>
            <Form.Item name="workAddr2Enabled" valuePropName="checked">
              <Checkbox>{t('共借人单位地址')}</Checkbox>
            </Form.Item>
            <Form.Item noStyle shouldUpdate>
              {() => (
                <Form.Item name="workAddr2Flag">
                  <Select
                    placeholder={t('请选择')}
                    options={toSelectOptions(options?.addrConCode)}
                    disabled={!bool(form.getFieldValue('workAddr2Enabled'))}
                    allowClear
                  />
                </Form.Item>
              )}
            </Form.Item>
          </Col>
          <Col span={8}>
            <Form.Item name="workAddr3Enabled" valuePropName="checked">
              <Checkbox>{t('担保人单位地址')}</Checkbox>
            </Form.Item>
            <Form.Item noStyle shouldUpdate>
              {() => (
                <Form.Item name="workAddr3Flag">
                  <Select
                    placeholder={t('请选择')}
                    options={toSelectOptions(options?.addrConCode)}
                    disabled={!bool(form.getFieldValue('workAddr3Enabled'))}
                    allowClear
                  />
                </Form.Item>
              )}
            </Form.Item>
          </Col>
        </Row>

        <Typography.Title level={5}>{t('其他标识')}</Typography.Title>
        <Row gutter={12}>
          <Col span={8}>
            <Form.Item name="strawBuyerEnabled" valuePropName="checked">
              <Checkbox>{t('代购人情况')}</Checkbox>
            </Form.Item>
            <Form.Item noStyle shouldUpdate>
              {() => (
                <Form.Item name="strawBuyerFlag">
                  <Select
                    placeholder={t('请选择')}
                    options={toSelectOptions(options?.strawbuyerConCode)}
                    disabled={!bool(form.getFieldValue('strawBuyerEnabled'))}
                    allowClear
                  />
                </Form.Item>
              )}
            </Form.Item>
          </Col>
          <Col span={8}>
            <Form.Item name="fieldEnabled" valuePropName="checked">
              <Checkbox>{t('实地催收情况')}</Checkbox>
            </Form.Item>
            <Form.Item noStyle shouldUpdate>
              {() => (
                <Form.Item name="fieldFlag">
                  <Select
                    placeholder={t('请选择')}
                    options={toSelectOptions(options?.fieldConCode)}
                    disabled={!bool(form.getFieldValue('fieldEnabled'))}
                    allowClear
                  />
                </Form.Item>
              )}
            </Form.Item>
          </Col>
          <Col span={8}>
            <Form.Item name="vehicleEnabled" valuePropName="checked">
              <Checkbox>{t('车辆情况')}</Checkbox>
            </Form.Item>
            <Form.Item noStyle shouldUpdate>
              {() => (
                <Form.Item name="vehicleFlag">
                  <Select
                    placeholder={t('请选择')}
                    options={toSelectOptions(options?.vehicleConCode)}
                    disabled={!bool(form.getFieldValue('vehicleEnabled'))}
                    allowClear
                  />
                </Form.Item>
              )}
            </Form.Item>
          </Col>
        </Row>

        <Row gutter={12}>
          <Col span={12}>
            <Form.Item name="fraudEnabled" valuePropName="checked">
              <Checkbox>{t('欺诈标识')}</Checkbox>
            </Form.Item>
            <Form.Item noStyle shouldUpdate>
              {() => (
                <Form.Item name="fraudCodes">
                  <Select
                    mode="multiple"
                    placeholder={t('请选择')}
                    options={toSelectOptions(options?.fraudCodeList)}
                    disabled={!bool(form.getFieldValue('fraudEnabled'))}
                    allowClear
                    optionFilterProp="label"
                  />
                </Form.Item>
              )}
            </Form.Item>
          </Col>
          <Col span={12}>
            <Form.Item name="sensitiveEnabled" valuePropName="checked">
              <Checkbox>{t('敏感客户群')}</Checkbox>
            </Form.Item>
            <Form.Item noStyle shouldUpdate>
              {() => (
                <Form.Item name="clientGroupCode">
                  <Select
                    placeholder={t('请选择')}
                    options={toSelectOptions(options?.clientCodeList)}
                    disabled={!bool(form.getFieldValue('sensitiveEnabled'))}
                    allowClear
                  />
                </Form.Item>
              )}
            </Form.Item>
          </Col>
        </Row>

        <Row gutter={12}>
          <Col span={8}>
            <Form.Item name="gpsFlag" valuePropName="checked">
              <Checkbox>{t('GPS标识')}</Checkbox>
            </Form.Item>
          </Col>
          <Col span={8}>
            <Form.Item name="collectionPauseFlag" valuePropName="checked">
              <Checkbox>{t('停催标识')}</Checkbox>
            </Form.Item>
          </Col>
          <Col span={8}>
            <Form.Item name="manualRiskFlag" valuePropName="checked">
              <Checkbox>{t('手工风险标识')}</Checkbox>
            </Form.Item>
          </Col>
          <Col span={8}>
            <Form.Item name="signJurisdictionFlag" valuePropName="checked">
              <Checkbox>{t('签署管辖权')}</Checkbox>
            </Form.Item>
          </Col>
          <Col span={8}>
            <Form.Item name="lostContactFlag" valuePropName="checked">
              <Checkbox>{t('失联标识')}</Checkbox>
            </Form.Item>
          </Col>
          <Col span={8}>
            <Form.Item name="outsourceLitigaFlag" valuePropName="checked">
              <Checkbox>{t('外包诉讼标识')}</Checkbox>
            </Form.Item>
          </Col>
          <Col span={8}>
            <Form.Item name="deathFlag" valuePropName="checked">
              <Checkbox>{t('死亡标识')}</Checkbox>
            </Form.Item>
          </Col>
          {options?.ncaWriteoffVisible ? (
            <Col span={8}>
              <Form.Item name="ncaWriteoffFlag" valuePropName="checked">
                <Checkbox>{t('核销后不再追偿')}</Checkbox>
              </Form.Item>
            </Col>
          ) : null}
          {options?.editLitigaFlag ? (
            <Col span={8}>
              <Form.Item name="odLBFlag" valuePropName="checked">
                <Checkbox disabled={options.litigaFlagLocked}>{t('诉讼标识')}</Checkbox>
              </Form.Item>
            </Col>
          ) : null}
        </Row>
      </Form>
    </Drawer>
  );
};

export default FlagDrawer;
