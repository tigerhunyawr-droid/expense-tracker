import {
  Bar,
  BarChart,
  Cell,
  Pie,
  PieChart,
  ResponsiveContainer,
  Tooltip,
  XAxis,
  YAxis,
} from 'recharts';

// Two charts for the monthly summary: spending per category (pie) and
// spending per day (bars). Both read straight from the summary endpoint,
// which zero-fills days with no spending.
export default function MonthlyCharts({ summary }) {
  const pieData = summary.byCategory.filter((c) => Number(c.total) > 0);
  const barData = summary.dailyTotals.map((d) => ({
    day: Number(d.date.slice(8, 10)),
    total: Number(d.total),
  }));

  return (
    <div className="grid">
      <div className="panel">
        <h2>Spending by category</h2>
        {pieData.length === 0 ? (
          <p>No spending this month yet.</p>
        ) : (
          <ResponsiveContainer width="100%" height={260}>
            <PieChart>
              <Pie data={pieData} dataKey="total" nameKey="categoryName" outerRadius={90}>
                {pieData.map((entry) => (
                  <Cell key={entry.categoryId} fill={entry.color} />
                ))}
              </Pie>
              <Tooltip formatter={(value) => Number(value).toFixed(2)} />
            </PieChart>
          </ResponsiveContainer>
        )}
      </div>
      <div className="panel">
        <h2>Spending per day</h2>
        <ResponsiveContainer width="100%" height={260}>
          <BarChart data={barData}>
            <XAxis dataKey="day" />
            <YAxis />
            <Tooltip formatter={(value) => Number(value).toFixed(2)} />
            <Bar dataKey="total" fill="#264653" />
          </BarChart>
        </ResponsiveContainer>
      </div>
    </div>
  );
}
