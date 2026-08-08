import { Input } from 'antd';
import React, { useEffect, useRef, useState } from 'react';
import { useTranslation } from 'react-i18next';

export type MenuSearchProps = {
  value?: string;
  onChange?: (value: string) => void;
  collapsed?: boolean;
};

const MenuSearch: React.FC<MenuSearchProps> = ({
  value,
  onChange,
  collapsed,
}) => {
  const { t } = useTranslation();
  const [innerValue, setInnerValue] = useState(value ?? '');
  const composingRef = useRef(false);

  useEffect(() => {
    if (!composingRef.current) {
      setInnerValue(value ?? '');
    }
  }, [value]);

  if (collapsed) {
    return null;
  }

  return (
    <div style={{ paddingInline: 12, paddingBlock: 8 }}>
      <Input.Search
        allowClear
        value={innerValue}
        placeholder={t('搜索菜单')}
        onCompositionStart={() => {
          composingRef.current = true;
        }}
        onCompositionEnd={(event) => {
          composingRef.current = false;
          const next = event.currentTarget.value;
          setInnerValue(next);
          onChange?.(next);
        }}
        onChange={(event) => {
          const next = event.target.value;
          setInnerValue(next);
          // 中文 IME 组合输入期间不触发过滤，避免拼音中间态污染菜单
          if (
            composingRef.current ||
            (event.nativeEvent as InputEvent).isComposing
          ) {
            return;
          }
          onChange?.(next);
        }}
      />
    </div>
  );
};

export default MenuSearch;
export {
  collectOpenKeys,
  filterMenuByKeyword,
} from './filterMenuByKeyword';
