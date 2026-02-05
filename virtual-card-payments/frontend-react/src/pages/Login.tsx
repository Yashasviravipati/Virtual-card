import React, { useState } from 'react'
import { api } from '../lib/api'

export default function Login({ onLogin }: { onLogin: (token: string) => void }) {
  const [email, setEmail] = useState('user@demo.com')
  const [password, setPassword] = useState('User123!')
  const [err, setErr] = useState<string | null>(null)

  async function submit(e: React.FormEvent) {
    e.preventDefault()
    setErr(null)
    try {
      const res = await api.post('/api/auth/login', { email, password })
      onLogin(res.data.accessToken)
    } catch (e: any) {
      setErr(e?.response?.data?.message || 'Login failed')
    }
  }

  return (
    <div className="card">
      <h3>Login</h3>
      <form onSubmit={submit} className="row">
        <div style={{flex:'1 1 240px'}}>
          <label>Email</label>
          <input value={email} onChange={e => setEmail(e.target.value)} />
        </div>
        <div style={{flex:'1 1 240px'}}>
          <label>Password</label>
          <input type="password" value={password} onChange={e => setPassword(e.target.value)} />
        </div>
        <div style={{flex:'1 1 240px', alignSelf:'end'}}>
          <button type="submit">Sign in</button>
        </div>
      </form>
      {err && <p style={{color:'crimson'}}>{err}</p>}
      <small>Seeded users: user@demo.com / User123! and admin@demo.com / Admin123!</small>
    </div>
  )
}
