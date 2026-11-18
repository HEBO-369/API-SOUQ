import { Component, OnInit } from '@angular/core';
import { DecimalPipe } from '@angular/common';
import { Bounty, BountyStatus } from '../../../../models';
import { MOCK_BOUNTIES } from '../../../../mocks/mock-data';
// TODO: import { RouterLink } from '@angular/router';  

@Component({
  selector: 'app-bounties',
  standalone: true,
  imports: [DecimalPipe],
  templateUrl: './bounties.html',
  styleUrl: './bounties.css',
})
export class BountiesComponent implements OnInit {
  isLoading = true;

  readonly statusLabels: Record<BountyStatus, string> = {
    open: 'Open',
    in_review: 'In review',
    completed: 'Completed',
  };

  bounties: Bounty[] = [];

  ngOnInit(): void {
    // only 3 bounties are shown on the landing page, but the user can click "Browse all bounties" to view the full list (in bounties listing page)

    // TODO: fetch the list of bounties from the backend and update the bounties array , only the top 3 bounties (the ordering will be decided later)

    // simulate fetching data from the backend
    setTimeout(() => {
      this.bounties = MOCK_BOUNTIES.slice(0, 3);
      this.isLoading = false;
    }, 3000);
  }

  openBounty(event: Event, id: number): void {
    event.preventDefault();
    // TODO: navigate to the bounty details page using the router → /bounties/:id
    console.log('navigate → /bounties/' + id);
  }

  browseAll(event: Event): void {
    event.preventDefault();
    // TODO: navigate to the bounties listing page using the router → /bounties
    console.log('navigate → /bounties');
  }

  postBounty(event: Event): void {
    event.preventDefault();
    // TODO: navigate to the create-bounty page using the router → e.g. /bounties/new
    console.log('navigate → /bounties/new');
  }
}