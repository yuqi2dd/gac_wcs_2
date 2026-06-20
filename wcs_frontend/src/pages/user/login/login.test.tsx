// @ts-ignore
import { startMock } from '@@/requestRecordMock';
import { TestBrowser } from '@@/testBrowser';
import { fireEvent, render, waitFor } from '@testing-library/react';
import React, { act } from 'react';

let server: {
  close: () => void;
};

describe('Login Page', () => {
  beforeAll(async () => {
    server = await startMock({
      port: 8000,
      scene: 'login',
    });
  });

  afterAll(() => {
    server?.close();
  });

  it('should show login form', async () => {
    const historyRef = React.createRef<any>();
    const rootContainer = render(
      <TestBrowser
        historyRef={historyRef}
        location={{
          pathname: '/user/login',
        }}
      />,
    );

    await rootContainer.findByText('Workbench Collection System');

    act(() => {
      historyRef.current?.push('/user/login');
    });

    expect(
      rootContainer.baseElement?.querySelector('.ant-pro-form-login-desc')
        ?.textContent,
    ).toBe('广汽汇理催收系统');

    expect(
      rootContainer.getAllByRole('button', {
        name: '登录',
      }),
    ).toHaveLength(1);

    expect(rootContainer.asFragment()).toMatchSnapshot();

    rootContainer.unmount();
  });

  it('should login success on first submit', async () => {
    const historyRef = React.createRef<any>();
    const rootContainer = render(
      <TestBrowser
        historyRef={historyRef}
        location={{
          pathname: '/user/login',
        }}
      />,
    );

    await rootContainer.findByText('Workbench Collection System');

    const userNameInput = await rootContainer.findByPlaceholderText(
      '请输入用户名',
    );

    act(() => {
      fireEvent.change(userNameInput, { target: { value: 'admin' } });
    });

    const passwordInput = await rootContainer.findByPlaceholderText(
      '请输入密码',
    );

    act(() => {
      fireEvent.change(passwordInput, { target: { value: 'admin123' } });
    });

    fireEvent.click(
      await rootContainer.findByRole('button', {
        name: '登录',
      }),
    );

    await waitFor(() => {
      expect(historyRef.current?.location?.pathname).toBe('/home/workbench');
    });

    await rootContainer.findByText(/WCS React/, undefined, {
      timeout: 10000,
    });

    expect(rootContainer.asFragment()).toMatchSnapshot();

    rootContainer.unmount();
  });
});
