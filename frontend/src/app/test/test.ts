import { AsyncPipe, JsonPipe } from '@angular/common';
import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Component, inject } from '@angular/core';
import { AuthService } from '@auth0/auth0-angular';

@Component({
  selector: 'app-test',
  imports: [AsyncPipe, JsonPipe],
  templateUrl: './test.html',
  styleUrl: './test.css',
})
export class Test {
  auth = inject(AuthService);
  private http = inject(HttpClient);
  origin = window.location.origin;
  apiResponse: unknown;
  isError = false;

  callPublicApi() {
    this.isError = false;
    this.http.get('http://localhost:8080/api/public').subscribe({
      next: (res) => {
        this.apiResponse = res;
      },
      error: (err: HttpErrorResponse) => {
        this.isError = true;
        this.apiResponse = {
          status: err.status,
          message: 'Public endpoint failed',
        };
      },
    });
  }

  callPrivateApi() {
    this.isError = false;
    this.http.get('http://localhost:8080/api/private').subscribe({
      next: (res) => {
        this.apiResponse = res;
      },
      error: (err: HttpErrorResponse) => {
        this.isError = true;
        if (err.status === 401 || err.status === 403) {
          this.apiResponse = {
            status: err.status,
            message: 'You must authenticate first.',
          };
        } else {
          this.apiResponse = {
            status: err.status,
            message: err.message,
          };
        }
      },
    });
  }
}
