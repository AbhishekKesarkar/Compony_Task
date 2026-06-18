import React, { useEffect, useState } from 'react';
import api from '../services/api';

export default function AdminDashboard() {
  const [data, setData] = useState(null);
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const fetchDashboard = async () => {
      try {
        const response = await api.get('/admin/dashboard');
        setData(response.data);
      } catch (err) {
        setError(err.response?.data?.message || 'Failed to load dashboard');
      } finally {
        setLoading(false);
      }
    };
    fetchDashboard();
  }, []);

  if (loading) return <div className="container"><p>Loading...</p></div>;
  if (error) return <div className="container"><div className="error">{error}</div></div>;

  return (
    <div className="container">
      <h2>Admin Dashboard</h2>
      <div className="card-grid">
        <div className="card stat-card">
          <h2>{data.totalUsers}</h2>
          <p>Total Users</p>
        </div>
        <div className="card stat-card">
          <h2>{data.totalStores}</h2>
          <p>Total Stores</p>
        </div>
        <div className="card stat-card">
          <h2>{data.totalRatings}</h2>
          <p>Total Ratings</p>
        </div>
      </div>
    </div>
  );
}
