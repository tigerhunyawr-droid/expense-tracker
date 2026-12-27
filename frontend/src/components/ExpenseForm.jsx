import { useState } from 'react';

// Form for adding one expense. The category list comes from the API;
// the date defaults to today.
export default function ExpenseForm({ categories, onAdd, disabled }) {
  const today = new Date().toISOString().slice(0, 10);
  const [amount, setAmount] = useState('');
  const [description, setDescription] = useState('');
  const [date, setDate] = useState(today);
  const [categoryId, setCategoryId] = useState('');
  const [paymentMethod, setPaymentMethod] = useState('CASH');
  const [notes, setNotes] = useState('');

  const submit = (event) => {
    event.preventDefault();
    onAdd({
      amount: Number(amount),
      description,
      date,
      categoryId,
      paymentMethod,
      notes: notes || null,
    });
    setAmount('');
    setDescription('');
    setNotes('');
  };

  return (
    <form className="add-expense" onSubmit={submit}>
      <div>
        <label htmlFor="amount">Amount</label>
        <input
          id="amount"
          type="number"
          min="0.01"
          step="0.01"
          required
          value={amount}
          onChange={(e) => setAmount(e.target.value)}
          placeholder="250"
        />
      </div>
      <div>
        <label htmlFor="date">Date</label>
        <input
          id="date"
          type="date"
          required
          value={date}
          onChange={(e) => setDate(e.target.value)}
        />
      </div>
      <div className="full">
        <label htmlFor="description">Description</label>
        <input
          id="description"
          type="text"
          required
          maxLength={200}
          value={description}
          onChange={(e) => setDescription(e.target.value)}
          placeholder="Lunch at the mess"
        />
      </div>
      <div>
        <label htmlFor="category">Category</label>
        <select
          id="category"
          required
          value={categoryId}
          onChange={(e) => setCategoryId(e.target.value)}
        >
          <option value="">Choose a category</option>
          {categories.map((c) => (
            <option key={c.id} value={c.id}>
              {c.name}
            </option>
          ))}
        </select>
      </div>
      <div>
        <label htmlFor="paymentMethod">Paid by</label>
        <select
          id="paymentMethod"
          value={paymentMethod}
          onChange={(e) => setPaymentMethod(e.target.value)}
        >
          <option value="CASH">Cash</option>
          <option value="CARD">Card</option>
          <option value="BANK_TRANSFER">Bank transfer</option>
          <option value="ONLINE">Online</option>
        </select>
      </div>
      <div className="full">
        <label htmlFor="notes">Notes (optional)</label>
        <input
          id="notes"
          type="text"
          maxLength={500}
          value={notes}
          onChange={(e) => setNotes(e.target.value)}
          placeholder="Anything worth remembering"
        />
      </div>
      <div className="full">
        <button type="submit" disabled={disabled || categories.length === 0}>
          Add expense
        </button>
      </div>
    </form>
  );
}
