import { Component } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';

@Component({
  standalone: true,
  imports: [FormsModule],
  template: `
  <div class="card">
    <h3>Admin Login</h3>
    <form (ngSubmit)="submit()">
      <label>Email</label>
      <input [(ngModel)]="email" name="email" />
      <label style="margin-top:12px">Password</label>
      <input [(ngModel)]="password" name="password" type="password" />
      <div style="margin-top:12px;display:flex;gap:12px">
        <button type="submit">Sign in</button>
      </div>
    </form>
    <p *ngIf="err" style="color:crimson">{{err}}</p>
    <small>Seeded admin: admin@demo.com / Admin123!</small>
  </div>
  `
})
export class LoginComponent {
  email = 'admin@demo.com';
  password = 'Admin123!';
  err: string | null = null;

  private apiBase = (window as any).VCP_API_BASE || 'http://localhost:8080';

  constructor(private http: HttpClient, private router: Router) {}

  submit() {
    this.err = null;
    this.http.post<any>(`${this.apiBase}/api/auth/login`, { email: this.email, password: this.password })
      .subscribe({
        next: (res) => {
          localStorage.setItem('admin_token', res.accessToken);
          this.router.navigateByUrl('/');
        },
        error: (e) => this.err = e?.error?.message || 'Login failed'
      });
  }
}
