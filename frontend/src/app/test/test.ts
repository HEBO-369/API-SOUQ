import { AsyncPipe, JsonPipe } from '@angular/common';
import { HttpClient } from '@angular/common/http';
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

  callPrivateApi() {
    this.http.get('http://localhost:8080/api/private')
      .subscribe(res => (this.apiResponse = res));
  }
}
