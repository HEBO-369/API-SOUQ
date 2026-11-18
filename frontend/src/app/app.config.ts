import { ApplicationConfig } from '@angular/core';
import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { authHttpInterceptorFn, provideAuth0 } from '@auth0/auth0-angular';
import { provideRouter } from '@angular/router';
import { routes } from './app.routes';

export const appConfig: ApplicationConfig = {
  providers: [
    provideRouter(routes),
    provideAuth0({
      domain: 'dev-u7jzllwh45tpe3l5.us.auth0.com',
      clientId: 'uBdWrvmscxuSrrRbxf512fW4szcSzcQX',
      authorizationParams: {
        redirect_uri: window.location.origin,
        audience: 'https://api.apisouq.com',
      },
      httpInterceptor: {
        allowedList: ['http://localhost:8080/api/*'],
      },
    }),
    provideHttpClient(withInterceptors([authHttpInterceptorFn])),
  ],
};