import React, { useEffect, useState, useCallback } from 'react';
import api from '../services/api';
import SortableTable from '../components/SortableTable';
import { validateName, validateEmail, validateAddress, validatePassword } from '../utils/validation';

const ROLES = ['SYSTEM_ADMIN', 'NORMAL_USER', 'STORE_OWNER'];

export default function AdminUsers() {
  const [users, setUsers] = useState([]);
  const [filters, setFilters] = useState({ name: '', email: '', address: '', role: '' });
  const [sortBy, setSortBy] = useState('name');
  const [sortDir, setSortDir] = useState('asc');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  const [showForm, setShowForm] = useState(false);
  const [form, setForm] = useState({ name: '', email: '', address: '', password: '', role: 'NORMAL_USER' });
  const [formErrors, setFormErrors] = useState({});
  const [formError, setFormError] = useState('');
  const [formSuccess, setFormSuccess] = useState('');
  const [submitting, setSubmitting] = useState(false);

  const [selectedUser, setSelectedUser] = useState(null);

  const fetchUsers = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      const response = await api.get('/admin/users', {
        params: {
          name: filters.name || undefined,
          email: filters.email || undefined,
          address: filters.address || undefined,
          role: filters.role || undefined,
          sortBy,
          sortDir,
        },
      });
      setUsers(response.data);
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to load users');
    } finally {
      setLoading(false);
    }
  }, [filters, sortBy, sortDir]);

  useEffect(() => {
    fetchUsers();
  }, [fetchUsers]);

  const handleSort = (key, dir) => {
    setSortBy(key);
    setSortDir(dir);
  };

  const handleFilterChange = (e) => {
    setFilters({ ...filters, [e.target.name]: e.target.value });
  };

  const handleFormChange = (e) => {
    setForm({ ...form, [e.target.name]: e.target.value });
  };

  const validateForm = () => {
    const errors = {
      name: validateName(form.name),
      email: validateEmail(form.email),
      address: validateAddress(form.address),
      password: validatePassword(form.password),
    };
    setFormErrors(errors);
    return Object.values(errors).every((v) => !v);
  };

  const handleCreateUser = async (e) => {
    e.preventDefault();
    setFormError('');
    setFormSuccess('');

    if (!validateForm()) return;

    setSubmitting(true);
    try {
      await api.post('/admin/users', form);
      setFormSuccess('User created successfully');
      setForm({ name: '', email: '', address: '', password: '', role: 'NORMAL_USER' });
      fetchUsers();
    } catch (err) {
      setFormError(err.response?.data?.message || 'Failed to create user');
    } finally {
      setSubmitting(false);
    }
  };

  const viewDetails = async (id) => {
    try {
      const response = await api.get(`/admin/users/${id}`);
      setSelectedUser(response.data);
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to load user details');
    }
  };

  const columns = [
    { key: 'name', label: 'Name', sortable: true },
    { key: 'email', label: 'Email', sortable: true },
    { key: 'address', label: 'Address', sortable: true },
    { key: 'role', label: 'Role', sortable: true },
    { key: 'actions', label: '', sortable: false },
  ];

  return (
    <div className="container">
      <h2>Users</h2>

      <div className="card">
        <button className="primary" onClick={() => setShowForm(!showForm)}>
          {showForm ? 'Cancel' : '+ Add New User'}
        </button>

        {showForm && (
          <form onSubmit={handleCreateUser} style={{ marginTop: 16 }}>
            <div>
              <label>Name (20-60 characters)</label>
              <input name="name" value={form.name} onChange={handleFormChange} required />
              {formErrors.name && <div className="error">{formErrors.name}</div>}
            </div>
            <div>
              <label>Email</label>
              <input type="email" name="email" value={form.email} onChange={handleFormChange} required />
              {formErrors.email && <div className="error">{formErrors.email}</div>}
            </div>
            <div>
              <label>Address (max 400 characters)</label>
              <input name="address" value={form.address} onChange={handleFormChange} required />
              {formErrors.address && <div className="error">{formErrors.address}</div>}
            </div>
            <div>
              <label>Password (8-16 chars, 1 uppercase, 1 special char)</label>
              <input type="password" name="password" value={form.password} onChange={handleFormChange} required />
              {formErrors.password && <div className="error">{formErrors.password}</div>}
            </div>
            <div>
              <label>Role</label>
              <select name="role" value={form.role} onChange={handleFormChange}>
                {ROLES.map((r) => (
                  <option key={r} value={r}>{r.replace('_', ' ')}</option>
                ))}
              </select>
            </div>
            {formError && <div className="error">{formError}</div>}
            {formSuccess && <div className="success">{formSuccess}</div>}
            <button type="submit" className="primary" disabled={submitting}>
              {submitting ? 'Creating...' : 'Create User'}
            </button>
          </form>
        )}
      </div>

      <div className="filters card">
        <div>
          <label>Filter by Name</label>
          <input name="name" value={filters.name} onChange={handleFilterChange} />
        </div>
        <div>
          <label>Filter by Email</label>
          <input name="email" value={filters.email} onChange={handleFilterChange} />
        </div>
        <div>
          <label>Filter by Address</label>
          <input name="address" value={filters.address} onChange={handleFilterChange} />
        </div>
        <div>
          <label>Filter by Role</label>
          <select name="role" value={filters.role} onChange={handleFilterChange}>
            <option value="">All Roles</option>
            {ROLES.map((r) => (
              <option key={r} value={r}>{r.replace('_', ' ')}</option>
            ))}
          </select>
        </div>
      </div>

      {error && <div className="error">{error}</div>}

      <div className="card">
        {loading ? (
          <p>Loading...</p>
        ) : (
          <SortableTable
            columns={columns}
            data={users}
            sortBy={sortBy}
            sortDir={sortDir}
            onSort={handleSort}
            renderRow={(u) => (
              <tr key={u.id}>
                <td>{u.name}</td>
                <td>{u.email}</td>
                <td>{u.address}</td>
                <td>{u.role.replace('_', ' ')}</td>
                <td>
                  <button className="secondary" onClick={() => viewDetails(u.id)}>View</button>
                </td>
              </tr>
            )}
          />
        )}
      </div>

      {selectedUser && (
        <div className="card">
          <h3>User Details</h3>
          <p><strong>Name:</strong> {selectedUser.name}</p>
          <p><strong>Email:</strong> {selectedUser.email}</p>
          <p><strong>Address:</strong> {selectedUser.address}</p>
          <p><strong>Role:</strong> {selectedUser.role.replace('_', ' ')}</p>
          {selectedUser.role === 'STORE_OWNER' && (
            <p><strong>Store Rating:</strong> {selectedUser.rating != null ? selectedUser.rating.toFixed(1) : 'N/A'} / 5</p>
          )}
          <button className="secondary" onClick={() => setSelectedUser(null)}>Close</button>
        </div>
      )}
    </div>
  );
}
