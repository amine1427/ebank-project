import React from 'react'
import { Button, Paper, Stack, TextField, Typography } from '@mui/material'
import { useHttp } from '../../App.jsx'

export default function AgentCreateClientPage({ onToast }) {
  const http = useHttp()
  const [form, setForm] = React.useState({
    firstName: '',
    lastName: '',
    identityNumber: '',
    birthDate: '',
    email: '',
    postalAddress: ''
  })
  const [created, setCreated] = React.useState(null)
  const [loading, setLoading] = React.useState(false)

  const set = (k) => (e) => setForm(prev => ({ ...prev, [k]: e.target.value }))

  const submit = async (e) => {
    e.preventDefault()
    setLoading(true)
    setCreated(null)
    try {
      const res = await http.post('/api/admin/clients', form)
      setCreated(res.data)
      onToast?.({ open: true, severity: 'success', message: 'Client créé' })
    } catch (err) {
      const msg = err?.response?.data?.message || 'Erreur'
      onToast?.({ open: true, severity: 'error', message: msg })
    } finally {
      setLoading(false)
    }
  }

  return (
    <Paper sx={{ p: 3, maxWidth: 820, mx: 'auto' }}>
      <Typography variant="h5" sx={{ mb: 2 }}>Ajouter un client</Typography>
      <form onSubmit={submit}>
        <Stack spacing={2}>
          <Stack direction={{ xs: 'column', md: 'row' }} spacing={2}>
            <TextField label="Nom" value={form.lastName} onChange={set('lastName')} required fullWidth />
            <TextField label="Prénom" value={form.firstName} onChange={set('firstName')} required fullWidth />
          </Stack>

          <Stack direction={{ xs: 'column', md: 'row' }} spacing={2}>
            <TextField label="N° identité (CIN)" value={form.identityNumber} onChange={set('identityNumber')} required fullWidth />
            <TextField label="Date de naissance" type="date" value={form.birthDate} onChange={set('birthDate')} required fullWidth InputLabelProps={{ shrink: true }} />
          </Stack>

          <TextField label="Email" type="email" value={form.email} onChange={set('email')} required />
          <TextField label="Adresse postale" value={form.postalAddress} onChange={set('postalAddress')} required />

          <Button type="submit" variant="contained" disabled={loading}>
            {loading ? 'Création...' : 'Créer'}
          </Button>
        </Stack>
      </form>

      {created && (
        <Paper variant="outlined" sx={{ p: 2, mt: 3 }}>
          <Typography variant="h6">Identifiants générés</Typography>
          <Typography><b>Login :</b> {created.login}</Typography>
          <Typography><b>Mot de passe temporaire :</b> {created.temporaryPassword}</Typography>
          <Typography variant="body2" sx={{ opacity: 0.8, mt: 1 }}>
            (En profil dev, ces identifiants sont aussi affichés dans la console backend.)
          </Typography>
        </Paper>
      )}
    </Paper>
  )
}
