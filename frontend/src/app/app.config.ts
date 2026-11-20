import { ApplicationConfig } from '@angular/core';
import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { authHttpInterceptorFn, provideAuth0 } from '@auth0/auth0-angular';
import { provideRouter } from '@angular/router';
import { routes } from './app.routes';
import { environment } from '../enviroments/enviroment';

// auth0 configuration
export const appConfig: ApplicationConfig = {
  providers: [
    provideRouter(routes),
    provideAuth0({
      domain: environment.auth0.domain,
      clientId: environment.auth0.clientId,
      authorizationParams: {
        redirect_uri: window.location.origin,
        audience: environment.auth0.audience, // specify audience (backend)
      },
      httpInterceptor: {
        allowedList: [
          {
            uri:'http://localhost:8080/api/*',
            allowAnonymous: true,
          }
        ],
      },
    }),
    provideHttpClient(withInterceptors([authHttpInterceptorFn])),
  ],
};