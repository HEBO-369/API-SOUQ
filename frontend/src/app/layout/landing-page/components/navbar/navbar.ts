import { Component, OnInit } from '@angular/core';
import { CurrentUser } from '../../../../models/user';
import { MOCK_CURRENT_USER } from '../../../../mocks/mock-data';
// TODO: import { RouterLink } from '@angular/router'; 

//just a mock flag to simulate whether a user is logged in or not. The real login state will come from an auth service
const MOCK_IS_LOGGED_IN = false; 

@Component({
  selector: 'app-navbar',
  standalone: true,
  // TODO: imports: [RouterLink],
  templateUrl: './navbar.html',
  styleUrl: './navbar.css',
})
export class NavbarComponent implements OnInit {
  isAuthLoading = true;

  user: CurrentUser | null = null;

  ngOnInit(): void {
// TODO: Implement user authentication
// Get auth state from Auth0 (`isAuthenticated$`).
// Fetch and store user profile data (name, role, avatar) if logged in.
// Subscribe to state changes to update the navbar dynamically.
    // Not implemented yet so you can use the mock flag at the top of this file.
    this.user = MOCK_IS_LOGGED_IN ? MOCK_CURRENT_USER : null;
    this.isAuthLoading = false;
  }

  logout(): void {
    // TODO: call the auth service to log out, then redirect to the landing page.
    this.user = null; 
  }
}