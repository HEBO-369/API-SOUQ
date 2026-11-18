import { Component } from '@angular/core';
import { HeroComponent } from './components/hero/hero';
import { CategoryStripComponent } from './components/category-strip/category-strip';
import { HowItWorksComponent } from './components/how-it-works/how-it-works';
import { ShelvesComponent } from './components/shelves/shelves';
import { ConvertComponent } from './components/convert/convert';
import { TrustComponent } from './components/trust/trust';
import { CtaCloseComponent } from './components/cta-close/cta-close';
import { FooterComponent } from './components/footer/footer';
import { BountiesComponent } from './components/bounties/bounties';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [
    HeroComponent, CategoryStripComponent, HowItWorksComponent, ShelvesComponent,
    ConvertComponent, BountiesComponent, TrustComponent, CtaCloseComponent, FooterComponent,
  ],
  templateUrl: './app.html',
})
export class AppComponent {}
