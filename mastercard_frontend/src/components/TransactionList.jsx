import React, { useState, useEffect } from 'react';
import { useNavigate, useSearchParams } from 'react-router-dom';
import { transactionService } from '../services/api';

const TransactionList = () => {
  const [transactions, setTransactions] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [searchParams, setSearchParams] = useSearchParams();
  const navigate = useNavigate();

  const [filters, setFilters] = useState({
    cardToken: searchParams.get('cardToken') || '',
    onlyPotentialFraud: searchParams.get('onlyPotentialFraud') === 'true',
    from: searchParams.get('from') || '',
    to: searchParams.get('to') || '',
  });

  useEffect(() => {
    fetchTransactions();
  }, [searchParams]);

  const fetchTransactions = async () => {
    try {
      setLoading(true);
      const params = {};
      
      if (searchParams.get('cardToken')) params.cardToken = searchParams.get('cardToken');
      if (searchParams.get('onlyPotentialFraud') === 'true') params.onlyPotentialFraud = true;
      if (searchParams.get('from')) params.from = searchParams.get('from');
      if (searchParams.get('to')) params.to = searchParams.get('to');

      const response = await transactionService.getAll(params);
      setTransactions(response.data || []);
      setError(null);
    } catch (err) {
      console.error('Error fetching transactions:', err);
      setError('Failed to load transactions. Please try again.');
    } finally {
      setLoading(false);
    }
  };

  const handleFilterChange = (e) => {
    const { name, value, type, checked } = e.target;
    setFilters({
      ...filters,
      [name]: type === 'checkbox' ? checked : value,
    });
  };

  const applyFilters = () => {
    const params = new URLSearchParams();
    if (filters.cardToken) params.set('cardToken', filters.cardToken);
    if (filters.onlyPotentialFraud) params.set('onlyPotentialFraud', 'true');
    if (filters.from) params.set('from', filters.from);
    if (filters.to) params.set('to', filters.to);
    setSearchParams(params);
  };

  const clearFilters = () => {
    setFilters({
      cardToken: '',
      onlyPotentialFraud: false,
      from: '',
      to: '',
    });
    setSearchParams({});
  };

  const formatDate = (dateString) => {
    if (!dateString) return 'N/A';
    try {
      return new Date(dateString).toLocaleString();
    } catch {
      return dateString;
    }
  };

  const formatCurrency = (amount, currency) => {
    if (!amount) return 'N/A';
    try {
      return new Intl.NumberFormat('en-US', {
        style: 'currency',
        currency: currency || 'USD',
      }).format(amount);
    } catch {
      return `${amount} ${currency || ''}`;
    }
  };

  if (loading) {
    return (
      <div className="container mt-4">
        <div className="text-center">
          <div className="spinner-border text-primary" role="status">
            <span className="visually-hidden">Loading...</span>
          </div>
        </div>
      </div>
    );
  }

  return (
    <div className="container mt-4">
      <div className="d-flex justify-content-between align-items-center mb-4">
        <h2>Transactions</h2>
      </div>

      {/* Filters */}
      <div className="card mb-4">
        <div className="card-body">
          <h5 className="card-title">Filters</h5>
          <div className="row g-3">
            <div className="col-md-3">
              <label className="form-label">Card Token</label>
              <input
                type="text"
                className="form-control"
                name="cardToken"
                value={filters.cardToken}
                onChange={handleFilterChange}
                placeholder="Card Token"
              />
            </div>
            <div className="col-md-2">
              <label className="form-label">From Date</label>
              <input
                type="date"
                className="form-control"
                name="from"
                value={filters.from}
                onChange={handleFilterChange}
              />
            </div>
            <div className="col-md-2">
              <label className="form-label">To Date</label>
              <input
                type="date"
                className="form-control"
                name="to"
                value={filters.to}
                onChange={handleFilterChange}
              />
            </div>
            <div className="col-md-2 d-flex align-items-end">
              <div className="form-check">
                <input
                  className="form-check-input"
                  type="checkbox"
                  name="onlyPotentialFraud"
                  checked={filters.onlyPotentialFraud}
                  onChange={handleFilterChange}
                  id="fraudCheck"
                />
                <label className="form-check-label" htmlFor="fraudCheck">
                  Potential Fraud Only
                </label>
              </div>
            </div>
            <div className="col-md-3 d-flex align-items-end">
              <button className="btn btn-primary me-2" onClick={applyFilters}>
                Apply
              </button>
              <button className="btn btn-outline-secondary" onClick={clearFilters}>
                Clear
              </button>
            </div>
          </div>
        </div>
      </div>

      {error && (
        <div className="alert alert-danger" role="alert">
          {error}
        </div>
      )}

      <div className="card">
        <div className="card-body">
          {transactions.length === 0 ? (
            <div className="text-center py-5">
              <p className="text-muted">No transactions found</p>
              <button className="btn btn-primary" onClick={clearFilters}>
                Clear Filters
              </button>
            </div>
          ) : (
            <div className="table-responsive">
              <table className="table table-hover">
                <thead>
                  <tr>
                    <th>Transaction ID</th>
                    <th>External Txn ID</th>
                    <th>Amount</th>
                    <th>Currency</th>
                    <th>Fraud Score</th>
                    <th>Potential Fraud</th>
                    <th>Status</th>
                    <th>Timestamp</th>
                    <th>Actions</th>
                  </tr>
                </thead>
                <tbody>
                  {transactions.map((txn) => (
                    <tr key={txn.id}>
                      <td>{txn.id}</td>
                      <td>{txn.externalTxnId || 'N/A'}</td>
                      <td>{formatCurrency(txn.amount, txn.currency)}</td>
                      <td>{txn.currency || 'N/A'}</td>
                      <td>
                        {txn.fraudScore ? (
                          <span className={`badge bg-${txn.fraudScore > 70 ? 'danger' : txn.fraudScore > 40 ? 'warning' : 'success'}`}>
                            {txn.fraudScore}
                          </span>
                        ) : 'N/A'}
                      </td>
                      <td>
                        {txn.isPotentialFraud ? (
                          <span className="badge bg-danger">Yes</span>
                        ) : (
                          <span className="badge bg-success">No</span>
                        )}
                      </td>
                      <td>{txn.status || 'N/A'}</td>
                      <td>{formatDate(txn.txnTimestamp)}</td>
                      <td>
                        <button
                          className="btn btn-sm btn-primary me-1"
                          onClick={() => navigate(`/transactions/${txn.id}`)}
                        >
                          View
                        </button>
                        {txn.isPotentialFraud && (
                          <button
                            className="btn btn-sm btn-warning"
                            onClick={() => navigate(`/transactions/${txn.id}?createCase=true`)}
                          >
                            Create Case
                          </button>
                        )}
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </div>
      </div>
    </div>
  );
};

export default TransactionList;

