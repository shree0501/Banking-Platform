import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Account, BankService, Tx } from './bank.service';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [CommonModule, FormsModule],
  template: `
  <div style="max-width:900px;margin:24px auto;padding:0 16px">
    <h1>🏦 Banking Platform</h1>
    <p *ngIf="message" style="background:#e3f2fd;padding:8px;border-radius:6px">{{ message }}</p>

    <section style="background:#fff;padding:16px;border-radius:8px;margin-bottom:16px">
      <h3>Open an account</h3>
      <input [(ngModel)]="holderName" placeholder="Holder name">
      <select [(ngModel)]="type">
        <option>SAVINGS</option><option>CURRENT</option><option>SALARY</option>
      </select>
      <input type="number" [(ngModel)]="deposit" placeholder="Initial deposit">
      <button (click)="create()">Create</button>
    </section>

    <section style="background:#fff;padding:16px;border-radius:8px;margin-bottom:16px">
      <h3>Transfer money</h3>
      <input [(ngModel)]="from" placeholder="From account no.">
      <input [(ngModel)]="to" placeholder="To account no.">
      <input type="number" [(ngModel)]="amount" placeholder="Amount">
      <button (click)="send()">Send</button>
      <button (click)="load()">Refresh</button>
    </section>

    <section style="background:#fff;padding:16px;border-radius:8px;margin-bottom:16px">
      <h3>Accounts</h3>
      <table width="100%"><tr><th align="left">Number</th><th align="left">Holder</th><th align="left">Type</th><th align="right">Balance</th></tr>
        <tr *ngFor="let a of accounts"><td>{{ a.accountNumber }}</td><td>{{ a.holderName }}</td><td>{{ a.type }}</td><td align="right">{{ a.balance | number:'1.2-2' }}</td></tr>
      </table>
    </section>

    <section style="background:#fff;padding:16px;border-radius:8px">
      <h3>Transactions</h3>
      <table width="100%"><tr><th align="left">ID</th><th align="left">From</th><th align="left">To</th><th align="right">Amount</th><th align="left">Status</th></tr>
        <tr *ngFor="let t of txs"><td>{{ t.id }}</td><td>{{ t.fromAccount }}</td><td>{{ t.toAccount }}</td><td align="right">{{ t.amount | number:'1.2-2' }}</td><td>{{ t.status }}</td></tr>
      </table>
    </section>
  </div>`
})
export class AppComponent implements OnInit {
  accounts: Account[] = [];
  txs: Tx[] = [];
  message = '';
  holderName = ''; type = 'SAVINGS'; deposit = 1000;
  from = ''; to = ''; amount = 0;

  constructor(private bank: BankService) {}

  ngOnInit(): void { this.load(); }

  load(): void {
    this.bank.getAccounts().subscribe({ next: a => this.accounts = a, error: () => this.message = 'Account service unreachable' });
    this.bank.getTransactions().subscribe({ next: t => this.txs = t, error: () => this.message = 'Transaction service unreachable' });
  }

  create(): void {
    this.bank.createAccount(this.holderName, this.type, this.deposit).subscribe({
      next: a => { this.message = 'Created ' + a.accountNumber; this.load(); },
      error: () => this.message = 'Could not create account'
    });
  }

  send(): void {
    this.bank.transfer(this.from, this.to, this.amount).subscribe({
      next: () => { this.message = 'Transfer submitted. Balances update after Kafka processes it.'; setTimeout(() => this.load(), 1500); },
      error: e => this.message = 'Transfer failed: ' + (e.error?.message ?? 'check inputs')
    });
  }
}
