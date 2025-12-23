import React, { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import { caseService, transactionService } from '../services/api';

const Dashboard = () => {
  const [stats, setStats] = useState({
    openCases: 0,
    underReviewCases: 0,
    totalTransactions: 0,
    potentialFraudTransactions: 0,
  });
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  useEffect(() => {
    fetchStats();
  }, []);

  const fetchStats = async () => {
    try {
      setLoading(true);
      
      // Fetch open cases
      const openCasesRes = await caseService.getAll({ status: 'OPEN' });
      const openCases = openCasesRes.data?.length || 0;
      
      // Fetch under review cases
      const reviewCasesRes = await caseService.getAll({ status: 'UNDER_REVIEW' });
      const reviewCases = reviewCasesRes.data?.length || 0;
      
      // Fetch potential fraud transactions
      const fraudTxnRes = await transactionService.getAll({ onlyPotentialFraud: true });
      const fraudTransactions = fraudTxnRes.data?.length || 0;
      
      // Fetch all transactions (limited)
      const allTxnRes = await transactionService.getAll({});
      const totalTransactions = allTxnRes.data?.length || 0;

      setStats({
        openCases,
        underReviewCases: reviewCases,
        totalTransactions,
        potentialFraudTransactions: fraudTransactions,
      });
      setError(null);
    } catch (err) {
      console.error('Error fetching stats:', err);
      setError('Failed to load dashboard statistics');
    } finally {
      setLoading(false);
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

  if (error) {
    return (
      <div className="container mt-4">
        <div className="alert alert-warning" role="alert">
          {error}
        </div>
      </div>
    );
  }

  return (
    <div className="container mt-4">
      <h1 className="mb-4">Fraud Detection Dashboard</h1>
      
      <div className="row g-4 mb-4">
        <div className="col-md-3">
          <div className="card text-white bg-warning">
            <div className="card-body">
              <h5 className="card-title">Open Cases</h5>
              <h2 className="mb-0">{stats.openCases}</h2>
              <Link to="/cases?status=OPEN" className="text-white text-decoration-none">
                View all →
              </Link>
            </div>
          </div>
        </div>
        
        <div className="col-md-3">
          <div className="card text-white bg-info">
            <div className="card-body">
              <h5 className="card-title">Under Review</h5>
              <h2 className="mb-0">{stats.underReviewCases}</h2>
              <Link to="/cases?status=UNDER_REVIEW" className="text-white text-decoration-none">
                View all →
              </Link>
            </div>
          </div>
        </div>
        
        <div className="col-md-3">
          <div className="card text-white bg-danger">
            <div className="card-body">
              <h5 className="card-title">Potential Fraud</h5>
              <h2 className="mb-0">{stats.potentialFraudTransactions}</h2>
              <Link to="/transactions?onlyPotentialFraud=true" className="text-white text-decoration-none">
                View all →
              </Link>
            </div>
          </div>
        </div>
        
        <div className="col-md-3">
          <div className="card text-white bg-primary">
            <div className="card-body">
              <h5 className="card-title">Total Transactions</h5>
              <h2 className="mb-0">{stats.totalTransactions}</h2>
              <Link to="/transactions" className="text-white text-decoration-none">
                View all →
              </Link>
            </div>
          </div>
        </div>
      </div>

      <div className="row">
        <div className="col-md-6">
          <div className="card">
            <div className="card-header">
              <h5 className="mb-0">Quick Actions</h5>
            </div>
            <div className="card-body">
              <Link to="/cases" className="btn btn-primary me-2 mb-2">
                View All Cases
              </Link>
              <Link to="/transactions" className="btn btn-secondary me-2 mb-2">
                View Transactions
              </Link>
              <Link to="/transactions?onlyPotentialFraud=true" className="btn btn-danger mb-2">
                Review Fraud Alerts
              </Link>
            </div>
          </div>
        </div>
        
        <div className="col-md-6">
          <div className="card">
            <div className="card-header">
              <h5 className="mb-0">Recent Activity</h5>
            </div>
            <div className="card-body">
              <p className="text-muted">Activity feed coming soon...</p>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};

export default Dashboard;

