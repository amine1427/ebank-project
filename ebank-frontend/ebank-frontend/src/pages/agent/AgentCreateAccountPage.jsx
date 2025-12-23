import React from 'react'
import { Button, Paper, Stack, TextField, Typography } from '@mui/material'
import { useHttp } from '../../App.jsx'

export default function AgentCreateAccountPage({ onToast }) {
  const http = useHttp()
  const [rib, setRib] = React.useState('')
  const [clientIdentityNumber, setClientIdentityNumber] = React.useState('')
  const [loading, setLoading] = React.useState(false)

  const submit = async (e) => {
    e.preventDefault()
    setLoading(true)
    try {
      await http.post('/api/admin/accounts', { rib, clientIdentityNumber })
      onToast?.({ open: true, severity: 'success', message: 'Compte créé' })
      setRib('')
      setClientIdentityNumber('')
    } catch (err) {
      const msg = err?.response?.data?.message || 'Erreur'
      onToast?.({ open: true, severity: 'error', message: msg })
    } finally {
      setLoading(false)
    }
  }

  return (
    <Paper sx={{ p: 3, maxWidth: 720, mx: 'auto' }}>
      <Typography variant="h5" sx={{ mb: 2 }}>Nouveau compte bancaire</Typography>
      <form onSubmit={submit}>
        <Stack spacing={2}>
          <TextField label="RIB / IBAN" value={rib} onChange={(e) => setRib(e.target.value)} required />
          <TextField label="N° identité client (CIN)" value={clientIdentityNumber} onChange={(e) => setClientIdentityNumber(e.target.value)} required />
          <Button type="submit" variant="contained" disabled={loading}>
            {loading ? 'Création...' : 'Créer'}
          </Button>
        </Stack>
      </form>
    </Paper>
  )
}
