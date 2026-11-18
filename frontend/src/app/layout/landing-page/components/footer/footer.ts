import { Component } from '@angular/core';
// TODO: import { RouterLink } from '@angular/router';  

@Component({
  selector: 'app-footer',
  standalone: true,
  templateUrl: './footer.html',
  styleUrl: './footer.css',
})
export class FooterComponent {
  // Temporary navigation helper for the footer links 
  go(event: Event, path: string): void {
    event.preventDefault();
    // TODO: navigate using the router → router.navigate([path])
    console.log('navigate → ' + path);
  }
}