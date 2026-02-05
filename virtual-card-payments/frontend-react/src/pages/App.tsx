import React, { useEffect, useState } from 'react'
import { Routes, Route, Link, useNavigate } from 'react-router-dom'
import Login from './Login'
import Dashboard from './Dashboard'
import { setAuthToken } from '../lib/api'

export default function App() {
  const nav = useNavigate()
  const [token, setToken] = useState<string | null>(localStorage.getItem('token'))

  useEffect(() => {
    setAuthToken(token)
  }, [token])

  function logout() {
    localStorage.removeItem('token')
    setToken(null)
    nav('/login')
  }

  return (
    <div className="container">
      <div className="row" style={{justifyContent:'space-between', alignItems:'center'}}>
        <h2>Virtual Card Payments</h2>
        <div className="row">
          <Link to="/">Dashboard</Link>
          {token ? <button onClick={logout} className="secondary">Logout</button> : <Link to="/login">Login</Link>}
        </div>
      </div>

      <Routes>
        <Route path="/login" element={<Login onLogin={(t) => { localStorage.setItem('token', t); setToken(t); nav('/'); }} />} />
        <Route path="/" element={<Dashboard token={token} />} />
      </Routes>

      <small>Backend: {import.meta.env.VITE_API_BASE || 'http://localhost:8080'}</small>
    </div>
  )
}
