import { Component } from '@angular/core';

interface Step { title: string; desc: string; }

@Component({
  selector: 'app-how-it-works',
  standalone: true,
  templateUrl: './how-it-works.html',
  styleUrl: './how-it-works.css',
})
export class HowItWorksComponent {
  buySteps: Step[] = [
    { title: 'Find it', desc: 'Filter by category, language and price.' },
    { title: 'Try it first', desc: 'Send dummy JSON to the sandbox before you pay.' },
    { title: 'Subscribe for a month', desc: 'One flat price. No per-request meter.' },
    { title: 'Use one key', desc: 'Revoke it any time from your dashboard.' },
  ];

  sellSteps: Step[] = [
    { title: 'Upload your code', desc: 'Or list an API you already host yourself.' },
    { title: 'An admin reviews it', desc: 'Security, malicious content and resource limits.' },
    { title: 'We run it', desc: 'In its own sandbox, only to serve your API.' },
    { title: 'You get paid', desc: 'Watch subscribers and revenue on your dashboard.' },
  ];
}
