export type TransactionType = 'INCOME' | 'EXPENSE';

export interface Transaction {
  id: string;
  title: string;
  amount: number;
  type: TransactionType;
  category: string;
  date: string;
  note?: string;
  createdAt: string;
  updatedAt: string;
}

export interface DailyExpenditure {
  date: string;
  totalExpense: number;
  totalIncome: number;
}

export interface TransactionListResponse {
  data: Transaction[];
  total: number;
  totalIncome: number;
  totalExpense: number;
  balance: number;
  dailyExpenditure: DailyExpenditure[];
}

export interface TransactionResponse {
  data: Transaction;
}

export interface CreateTransactionPayload {
  title: string;
  amount: number;
  type: TransactionType;
  category: string;
  date: string;
  note?: string;
}

export interface UpdateTransactionPayload extends CreateTransactionPayload {}

export const CATEGORIES = ['Food', 'Transport', 'Shopping', 'Salary', 'Entertainment', 'Health', 'Other'];
