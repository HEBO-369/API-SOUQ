import { Component } from '@angular/core';
// TODO: import { RouterLink } from '@angular/router';  

@Component({
  selector: 'app-cta-close',
  standalone: true,
  templateUrl: './cta-close.html',
  styleUrl: './cta-close.css',
})
export class CtaCloseComponent {
  publishApi(event: Event): void {
    event.preventDefault();
    // TODO: navigate to the create-API page using the router like /seller/apis/new
    console.log('navigate → /seller/apis/new');
  }

  exploreApis(event: Event): void {
    event.preventDefault();
    // TODO: navigate to the marketplace listing page using the router like /marketplace
    console.log('navigate → /marketplace');
  }
}