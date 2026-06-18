import React, { useEffect, useState } from 'react';
import api from '../services/api';

export default function OwnerDashboard() {
  const [data, setData] = useState(null);
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const fetchDashboard = async () => {
      try {
        const response = await api.get('/store-owner/dashboard');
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
      <h2>Store Owner Dashboard</h2>

      <div className="card-grid">
        <div className="card stat-card">
          <h2>{data.averageRating != null ? data.averageRating.toFixed(1) : '0.0'}</h2>
          <p>Average Rating</p>
        </div>
        <div className="card stat-card">
          <h2>{data.totalRatings}</h2>
          <p>Total Ratings</p>
        </div>
      </div>

      <div className="card">
        <h3>Users Who Rated Your Store</h3>
        <table>
          <thead>
            <tr>
              <th>Name</th>
              <th>Email</th>
              <th>Rating</th>
            </tr>
          </thead>
          <tbody>
            {data.raters.length === 0 ? (
              <tr>
                <td colSpan={3} style={{ textAlign: 'center', padding: '20px', color: '#6b7280' }}>
                  No ratings yet
                </td>
              </tr>
            ) : (
              data.raters.map((r) => (
                <tr key={r.userId}>
                  <td>{r.userName}</td>
                  <td>{r.userEmail}</td>
                  <td>{r.ratingValue} / 5</td>
                </tr>
              ))
            )}
          </tbody>
        </table>
      </div>
    </div>
  );
}
