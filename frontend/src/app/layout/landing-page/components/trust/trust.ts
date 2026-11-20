import { Component } from '@angular/core';

@Component({
  selector: 'app-trust',
  standalone: true,
  templateUrl: './trust.html',
  styleUrl: './trust.css',
})
export class TrustComponent {
  points = [
    { title: 'A person reads every upload', desc: 'Admins check for malicious code, security flaws and heavy resource use before anything goes public.' },
    { title: 'Each API gets its own box', desc: 'Code runs in an isolated container. It can’t touch our servers or anyone else’s API.' },
    { title: 'Keys die with the subscription', desc: 'The gateway checks the key and the subscription on every call, then routes it to the right container.' },
    { title: 'Everyone sees only their part', desc: 'Buyers, sellers and admins each get their own permissions and their own dashboard.' },
  ];
}
