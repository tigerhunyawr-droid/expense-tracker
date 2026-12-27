// The month's expenses, newest first, with a delete button per row.
export default function ExpenseList({ expenses, onDelete }) {
  if (expenses.length === 0) {
    return <p>No expenses recorded this month yet.</p>;
  }
  return (
    <table>
      <thead>
        <tr>
          <th>Date</th>
          <th>Description</th>
          <th>Category</th>
          <th>Paid by</th>
          <th>Amount</th>
          <th></th>
        </tr>
      </thead>
      <tbody>
        {expenses.map((expense) => (
          <tr key={expense.id}>
            <td>{expense.date}</td>
            <td>{expense.description}</td>
            <td>{expense.categoryName}</td>
            <td>{expense.paymentMethod}</td>
            <td className="amount">{Number(expense.amount).toFixed(2)}</td>
            <td>
              <button
                type="button"
                className="danger"
                onClick={() => onDelete(expense.id)}
                aria-label={`Delete ${expense.description}`}
              >
                Delete
              </button>
            </td>
          </tr>
        ))}
      </tbody>
    </table>
  );
}
