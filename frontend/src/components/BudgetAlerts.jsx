// Budget alerts: one card per category that has a budget, with a progress
// bar and the remaining amount. Exceeded budgets are highlighted.
export default function BudgetAlerts({ alerts }) {
  if (alerts.length === 0) {
    return <p>No budgets set yet — add a monthly budget to a category to get alerts.</p>;
  }
  return (
    <div>
      {alerts.map((alert) => {
        const percent = Math.min(Number(alert.percentUsed), 100);
        const barColor =
          alert.level === 'EXCEEDED'
            ? '#dc2626'
            : alert.level === 'WARNING'
              ? '#d97706'
              : '#16a34a';
        return (
          <div key={alert.categoryId}>
            <div className="budget-row">
              <span>
                {alert.categoryName} — {Number(alert.spent).toFixed(2)} of{' '}
                {Number(alert.budget).toFixed(2)}
              </span>
              <span>{Number(alert.percentUsed).toFixed(0)}%</span>
            </div>
            <div className="progress">
              <div style={{ width: `${percent}%`, background: barColor }} />
            </div>
            <div className={`alert ${alert.level}`}>{alert.message}</div>
          </div>
        );
      })}
    </div>
  );
}
