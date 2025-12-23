import React, { useState, useEffect } from 'react';
import { useNavigate, useSearchParams } from 'react-router-dom';
import { caseService } from '../services/api';

const CaseList = () => {
  const [cases, setCases] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [searchParams, setSearchParams] = useSearchParams();
  const navigate = useNavigate();

  const [filters, setFilters] = useState({
    status: searchParams.get('status') || '',
    assigneeId: searchParams.get('assigneeId') || '',
    teamId: searchParams.get('teamId') || '',
    from: searchParams.get('from') || '',
    to: searchParams.get('to') || '',
  });

  useEffect(() => {
    fetchCases();
  }, [searchParams]);

  const fetchCases = async () => {
    try {
      setLoading(true);
      const params = {};
      
      if (searchParams.get('status')) params.status = searchParams.get('status');
      if (searchParams.get('assigneeId')) params.assigneeId = searchParams.get('assigneeId');
      if (searchParams.get('teamId')) params.teamId = searchParams.get('teamId');
      if (searchParams.get('from')) params.from = searchParams.get('from');
      if (searchParams.get('to')) params.to = searchParams.get('to');

      const response = await caseService.getAll(params);
      setCases(response.data || []);
      setError(null);
    } catch (err) {
      console.error('Error fetching cases:', err);
      setError('Failed to load cases. Please try again.');
    } finally {
      setLoading(false);
    }
  };

  const handleFilterChange = (e) => {
    const { name, value } = e.target;
    setFilters({ ...filters, [name]: value });
  };

  const applyFilters = () => {
    const params = new URLSearchParams();
    Object.keys(filters).forEach(key => {
      if (filters[key]) {
        params.set(key, filters[key]);
      }
    });
    setSearchParams(params);
  };

  const clearFilters = () => {
    setFilters({
      status: '',
      assigneeId: '',
      teamId: '',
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
        <h2>Fraud Cases</h2>
        <button className="btn btn-primary" onClick={() => navigate('/cases/new')}>
          + New Case
        </button>
      </div>

      {/* Filters */}
      <div className="card mb-4">
        <div className="card-body">
          <h5 className="card-title">Filters</h5>
          <div className="row g-3">
            <div className="col-md-3">
              <label className="form-label">Status</label>
              <select
                className="form-select"
                name="status"
                value={filters.status}
                onChange={handleFilterChange}
              >
                <option value="">All</option>
                <option value="OPEN">Open</option>
                <option value="UNDER_REVIEW">Under Review</option>
                <option value="RESOLVED">Resolved</option>
                <option value="CLOSED">Closed</option>
              </select>
            </div>
            <div className="col-md-3">
              <label className="form-label">Assignee ID</label>
              <input
                type="number"
                className="form-control"
                name="assigneeId"
                value={filters.assigneeId}
                onChange={handleFilterChange}
                placeholder="Assignee ID"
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
          {cases.length === 0 ? (
            <div className="text-center py-5">
              <p className="text-muted">No cases found</p>
              <button className="btn btn-primary" onClick={clearFilters}>
                Clear Filters
              </button>
            </div>
          ) : (
            <div className="table-responsive">
              <table className="table table-hover">
                <thead>
                  <tr>
                    <th>Case Number</th>
                    <th>Status</th>
                    <th>Type</th>
                    <th>Priority</th>
                    <th>Assignee</th>
                    <th>Created</th>
                    <th>Actions</th>
                  </tr>
                </thead>
                <tbody>
                  {cases.map((caseItem) => (
                    <tr key={caseItem.id}>
                      <td>
                        <strong>{caseItem.caseNumber || `CASE-${caseItem.id}`}</strong>
                      </td>
                      <td>
                        <span className={`badge bg-${getStatusColor(caseItem.status)}`}>
                          {caseItem.status}
                        </span>
                      </td>
                      <td>{caseItem.caseType || 'N/A'}</td>
                      <td>
                        <span className={`badge bg-${getPriorityColor(caseItem.priority)}`}>
                          {caseItem.priority || 'N/A'}
                        </span>
                      </td>
                      <td>
                        {caseItem.currentAssignee?.username || caseItem.currentAssignee?.id || 'Unassigned'}
                      </td>
                      <td>{formatDate(caseItem.createdAt)}</td>
                      <td>
                        <button
                          className="btn btn-sm btn-primary"
                          onClick={() => navigate(`/cases/${caseItem.id}`)}
                        >
                          View
                        </button>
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

const getStatusColor = (status) => {
  if (!status) return 'secondary';
  switch (status.toUpperCase()) {
    case 'OPEN':
      return 'warning';
    case 'UNDER_REVIEW':
      return 'info';
    case 'RESOLVED':
      return 'success';
    case 'CLOSED':
      return 'secondary';
    default:
      return 'primary';
  }
};

const getPriorityColor = (priority) => {
  if (!priority) return 'secondary';
  if (priority === 1) return 'danger';
  if (priority === 2) return 'warning';
  if (priority === 3) return 'info';
  return 'secondary';
};

export default CaseList;
