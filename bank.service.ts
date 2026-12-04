import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface Account { id: number; accountNumber: string; holderName: string; type: string; balance: number; }
export interface Tx { id: number; fromAccount: string; toAccount: string; amount: number; status: string; createdAt: string; }

@Injectable({ providedIn: 'root' })
export class BankService {
  private accountsApi = 'http://localhost:8081/api/accounts';
  private txApi = 'http://localhost:8082/api/transactions';

  constructor(private http: HttpClient) {}

  getAccounts(): Observable<Account[]> { return this.http.get<Account[]>(this.accountsApi); }
  createAccount(holderName: string, type: string, initialDeposit: number): Observable<Account> {
    return this.http.post<Account>(this.accountsApi, { holderName, type, initialDeposit });
  }
  transfer(fromAccount: string, toAccount: string, amount: number): Observable<Tx> {
    return this.http.post<Tx>(this.txApi, { fromAccount, toAccount, amount });
  }
  getTransactions(): Observable<Tx[]> { return this.http.get<Tx[]>(this.txApi); }
}
