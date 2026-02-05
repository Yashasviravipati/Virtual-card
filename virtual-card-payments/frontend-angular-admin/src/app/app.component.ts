import { Component } from '@angular/core';
import { RouterOutlet, RouterLink } from '@angular/router';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [RouterOutlet, RouterLink],
  template: `
  <div class="container">
    <div style="display:flex;justify-content:space-between;align-items:center;gap:12px;flex-wrap:wrap;">
      <h2>VCP Admin Console</h2>
      <a routerLink="/login">Login</a>
    </div>
    <router-outlet></router-outlet>
    <small>API: {{apiBase}}</small>
  </div>
  `
})
export class AppComponent {
  apiBase = (window as any).VCP_API_BASE || 'http://localhost:8080';
}
