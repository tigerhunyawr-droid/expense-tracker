import { useCallback, useEffect, useState } from 'react';
import { api } from './api.js';
import ExpenseForm from './components/ExpenseForm.jsx';
import ExpenseList from './components/ExpenseList.jsx';
import MonthlyCharts from './components/MonthlyCharts.jsx';
import BudgetAlerts from './components/BudgetAlerts.jsx';

const MONTHS = [
  'January', 'February', 'March', 'April', 'May', 'June',
  'July', 'August', 'September', 'October', 'November', 'December',
];

const now = new Date();
const YEARS = [now.getFullYear() - 1, now.getFullYear(), now.getFullYear() + 1];

export default function App() {
  const [year, setYear] = useState(now.getFullYear());
  const [month, setMonth] = useState(now.getMonth() + 1);
  const [categories, setCategories] = useState([]);
  const [summary, setSummary] = useState(null);
  const [alerts, setAlerts] = useState([]);
  const [expenses, setExpenses] = useState([]);
  const [error, setError] = useState(null);
  const [saving, setSaving] = useState(false);

  const load = useCallback(async () => {
    try {
      setError(null);
      const [cats, sum, alts, exp] = await Promise.all([
        api.listCategories(),
        api.monthlySummary(year, month),
        api.budgetAlerts(year, month),
        api.listExpenses({
          from: `${year}-${String(month).padStart(2, '0')}-01`,
          to: `${year}-${String(month).padStart(2, '0')}-${new Date(year, month, 0).getDate()}`,
          size: 100,
        }),
      ]);
      setCategories(cats);
      setSummary(sum);
      setAlerts(alts);
      setExpenses(exp.content);
    } catch (err) {
      setError(err.message);
    }
  }, [year, month]);

  useEffect(() => {
    load();
  }, [load]);

  const addExpense = async (data) => {
    setSaving(true);
    try {
      await api.createExpense(data);
      await load();
    } catch (err) {
      setError(err.message);
    } finally {
      setSaving(false);
    }
  };

  const deleteExpense = async (id) => {
    try {
      await api.deleteExpense(id);
      await load();
    } catch (err) {
      setError(err.message);
    }
  };

  return (
    <div className="app">
      <header>
        <div>
          <h1>Expense Tracker</h1>
          <p className="subtitle">Where the month&apos;s money goes — and when a budget is about to run out.</p>
        </div>
        <div className="month-picker">
          <select value={month} onChange={(e) => setMonth(Number(e.target.value))} aria-label="Month">
            {MONTHS.map((name, index) => (
              <option key={name} value={index + 1}>{name}</option>
            ))}
          </select>
          <select value={year} onChange={(e) => setYear(Number(e.target.value))} aria-label="Year">
            {YEARS.map((y) => (
              <option key={y} value={y}>{y}</option>
            ))}
          </select>
          <a href={api.exportCsvUrl(year, month)}>
            <button type="button" className="secondary">Export CSV</button>
          </a>
        </div>
      </header>

      {error && <div className="error">{error}</div>}

      {summary && (
        <div className="cards">
          <div className="card">
            <h3>Total spent</h3>
            <div className="big">{Number(summary.totalSpent).toFixed(2)}</div>
            <div className="sub">{summary.expenseCount} expenses</div>
          </div>
          <div className="card">
            <h3>Average per day</h3>
            <div className="big">{Number(summary.averagePerDay).toFixed(2)}</div>
            <div className="sub">{MONTHS[month - 1]} {year}</div>
          </div>
          <div className="card">
            <h3>Top category</h3>
            <div className="big">{summary.topCategory || '—'}</div>
            <div className="sub">Highest spending category</div>
          </div>
        </div>
      )}

      {summary && <MonthlyCharts summary={summary} />}

      <div className="grid">
        <div className="panel">
          <h2>Add an expense</h2>
          <ExpenseForm categories={categories} onAdd={addExpense} disabled={saving} />
        </div>
        <div className="panel">
          <h2>Budget alerts</h2>
          <BudgetAlerts alerts={alerts} />
        </div>
      </div>

      <div className="panel">
        <h2>This month&apos;s expenses</h2>
        <ExpenseList expenses={expenses} onDelete={deleteExpense} />
      </div>
    </div>
  );
}
