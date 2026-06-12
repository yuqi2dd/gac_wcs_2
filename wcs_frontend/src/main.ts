import { bootstrapApplication } from '@angular/platform-browser';

import { App } from '@app/app';
import { appConfig } from '@app/app.config';
import { environment } from '@env/environment';

//bootstrapApplication(App, appConfig).catch(err => console.error(err));

async function prepareApp(): Promise<ServiceWorkerRegistration | undefined> {
  const { worker } = await import('./mocks/browser');
  return worker.start({
    serviceWorker: {
      url: './mockServiceWorker.js'
    }
  });
}

async function bootstrap(): Promise<void> {
  if (environment.isMock) {
    await prepareApp();
  }
  bootstrapApplication(App, appConfig).catch(err => console.error(err));
}

bootstrap();
