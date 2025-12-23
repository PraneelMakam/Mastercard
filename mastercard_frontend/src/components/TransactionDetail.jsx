import React, { useState, useEffect } from 'react';
import { useParams, useNavigate, useSearchParams } from 'react-router-dom';
import { transactionService, caseService } from '../services/api';

const TransactionDetail = () => {
  const { id } = useParams();
  const navigate = useNavigate();
  const [searchParams] = useSearchParams();
  const [transaction, setTransaction] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [showCreateCaseModal, setShowCreateCaseModal] = useState(false);
  const [createCaseForm, setCreateCaseForm] = useState({
    caseType: '',
    priority: '',
  });

  useEffect(() => {
    fetchTransaction();
    if (searchParams.get('createCase') === 'true') {
      setShowCreateCaseModal(true);
    }
  }, [id]);

  const fetchTransaction = async () => {
    try {
      setLoading(true);
      const response = await transactionService.getById(id);
      setTransaction(response.data);
      setError(null);
    } catch (err) {
      console.error('Error fetching transaction:', err);
      setError('Failed to load transaction details');
    } finally {
      setLoading(false);
    }
  };

  const handleCreateCase = async (e) => {
    e.preventDefault();
    try {
      const response = await caseService.openFromTransaction(
        id,
        createCaseForm.caseType,
        parseInt(createCaseForm.priority)
      );
      alert('Case created successfully!');
      setShowCreateCaseModal(false);
      navigate(`/cases/${response.data.id}`);
    } catch (err) {
      alert('Failed to create case: ' + (err.response?.data?.message || err.message));
    }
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

  if (error || !transaction) {
    return (
      <div className="container mt-4">
        <div className="alert alert-danger" role="alert">
          {error || 'Transaction not found'}
        </div>
        <button className="btn btn-secondary" onClick={() => navigate('/transactions')}>
          Back to Transactions
        </button>
      </div>
    );
  }

  return (
    <div className="container mt-4">
      <div className="d-flex justify-content-between align-items-center mb-4">
        <div>
          <button className="btn btn-outline-secondary mb-2" onClick={() => navigate('/transactions')}>
            ← Back to Transactions
          </button>
          <h2 className="mb-0">Transaction #{transaction.id}</h2>
        </div>
        {transaction.isPotentialFraud && (
          <button className="btn btn-warning" onClick={() => setShowCreateCaseModal(true)}>
            Create Case from Transaction
          </button>
        )}
      </div>

      <div className="row">
        <div className="col-md-8">
          <div className="card mb-4">
            <div className="card-header">
              <h5 className="mb-0">Transaction Details</h5>
            </div>
            <div className="card-body">
              <div className="row mb-3">
                <div className="col-md-6">
                  <strong>Transaction ID:</strong> {transaction.id}
                </div>
                <div className="col-md-6">
                  <strong>External Transaction ID:</strong> {transaction.externalTxnId || 'N/A'}
                </div>
              </div>
              <div className="row mb-3">
                <div className="col-md-6">
                  <strong>Amount:</strong> {formatCurrency(transaction.amount, transaction.currency)}
                </div>
                <div className="col-md-6">
                  <strong>Currency:</strong> {transaction.currency || 'N/A'}
                </div>
              </div>
              <div className="row mb-3">
                <div className="col-md-6">
                  <strong>Card Token:</strong> {transaction.cardToken || 'N/A'}
                </div>
                <div className="col-md-6">
                  <strong>Channel:</strong> {transaction.channel || 'N/A'}
                </div>
              </div>
              <div className="row mb-3">
                <div className="col-md-6">
                  <strong>Status:</strong> {transaction.status || 'N/A'}
                </div>
                <div className="col-md-6">
                  <strong>Transaction Timestamp:</strong> {formatDate(transaction.txnTimestamp)}
                </div>
              </div>
              <div className="row mb-3">
                <div className="col-md-6">
                  <strong>Fraud Score:</strong>
                  {transaction.fraudScore ? (
                    <span className={`badge bg-${transaction.fraudScore > 70 ? 'danger' : transaction.fraudScore > 40 ? 'warning' : 'success'} ms-2`}>
                      {transaction.fraudScore}
                    </span>
                  ) : (
                    <span className="ms-2">N/A</span>
                  )}
                </div>
                <div className="col-md-6">
                  <strong>Fraud Model Version:</strong> {transaction.fraudModelVersion || 'N/A'}
                </div>
              </div>
              <div className="row mb-3">
                <div className="col-12">
                  <strong>Potential Fraud:</strong>
                  {transaction.isPotentialFraud ? (
                    <span className="badge bg-danger ms-2">Yes</span>
                  ) : (
                    <span className="badge bg-success ms-2">No</span>
                  )}
                </div>
              </div>
              {transaction.cardholder && (
                <div className="row mb-3">
                  <div className="col-md-6">
                    <strong>Cardholder ID:</strong> {transaction.cardholder.id || 'N/A'}
                  </div>
                  <div className="col-md-6">
                    <strong>Cardholder Name:</strong> {transaction.cardholder.name || 'N/A'}
                  </div>
                </div>
              )}
              {transaction.merchant && (
                <div className="row mb-3">
                  <div className="col-md-6">
                    <strong>Merchant ID:</strong> {transaction.merchant.id || 'N/A'}
                  </div>
                  <div className="col-md-6">
                    <strong>Merchant Name:</strong> {transaction.merchant.name || 'N/A'}
                  </div>
                </div>
              )}
              <div className="row">
                <div className="col-md-6">
                  <strong>Created At:</strong> {formatDate(transaction.createdAt)}
                </div>
              </div>
            </div>
          </div>
        </div>

        <div className="col-md-4">
          <div className="card">
            <div className="card-header">
              <h5 className="mb-0">Quick Actions</h5>
            </div>
            <div className="card-body">
              {transaction.isPotentialFraud && (
                <button className="btn btn-warning w-100 mb-2" onClick={() => setShowCreateCaseModal(true)}>
                  Create Case
                </button>
              )}
              <button className="btn btn-secondary w-100" onClick={() => navigate('/transactions')}>
                View All Transactions
              </button>
            </div>
          </div>
        </div>
      </div>

      {/* Create Case Modal */}
      {showCreateCaseModal && (
        <div className="modal show d-block" tabIndex="-1" style={{ backgroundColor: 'rgba(0,0,0,0.5)' }}>
          <div className="modal-dialog">
            <div className="modal-content">
              <div className="modal-header">
                <h5 className="modal-title">Create Case from Transaction</h5>
                <button type="button" className="btn-close" onClick={() => setShowCreateCaseModal(false)}></button>
              </div>
              <form onSubmit={handleCreateCase}>
                <div className="modal-body">
                  <div className="mb-3">
                    <label className="form-label">Case Type</label>
                    <input
                      type="text"
                      className="form-control"
                      value={createCaseForm.caseType}
                      onChange={(e) => setCreateCaseForm({ ...createCaseForm, caseType: e.target.value })}
                      required
                      placeholder="e.g., FRAUD_INVESTIGATION"
                    />
                  </div>
                  <div className="mb-3">
                    <label className="form-label">Priority</label>
                    <select
                      className="form-select"
                      value={createCaseForm.priority}
                      onChange={(e) => setCreateCaseForm({ ...createCaseForm, priority: e.target.value })}
                      required
                    >
                      <option value="">Select Priority</option>
                      <option value="1">1 - High</option>
                      <option value="2">2 - Medium</option>
                      <option value="3">3 - Low</option>
                    </select>
                  </div>
                </div>
                <div className="modal-footer">
                  <button type="button" className="btn btn-secondary" onClick={() => setShowCreateCaseModal(false)}>
                    Cancel
                  </button>
                  <button type="submit" className="btn btn-primary">Create Case</button>
                </div>
              </form>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};

export default TransactionDetail;

