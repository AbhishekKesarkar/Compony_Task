import React, { useEffect, useState, useCallback } from 'react';
import api from '../services/api';
import StarRating from '../components/StarRating';
import SortableTable from '../components/SortableTable';

export default function StoreList() {
  const [stores, setStores] = useState([]);
  const [nameFilter, setNameFilter] = useState('');
  const [addressFilter, setAddressFilter] = useState('');
  const [sortBy, setSortBy] = useState('name');
  const [sortDir, setSortDir] = useState('asc');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [savingId, setSavingId] = useState(null);

  const fetchStores = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      const response = await api.get('/user/stores', {
        params: {
          name: nameFilter || undefined,
          address: addressFilter || undefined,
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
  }, [nameFilter, addressFilter, sortBy, sortDir]);

  useEffect(() => {
    fetchStores();
  }, [fetchStores]);

  const handleSort = (key, dir) => {
    setSortBy(key);
    setSortDir(dir);
  };

  const handleRate = async (storeId, value) => {
    setSavingId(storeId);
    try {
      await api.post(`/user/stores/${storeId}/ratings`, { value });
      setStores((prev) =>
        prev.map((s) => (s.id === storeId ? { ...s, userSubmittedRating: value } : s))
      );
      // Refresh to get updated overall rating
      fetchStores();
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to submit rating');
    } finally {
      setSavingId(null);
    }
  };

  const columns = [
    { key: 'name', label: 'Store Name', sortable: true },
    { key: 'address', label: 'Address', sortable: true },
    { key: 'rating', label: 'Overall Rating', sortable: true },
    { key: 'yourRating', label: 'Your Rating', sortable: false },
  ];

  return (
    <div className="container">
      <h2>Browse Stores</h2>

      <div className="filters card">
        <div>
          <label>Search by Name</label>
          <input value={nameFilter} onChange={(e) => setNameFilter(e.target.value)} placeholder="Store name..." />
        </div>
        <div>
          <label>Search by Address</label>
          <input value={addressFilter} onChange={(e) => setAddressFilter(e.target.value)} placeholder="Address..." />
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
            renderRow={(store) => (
              <tr key={store.id}>
                <td>{store.name}</td>
                <td>{store.address}</td>
                <td>{store.overallRating != null ? store.overallRating.toFixed(1) : '0.0'} / 5</td>
                <td>
                  <StarRating
                    value={store.userSubmittedRating || 0}
                    onChange={(val) => handleRate(store.id, val)}
                  />
                  {savingId === store.id && <span style={{ marginLeft: 8, fontSize: 12 }}>Saving...</span>}
                  {store.userSubmittedRating ? (
                    <div style={{ fontSize: 12, color: '#6b7280', marginTop: 4 }}>
                      You rated: {store.userSubmittedRating}/5
                    </div>
                  ) : (
                    <div style={{ fontSize: 12, color: '#6b7280', marginTop: 4 }}>
                      Not rated yet
                    </div>
                  )}
                </td>
              </tr>
            )}
          />
        )}
      </div>
    </div>
  );
}
