import { createStyles } from 'antd-style';

/** Tab 页签公共布局样式 */
export const useTabPageStyles = createStyles(({ css, token }) => ({
  root: css`
    display: flex;
    flex-direction: column;
    gap: 16px;
  `,
  rootDense: css`
    display: flex;
    flex-direction: column;
    gap: 2px;
  `,
  sectionHeader: css`
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 12px;
    font-size: 15px;
    font-weight: 600;
    color: ${token.colorTextHeading};
  `,
  sectionTitle: css`
    margin-bottom: 12px;
    font-size: 15px;
    font-weight: 600;
    color: ${token.colorTextHeading};
  `,
  sectionActions: css`
    display: flex;
    gap: 8px;
    align-items: center;
  `,
}));
