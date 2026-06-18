import React, { useEffect, useState, useCallback } from 'react';
import api from '../services/api';
import SortableTable from '../components/SortableTable';
import { validateEmail, validateAddress, validateStoreName } from '../utils/validation';

export default function AdminStores() {
  const [stores, setStores] = useState([]);
  const [filters, setFilters] = useState({ name: '', email: '', address: '' });
  const [sortBy, setSortBy] = useState('name');
  const [sortDir, setSortDir] = useState('asc');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  const [showForm, setShowForm] = useState(false);
  const [form, setForm] = useState({ name: '', email: '', address: '', ownerId: '' });
  const [formErrors, setFormErrors] = useState({});
  const [formError, setFormError] = useState('');
  const [formSuccess, setFormSuccess] = useState('');
  const [submitting, setSubmitting] = useState(false);

  const fetchStores = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      const response = await api.get('/admin/stores', {
        params: {
          name: filters.name || undefined,
          email: filters.email || undefined,
          address: filters.address || undefined,
          sortBy,
          sortDir,
        },
      });
      setStores(response.data);
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to load stores');
    } finally {
      setLoading(false);
    }
  }, [filters, sortBy, sortDir]);

  useEffect(() => {
    fetchStores();
  }, [fetchStores]);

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
      name: validateStoreName(form.name),
      email: validateEmail(form.email),
      address: validateAddress(form.address),
    };
    setFormErrors(errors);
    return Object.values(errors).every((v) => !v);
  };

  const handleCreateStore = async (e) => {
    e.preventDefault();
    setFormError('');
    setFormSuccess('');

    if (!validateForm()) return;

    setSubmitting(true);
    try {
      const payload = {
        name: form.name,
        email: form.email,
        address: form.address,
        ownerId: form.ownerId ? Number(form.ownerId) : null,
      };
      await api.post('/admin/stores', payload);
      setFormSuccess('Store created successfully');
      setForm({ name: '', email: '', address: '', ownerId: '' });
      fetchStores();
    } catch (err) {
      setFormError(err.response?.data?.message || 'Failed to create store');
    } finally {
      setSubmitting(false);
    }
  };

  const columns = [
    { key: 'name', label: 'Name', sortable: true },
    { key: 'email', label: 'Email', sortable: true },
    { key: 'address', label: 'Address', sortable: true },
    { key: 'rating', label: 'Rating', sortable: true },
  ];

  return (
    <div className="container">
      <h2>Stores</h2>

      <div className="card">
        <button className="primary" onClick={() => setShowForm(!showForm)}>
          {showForm ? 'Cancel' : '+ Add New Store'}
        </button>

        {showForm && (
          <form onSubmit={handleCreateStore} style={{ marginTop: 16 }}>
            <div>
              <label>Store Name (max 60 characters)</label>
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
              <label>Owner User ID (optional - must be a Store Owner role user)</label>
              <input
                type="number"
                name="ownerId"
                value={form.ownerId}
                onChange={handleFormChange}
                placeholder="e.g. 5"
              />
            </div>
            {formError && <div className="error">{formError}</div>}
            {formSuccess && <div className="success">{formSuccess}</div>}
            <button type="submit" className="primary" disabled={submitting}>
              {submitting ? 'Creating...' : 'Create Store'}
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
      </div>

      {error && <div className="error">{error}</div>}

      <div className="card">
        {loading ? (
          <p>Loading...</p>
        ) : (
          <SortableTable
            columns={columns}
            data={stores}
            sortBy={sortBy}
            sortDir={sortDir}
            onSort={handleSort}
            renderRow={(s) => (
              <tr key={s.id}>
                <td>{s.name}</td>
                <td>{s.email}</td>
                <td>{s.address}</td>
                <td>{s.overallRating != null ? s.overallRating.toFixed(1) : '0.0'} / 5</td>
              </tr>
            )}
          />
        )}
      </div>
    </div>
  );
}
