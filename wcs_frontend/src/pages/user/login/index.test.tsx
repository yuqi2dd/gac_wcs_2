import React from 'react';
import { fireEvent, render, screen, waitFor } from '@testing-library/react';
import { beforeEach, describe, expect, it, vi } from 'vitest';

const mockPush = vi.fn();
const mockLogin = vi.fn();
const mockFetchCurrentUserContext = vi.fn();
const mockSetInitialState = vi.fn();

vi.mock('@umijs/max', () => ({
  Helmet: ({ children }: { children: React.ReactNode }) => children,
  history: {
    push: mockPush,
  },
  useModel: () => ({
    setInitialState: mockSetInitialState,
  }),
}));

vi.mock('react-i18next', () => ({
  useTranslation: () => ({
    t: (value: string) => value,
  }),
}));

vi.mock('@/components', () => ({
  Footer: () => null,
}));

vi.mock('@/services/auth', () => ({
  fetchCurrentUserContext: mockFetchCurrentUserContext,
  getAuthMode: () => 'legacy-api',
  login: mockLogin,
}));

vi.mock('../../../../config/defaultSettings', () => ({
  default: { title: 'WCS React' },
}));

vi.mock('antd-style', () => ({
  createStyles: () => () => ({
    styles: {
      container: 'container',
      intro: 'intro',
      helper: 'helper',
    },
  }),
}));

vi.mock('antd', () => ({
  Alert: ({ title }: { title: string }) => <div>{title}</div>,
  App: {
    useApp: () => ({
      message: {
        error: vi.fn(),
        success: vi.fn(),
      },
    }),
  },
  Typography: {
    Paragraph: ({ children }: { children: React.ReactNode }) => <p>{children}</p>,
  },
}));

vi.mock('@ant-design/icons', () => ({
  LockOutlined: () => null,
  UserOutlined: () => null,
}));

vi.mock('@ant-design/pro-components', async () => {
  const ReactModule = await import('react');
  const FormContext = ReactModule.createContext<{
    values: Record<string, unknown>;
    setValues: React.Dispatch<React.SetStateAction<Record<string, unknown>>>;
  } | null>(null);

  const useFormContext = () => {
    const context = ReactModule.useContext(FormContext);
    if (!context) {
      throw new Error('Form context is not available');
    }
    return context;
  };

  const LoginForm = ({
    children,
    initialValues,
    onFinish,
    submitter,
  }: {
    children: React.ReactNode;
    initialValues?: Record<string, unknown>;
    onFinish?: (values: Record<string, unknown>) => Promise<boolean> | boolean;
    submitter?: {
      searchConfig?: { submitText?: string };
    } | false;
  }) => {
    const [values, setValues] = ReactModule.useState(initialValues ?? {});

    return (
      <FormContext.Provider value={{ values, setValues }}>
        <form
          onSubmit={(event) => {
            event.preventDefault();
            void onFinish?.(values);
          }}
        >
          {children}
          {submitter !== false ? (
            <button type="submit">
              {submitter?.searchConfig?.submitText ?? 'Submit'}
            </button>
          ) : null}
        </form>
      </FormContext.Provider>
    );
  };

  const ProFormText = ({
    name,
    placeholder,
  }: {
    name: string;
    placeholder?: string;
  }) => {
    const { values, setValues } = useFormContext();
    return (
      <input
        aria-label={name}
        placeholder={placeholder}
        value={String(values[name] ?? '')}
        onChange={(event) => {
          const nextValue = event.target.value;
          setValues((current) => ({
            ...current,
            [name]: nextValue,
          }));
        }}
      />
    );
  };

  ProFormText.Password = ({
    name,
    placeholder,
  }: {
    name: string;
    placeholder?: string;
  }) => {
    const { values, setValues } = useFormContext();
    return (
      <input
        aria-label={name}
        placeholder={placeholder}
        type="password"
        value={String(values[name] ?? '')}
        onChange={(event) => {
          const nextValue = event.target.value;
          setValues((current) => ({
            ...current,
            [name]: nextValue,
          }));
        }}
      />
    );
  };

  const ProFormCheckbox = ({
    children,
    name,
  }: {
    children: React.ReactNode;
    name: string;
  }) => {
    const { values, setValues } = useFormContext();
    return (
      <label>
        <input
          checked={Boolean(values[name])}
          type="checkbox"
          onChange={(event) => {
            setValues((current) => ({
              ...current,
              [name]: event.target.checked,
            }));
          }}
        />
        {children}
      </label>
    );
  };

  return {
    LoginForm,
    ProFormCheckbox,
    ProFormText,
  };
});

describe('LoginPage', () => {
  beforeEach(() => {
    vi.clearAllMocks();
    window.history.replaceState({}, '', '/user/login');
    mockLogin.mockResolvedValue(undefined);
    mockFetchCurrentUserContext.mockResolvedValue({
      businessDate: '2026-06-20',
      currentPosition: {
        positionId: 'P1',
        positionName: '主管',
      },
      currentUser: {
        id: 'admin',
        name: '管理员',
        username: 'admin',
      },
      permissions: ['system.user.view'],
      positions: [
        {
          positionId: 'P1',
          positionName: '主管',
        },
      ],
    });
    mockSetInitialState.mockImplementation(async (updater) => {
      if (typeof updater === 'function') {
        updater({});
      }
    });
  });

  it('renders a single official submitter button', async () => {
    const { default: LoginPage } = await import('./index');

    render(<LoginPage />);

    expect(screen.getAllByRole('button', { name: '登录' })).toHaveLength(1);
  });

  it('updates initial state before redirecting after the first submit', async () => {
    const { default: LoginPage } = await import('./index');
    const callOrder: string[] = [];

    mockLogin.mockImplementation(async () => {
      callOrder.push('login');
    });
    mockFetchCurrentUserContext.mockImplementation(async () => {
      callOrder.push('fetchCurrentUserContext');
      return {
        businessDate: '2026-06-20',
        currentPosition: {
          positionId: 'P1',
          positionName: '主管',
        },
        currentUser: {
          id: 'admin',
          name: '管理员',
          username: 'admin',
        },
        permissions: ['system.user.view'],
        positions: [
          {
            positionId: 'P1',
            positionName: '主管',
          },
        ],
      };
    });
    mockSetInitialState.mockImplementation(async (updater) => {
      callOrder.push('setInitialState');
      if (typeof updater === 'function') {
        const nextState = updater({});
        expect(nextState).toMatchObject({
          businessDate: '2026-06-20',
          currentPosition: {
            positionId: 'P1',
            positionName: '主管',
          },
          currentUser: {
            id: 'admin',
            name: '管理员',
            username: 'admin',
          },
        });
      }
    });
    mockPush.mockImplementation(() => {
      callOrder.push('push');
    });

    render(<LoginPage />);

    fireEvent.change(screen.getByPlaceholderText('请输入用户名'), {
      target: { value: 'admin' },
    });
    fireEvent.change(screen.getByPlaceholderText('请输入密码'), {
      target: { value: 'admin123' },
    });
    fireEvent.click(screen.getByRole('button', { name: '登录' }));

    await waitFor(() => {
      expect(mockPush).toHaveBeenCalledWith('/home/workbench');
    });

    expect(mockLogin).toHaveBeenCalledWith({
      password: 'admin123',
      rememberMe: true,
      username: 'admin',
    });
    expect(callOrder).toEqual([
      'login',
      'fetchCurrentUserContext',
      'setInitialState',
      'push',
    ]);
  });
});
