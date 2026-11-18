import { Component } from '@angular/core';
import { OnInit } from '@angular/core';
import { ApiSummary } from '../../../../models';
import { MOCK_API_SUMMARIES } from '../../../../mocks/mock-data';
import { DecimalPipe } from '@angular/common';
// TODO: import { RouterLink } from '@angular/router';  


@Component({
  selector: 'app-shelves',
  standalone: true,
  templateUrl: './shelves.html',
  styleUrl: './shelves.css',
  imports:[DecimalPipe]
})
export class ShelvesComponent implements OnInit {
  isLoading: boolean = true;

  apis: ApiSummary[] = [];

  ngOnInit(): void {
    // only 4 APIs are shown on the landing page, but the user can click "Browse all APIs" to view the full list (in marketplace listing page)

    // TODO: fetch the list of APIs from the backend and update the apis array the ordering will be decided later 

    // simulate fetching data from the backend

    setTimeout(() => {
      this.apis = MOCK_API_SUMMARIES.slice(0, 4);
      this.isLoading = false;
    }, 3000);
  }

  browseAll(event: Event): void {
    event.preventDefault();
    // TODO: navigate to the marketplace listing page using the router → /marketplace
    console.log('navigate → /marketplace');
  }

  openApi(event: Event, slug: string): void {
    event.preventDefault();
    // TODO: navigate to the API project page using the router → /apis/:slug
    console.log('navigate → /apis/' + slug);
  }

}