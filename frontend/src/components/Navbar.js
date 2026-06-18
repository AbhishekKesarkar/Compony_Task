import React from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

export default function Navbar() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  const homeLink = () => {
    if (!user) return '/login';
    if (user.role === 'SYSTEM_ADMIN') return '/admin/dashboard';
    if (user.role === 'STORE_OWNER') return '/owner/dashboard';
    return '/stores';
  };

  return (
    <div className="navbar">
      <Link to={homeLink()} className="brand" style={{ color: '#fff' }}>
        Store Rating Platform
      </Link>
      <div>
        {user ? (
          <>
            <span style={{ marginRight: 8 }}>
              {user.name} <span className="badge">{user.role.replace('_', ' ')}</span>
            </span>
            {user.role !== 'SYSTEM_ADMIN' && (
              <Link to="/change-password">Change Password</Link>
            )}
            {user.role === 'SYSTEM_ADMIN' && (
              <>
                <Link to="/admin/dashboard">Dashboard</Link>
                <Link to="/admin/users">Users</Link>
                <Link to="/admin/stores">Stores</Link>
                <Link to="/change-password">Change Password</Link>
              </>
            )}
            <button onClick={handleLogout}>Logout</button>
          </>
        ) : (
          <>
            <Link to="/login">Login</Link>
            <Link to="/signup">Sign Up</Link>
          </>
        )}
      </div>
    </div>
  );
}
