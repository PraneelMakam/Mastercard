import React, { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { caseService } from '../services/api';

const CaseDetail = () => {
  const { id } = useParams();
  const navigate = useNavigate();
  const [caseData, setCaseData] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [showStatusModal, setShowStatusModal] = useState(false);
  const [showAssignModal, setShowAssignModal] = useState(false);
  const [showNoteModal, setShowNoteModal] = useState(false);
  
  const [statusForm, setStatusForm] = useState({ status: '', comment: '' });
  const [assignForm, setAssignForm] = useState({ assigneeUserId: '', assignedByUserId: '', comment: '' });
  const [noteForm, setNoteForm] = useState({ authorUserId: '', text: '', visibility: 'INTERNAL' });

  useEffect(() => {
    fetchCase();
  }, [id]);

  const fetchCase = async () => {
    try {
      setLoading(true);
      const response = await caseService.getById(id);
      setCaseData(response.data);
      setError(null);
    } catch (err) {
      console.error('Error fetching case:', err);
      setError('Failed to load case details');
    } finally {
      setLoading(false);
    }
  };

  const handleStatusChange = async (e) => {
    e.preventDefault();
    try {
      await caseService.changeStatus(id, statusForm.status, statusForm.comment);
      setShowStatusModal(false);
      setStatusForm({ status: '', comment: '' });
      fetchCase();
    } catch (err) {
      alert('Failed to update status: ' + (err.response?.data?.message || err.message));
    }
  };

  const handleAssign = async (e) => {
    e.preventDefault();
    try {
      await caseService.assign(
        id,
        assignForm.assigneeUserId,
        assignForm.assignedByUserId,
        assignForm.comment
      );
      setShowAssignModal(false);
      setAssignForm({ assigneeUserId: '', assignedByUserId: '', comment: '' });
      fetchCase();
    } catch (err) {
      alert('Failed to assign case: ' + (err.response?.data?.message || err.message));
    }
  };

  const handleAddNote = async (e) => {
    e.preventDefault();
    try {
      await caseService.addNote(
        id,
        noteForm.authorUserId,
        noteForm.text,
        noteForm.visibility
      );
      setShowNoteModal(false);
      setNoteForm({ authorUserId: '', text: '', visibility: 'INTERNAL' });
      fetchCase();
    } catch (err) {
      alert('Failed to add note: ' + (err.response?.data?.message || err.message));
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

  if (error || !caseData) {
    return (
      <div className="container mt-4">
        <div className="alert alert-danger" role="alert">
          {error || 'Case not found'}
        </div>
        <button className="btn btn-secondary" onClick={() => navigate('/cases')}>
          Back to Cases
        </button>
      </div>
    );
  }

  return (
    <div className="container mt-4">
      <div className="d-flex justify-content-between align-items-center mb-4">
        <div>
          <button className="btn btn-outline-secondary mb-2" onClick={() => navigate('/cases')}>
            ← Back to Cases
          </button>
          <h2 className="mb-0">Case {caseData.caseNumber || `#${caseData.id}`}</h2>
        </div>
        <div>
          <button className="btn btn-warning me-2" onClick={() => setShowStatusModal(true)}>
            Change Status
          </button>
          <button className="btn btn-info me-2" onClick={() => setShowAssignModal(true)}>
            Assign Case
          </button>
          <button className="btn btn-success" onClick={() => setShowNoteModal(true)}>
            Add Note
          </button>
        </div>
      </div>

      <div className="row">
        <div className="col-md-8">
          <div className="card mb-4">
            <div className="card-header">
              <h5 className="mb-0">Case Details</h5>
            </div>
            <div className="card-body">
              <div className="row mb-3">
                <div className="col-md-6">
                  <strong>Status:</strong>
                  <span className={`badge bg-${getStatusColor(caseData.status)} ms-2`}>
                    {caseData.status}
                  </span>
                </div>
                <div className="col-md-6">
                  <strong>Priority:</strong>
                  <span className={`badge bg-${getPriorityColor(caseData.priority)} ms-2`}>
                    {caseData.priority}
                  </span>
                </div>
              </div>
              <div className="row mb-3">
                <div className="col-md-6">
                  <strong>Case Type:</strong> {caseData.caseType || 'N/A'}
                </div>
                <div className="col-md-6">
                  <strong>Severity:</strong> {caseData.severity || 'N/A'}
                </div>
              </div>
              <div className="row mb-3">
                <div className="col-md-6">
                  <strong>Opened By:</strong> {caseData.openedBy?.username || caseData.openedBy?.id || 'N/A'}
                </div>
                <div className="col-md-6">
                  <strong>Current Assignee:</strong> {caseData.currentAssignee?.username || caseData.currentAssignee?.id || 'Unassigned'}
                </div>
              </div>
              <div className="row mb-3">
                <div className="col-md-6">
                  <strong>Team:</strong> {caseData.team?.name || 'N/A'}
                </div>
                <div className="col-md-6">
                  <strong>Created:</strong> {formatDate(caseData.createdAt)}
                </div>
              </div>
              {caseData.closureReason && (
                <div className="row mb-3">
                  <div className="col-12">
                    <strong>Closure Reason:</strong> {caseData.closureReason}
                  </div>
                </div>
              )}
            </div>
          </div>
        </div>

        <div className="col-md-4">
          <div className="card">
            <div className="card-header">
              <h5 className="mb-0">Quick Actions</h5>
            </div>
            <div className="card-body">
              <button className="btn btn-primary w-100 mb-2" onClick={() => setShowStatusModal(true)}>
                Change Status
              </button>
              <button className="btn btn-info w-100 mb-2" onClick={() => setShowAssignModal(true)}>
                Assign Case
              </button>
              <button className="btn btn-success w-100 mb-2" onClick={() => setShowNoteModal(true)}>
                Add Note
              </button>
            </div>
          </div>
        </div>
      </div>

      {/* Status Change Modal */}
      {showStatusModal && (
        <div className="modal show d-block" tabIndex="-1" style={{ backgroundColor: 'rgba(0,0,0,0.5)' }}>
          <div className="modal-dialog">
            <div className="modal-content">
              <div className="modal-header">
                <h5 className="modal-title">Change Case Status</h5>
                <button type="button" className="btn-close" onClick={() => setShowStatusModal(false)}></button>
              </div>
              <form onSubmit={handleStatusChange}>
                <div className="modal-body">
                  <div className="mb-3">
                    <label className="form-label">New Status</label>
                    <select
                      className="form-select"
                      value={statusForm.status}
                      onChange={(e) => setStatusForm({ ...statusForm, status: e.target.value })}
                      required
                    >
                      <option value="">Select Status</option>
                      <option value="OPEN">Open</option>
                      <option value="UNDER_REVIEW">Under Review</option>
                      <option value="RESOLVED">Resolved</option>
                      <option value="CLOSED">Closed</option>
                    </select>
                  </div>
                  <div className="mb-3">
                    <label className="form-label">Comment</label>
                    <textarea
                      className="form-control"
                      rows="3"
                      value={statusForm.comment}
                      onChange={(e) => setStatusForm({ ...statusForm, comment: e.target.value })}
                      placeholder="Enter comment (optional)"
                    />
                  </div>
                </div>
                <div className="modal-footer">
                  <button type="button" className="btn btn-secondary" onClick={() => setShowStatusModal(false)}>
                    Cancel
                  </button>
                  <button type="submit" className="btn btn-primary">Update Status</button>
                </div>
              </form>
            </div>
          </div>
        </div>
      )}

      {/* Assign Modal */}
      {showAssignModal && (
        <div className="modal show d-block" tabIndex="-1" style={{ backgroundColor: 'rgba(0,0,0,0.5)' }}>
          <div className="modal-dialog">
            <div className="modal-content">
              <div className="modal-header">
                <h5 className="modal-title">Assign Case</h5>
                <button type="button" className="btn-close" onClick={() => setShowAssignModal(false)}></button>
              </div>
              <form onSubmit={handleAssign}>
                <div className="modal-body">
                  <div className="mb-3">
                    <label className="form-label">Assignee User ID</label>
                    <input
                      type="number"
                      className="form-control"
                      value={assignForm.assigneeUserId}
                      onChange={(e) => setAssignForm({ ...assignForm, assigneeUserId: e.target.value })}
                      required
                    />
                  </div>
                  <div className="mb-3">
                    <label className="form-label">Assigned By User ID</label>
                    <input
                      type="number"
                      className="form-control"
                      value={assignForm.assignedByUserId}
                      onChange={(e) => setAssignForm({ ...assignForm, assignedByUserId: e.target.value })}
                      required
                    />
                  </div>
                  <div className="mb-3">
                    <label className="form-label">Comment</label>
                    <textarea
                      className="form-control"
                      rows="3"
                      value={assignForm.comment}
                      onChange={(e) => setAssignForm({ ...assignForm, comment: e.target.value })}
                      placeholder="Enter comment (optional)"
                    />
                  </div>
                </div>
                <div className="modal-footer">
                  <button type="button" className="btn btn-secondary" onClick={() => setShowAssignModal(false)}>
                    Cancel
                  </button>
                  <button type="submit" className="btn btn-primary">Assign</button>
                </div>
              </form>
            </div>
          </div>
        </div>
      )}

      {/* Add Note Modal */}
      {showNoteModal && (
        <div className="modal show d-block" tabIndex="-1" style={{ backgroundColor: 'rgba(0,0,0,0.5)' }}>
          <div className="modal-dialog">
            <div className="modal-content">
              <div className="modal-header">
                <h5 className="modal-title">Add Note</h5>
                <button type="button" className="btn-close" onClick={() => setShowNoteModal(false)}></button>
              </div>
              <form onSubmit={handleAddNote}>
                <div className="modal-body">
                  <div className="mb-3">
                    <label className="form-label">Author User ID</label>
                    <input
                      type="number"
                      className="form-control"
                      value={noteForm.authorUserId}
                      onChange={(e) => setNoteForm({ ...noteForm, authorUserId: e.target.value })}
                      required
                    />
                  </div>
                  <div className="mb-3">
                    <label className="form-label">Note Text</label>
                    <textarea
                      className="form-control"
                      rows="4"
                      value={noteForm.text}
                      onChange={(e) => setNoteForm({ ...noteForm, text: e.target.value })}
                      required
                      placeholder="Enter note text"
                    />
                  </div>
                  <div className="mb-3">
                    <label className="form-label">Visibility</label>
                    <select
                      className="form-select"
                      value={noteForm.visibility}
                      onChange={(e) => setNoteForm({ ...noteForm, visibility: e.target.value })}
                    >
                      <option value="INTERNAL">Internal</option>
                      <option value="EXTERNAL">External</option>
                    </select>
                  </div>
                </div>
                <div className="modal-footer">
                  <button type="button" className="btn btn-secondary" onClick={() => setShowNoteModal(false)}>
                    Cancel
                  </button>
                  <button type="submit" className="btn btn-primary">Add Note</button>
                </div>
              </form>
            </div>
          </div>
        </div>
      )}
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

export default CaseDetail;

