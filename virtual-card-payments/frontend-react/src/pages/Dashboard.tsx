import React, { useEffect, useState } from 'react'
import { api } from '../lib/api'

type Card = {
  id: number
  cardToken: string
  last4: string
  expiryMonth: number
  expiryYear: number
  status: string
  limitDaily: string
  limitMonthly: string
  merchantLock?: string | null
}

export default function Dashboard({ token }: { token: string | null }) {
  const [cards, setCards] = useState<Card[]>([])
  const [merchantId, setMerchantId] = useState(1)
  const [amount, setAmount] = useState('12.50')
  const [msg, setMsg] = useState<string | null>(null)

  async function load() {
    if (!token) return
    const res = await api.get('/api/cards')
    setCards(res.data)
  }

  useEffect(() => {
    load()
  }, [token])

  async function authorize(cardToken: string) {
    setMsg(null)
    try {
      const res = await api.post('/api/payments/authorize', {
        cardToken,
        merchantId,
        amount: Number(amount),
        currency: 'USD'
      })
      setMsg(JSON.stringify(res.data, null, 2))
    } catch (e: any) {
      setMsg(e?.response?.data?.message || 'Payment failed')
    }
  }

  if (!token) {
    return <div className="card"><p>Please login to view your cards.</p></div>
  }

  return (
    <div className="row">
      <div className="card" style={{flex:'1 1 520px'}}>
        <h3>Your Cards</h3>
        <button className="secondary" onClick={load}>Refresh</button>
        <div style={{marginTop:12}}>
          {cards.map(c => (
            <div key={c.id} className="card" style={{marginBottom:12, background:'#fafafa'}}>
              <div className="row" style={{justifyContent:'space-between'}}>
                <div>
                  <strong>•••• {c.last4}</strong> <small>({c.status})</small><br/>
                  <small>Token: {c.cardToken}</small><br/>
                  <small>Exp: {c.expiryMonth}/{c.expiryYear}</small>
                </div>
                <button onClick={() => authorize(c.cardToken)}>Authorize $</button>
              </div>
              <small>Daily limit: {c.limitDaily} | Monthly limit: {c.limitMonthly}</small>
            </div>
          ))}
        </div>
      </div>

      <div className="card" style={{flex:'1 1 380px'}}>
        <h3>Payment Simulator</h3>
        <label>Merchant</label>
        <select value={merchantId} onChange={e => setMerchantId(Number(e.target.value))}>
          <option value={1}>1 - Demo Coffee</option>
          <option value={2}>2 - Demo Electronics</option>
          <option value={3}>3 - Demo Airlines</option>
        </select>
        <label style={{marginTop:12}}>Amount</label>
        <input value={amount} onChange={e => setAmount(e.target.value)} />
        <small>Click "Authorize $" on a card to run the payment.</small>

        <div style={{marginTop:12}}>
          <h4>Result</h4>
          <pre style={{whiteSpace:'pre-wrap'}}>{msg || '—'}</pre>
        </div>
      </div>
    </div>
  )
}
