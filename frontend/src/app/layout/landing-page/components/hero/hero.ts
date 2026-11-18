import { Component } from '@angular/core';
import { NavbarComponent } from '../navbar/navbar';
import { ReceiptComponent } from '../receipt/receipt';
import { SearchBoxComponent } from '../search-box/search-box';
@Component({
  selector: 'app-hero',
  standalone: true,
  imports: [NavbarComponent, ReceiptComponent, SearchBoxComponent],
  templateUrl: './hero.html',
  styleUrl: './hero.css',
})
export class HeroComponent {
  onSearch(event: Event) {
    event.preventDefault();
    // TODO: connect to your search service / router
  }
}
