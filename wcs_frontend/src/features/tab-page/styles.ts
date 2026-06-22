import { createStyles } from 'antd-style';

/** Tab 页签公共布局样式（与 caseInfo 区块风格一致） */
export const useTabPageStyles = createStyles(({ css, token }) => ({
  root: css`
    display: flex;
    flex-direction: column;
    gap: 16px;
  `,
  section: css`
    border: 1px solid ${token.colorBorderSecondary};
    border-radius: 6px;
    overflow: hidden;
    background: ${token.colorBgContainer};
  `,
  sectionTitle: css`
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 10px 12px;
    font-weight: 600;
    background: ${token.colorFillAlter};
    border-bottom: 1px solid ${token.colorBorderSecondary};
  `,
  sectionActions: css`
    display: flex;
    gap: 8px;
    align-items: center;
  `,
  sectionToolbar: css`
    padding: 10px 12px;
    border-bottom: 1px solid ${token.colorBorderSecondary};
  `,
  sectionBody: css`
    padding: 10px 12px;
  `,
  grid: css`
    display: grid;
    grid-template-columns: repeat(5, minmax(0, 1fr));
    border-top: 1px solid ${token.colorBorderSecondary};

    @media (max-width: 1200px) {
      grid-template-columns: repeat(3, minmax(0, 1fr));
    }

    @media (max-width: 720px) {
      grid-template-columns: 1fr;
    }
  `,
  cell: css`
    min-width: 0;
    display: grid;
    grid-template-columns: 132px minmax(0, 1fr);
    border-right: 1px solid ${token.colorBorderSecondary};
    border-bottom: 1px solid ${token.colorBorderSecondary};
  `,
  label: css`
    padding: 8px 10px;
    background: ${token.colorFillQuaternary};
    color: ${token.colorTextSecondary};
  `,
  value: css`
    min-width: 0;
    padding: 8px 10px;
    word-break: break-word;
  `,
  valueHighlight: css`
    background: #ffdddd;
    color: #a61d24;
    font-weight: 600;
  `,
}));
