import { Component } from '@angular/core';
import { MenuItem } from 'primeng/api';

@Component({
  selector: 'app-root',
  templateUrl: './app.component.html',
  // component styles are managed globally via Tailwind in `src/styles.css`
})
export class AppComponent {
  readonly navigation: MenuItem[] = [
    { label: 'Ranking', routerLink: '/', routerLinkActiveOptions: { exact: true } },
    { label: 'Matrix', routerLink: '/ranking/matrix' },
    { label: 'Players', routerLink: '/players' },
    { label: 'Tournaments', routerLink: '/tournaments' }
  ];
}
