import { Component, OnInit } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { NgIf, NgFor } from '@angular/common';

@Component({
  standalone: true,
  imports: [NgIf, NgFor],
  template: `
  <div class="card">
    <h3>Monitoring</h3>
    <p *ngIf="!token">Please login as admin.</p>

    <div *ngIf="token">
      <button (click)="load()">Refresh</button>

      <h4 style="margin-top:16px">Users</h4>
      <table>
        <thead><tr><th>Email</th><th>Role</th><th>KYC</th></tr></thead>
        <tbody>
          <tr *ngFor="let u of users">
            <td>{{u.email}}</td><td>{{u.role}}</td><td>{{u.kycStatus}}</td>
          </tr>
        </tbody>
      </table>

      <h4 style="margin-top:16px">Recent Transactions</h4>
      <table>
        <thead><tr><th>Id</th><th>Type</th><th>Status</th><th>Amount</th></tr></thead>
        <tbody>
          <tr *ngFor="let t of txs">
            <td>{{t.id}}</td><td>{{t.type}}</td><td>{{t.status}}</td><td>{{t.amount}} {{t.currency}}</td>
          </tr>
        </tbody>
      </table>
    </div>
  </div>
  `
})
export class DashboardComponent implements OnInit {
  token = localStorage.getItem('admin_token');
  users: any[] = [];
  txs: any[] = [];
  private apiBase = (window as any).VCP_API_BASE || 'http://localhost:8080';

  constructor(private http: HttpClient) {}

  ngOnInit(): void {
    if (this.token) this.load();
  }

  load() {
    this.http.get<any>(`${this.apiBase}/api/admin/users`).subscribe(res => this.users = res.content || []);
    this.http.get<any>(`${this.apiBase}/api/admin/transactions`).subscribe(res => this.txs = res.content || []);
  }
}
