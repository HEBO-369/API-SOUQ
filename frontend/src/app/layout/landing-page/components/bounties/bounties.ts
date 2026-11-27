import { Component, OnInit } from '@angular/core';
import { DecimalPipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { Bounty, BountyStatus } from '../../../../models';
import { MOCK_BOUNTIES } from '../../../../mocks/mock-data';
@Component({
  selector: 'app-bounties',
  standalone: true,
  imports: [DecimalPipe, RouterLink],
  templateUrl: './bounties.html',
  styleUrl: './bounties.css',
})
export class BountiesComponent implements OnInit {
  isLoading = true;

  readonly statusLabels: Record<BountyStatus, string> = {
    OPEN: 'Open',
    IN_REVIEW: 'In review',
    FULFILLED: 'Fulfilled',
    CLOSED: 'Closed',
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

}