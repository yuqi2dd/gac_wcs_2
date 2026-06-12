import { http, HttpResponse } from 'msw';
import { localUrl } from '@env/environment';

export const login = http.post(`${localUrl}/login/quiet-logon`, () => {
  return HttpResponse.json({
    code: 200,
    message: 'OK',
    data: {
      actionResult: 'success',
      actionType: 'doLogin',
      actionMessage: 'OK',
      userId: 'admin',
      positionId: 'OUT1000000'
    }
  });
});

export const ExternalLogin = http.post(`${localUrl}/rest/login`, () => {
  return HttpResponse.json({
    code: 200,
    message: 'OK',
    data: {
        "userId": "zhangaa",
        "positionId": "DIS0000000",
        "token": "eyJhbGciOiJIUzI1NiJ9..Cm921m38Uimk5WRHEQikdbeTjXzCTlAqSimCtcLY92w",
        "actionResult": "success",
        "actionMessage": "OK"
    }
  });
});

export const ExternalLogout = http.post(`${localUrl}/rest/logout`, () => {
  return HttpResponse.json({
    code: 200,
    // message: 'OK',
    // data: {
    // }
  });
});
