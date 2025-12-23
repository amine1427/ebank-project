import React from 'react'
import { Button, Paper, Stack, TextField, Typography } from '@mui/material'
import { useHttp } from '../../App.jsx'

export default function ClientTransferPage({ onToast }) {
  const http = useHttp()
  const [fromRib, setFromRib] = React.useState('')
  const [toRib, setToRib] = React.useState('')
  const [amount, setAmount] = React.useState('')
  const [motif, setMotif] = React.useState('')
  const [loading, setLoading] = React.useState(false)

  const submit = async (e) => {
    e.preventDefault()
    setLoading(true)
    try {
      await http.post('/api/client/transfer', {
        fromRib,
        toRib,
        amount: Number(amount),
        motif
      })
      onToast?.({ open: true, severity: 'success', message: 'Virement effectué' })
      setAmount('')
      setMotif('')
    } catch (err) {
      const msg = err?.response?.data?.message || 'Erreur'
      onToast?.({ open: true, severity: 'error', message: msg })
    } finally {
      setLoading(false)
    }
  }

  return (
    <Paper sx={{ p: 3, maxWidth: 720, mx: 'auto' }}>
      <Typography variant="h5" sx={{ mb: 2 }}>Nouveau virement</Typography>
      <form onSubmit={submit}>
        <Stack spacing={2}>
          <TextField label="RIB Compte source" value={fromRib} onChange={(e) => setFromRib(e.target.value)} required />
          <TextField label="RIB Compte destinataire" value={toRib} onChange={(e) => setToRib(e.target.value)} required />
          <TextField label="Montant" type="number" inputProps={{ step: '0.01', min: '0.01' }}
                     value={amount} onChange={(e) => setAmount(e.target.value)} required />
          <TextField label="Motif" value={motif} onChange={(e) => setMotif(e.target.value)} required />
          <Button type="submit" variant="contained" disabled={loading}>
            {loading ? 'Envoi...' : 'Valider'}
          </Button>
        </Stack>
      </form>
    </Paper>
  )
}
