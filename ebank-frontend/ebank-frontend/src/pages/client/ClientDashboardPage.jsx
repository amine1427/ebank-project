import React from 'react'
import { Button, Card, CardContent, Grid, Stack, Typography } from '@mui/material'
import { Link } from 'react-router-dom'
import { useHttp } from '../../App.jsx'

export default function ClientDashboardPage({ onToast }) {
  const http = useHttp()
  const [loading, setLoading] = React.useState(true)
  const [data, setData] = React.useState(null)

  const load = async () => {
    setLoading(true)
    try {
      const res = await http.get('/api/client/dashboard')
      setData(res.data)
    } catch (err) {
      const msg = err?.response?.data?.message || 'Erreur'
      onToast?.({ open: true, severity: 'error', message: msg })
    } finally {
      setLoading(false)
    }
  }

  React.useEffect(() => { load() }, [])

  if (loading) return <Typography>Chargement...</Typography>
  if (!data) return <Typography>Aucune donnée</Typography>

  const accounts = data.accounts || []
  const selected = data.selectedAccount

  return (
    <Stack spacing={2}>
      <Typography variant="h5">Dashboard</Typography>

      <Grid container spacing={2}>
        <Grid item xs={12} md={6}>
          <Card>
            <CardContent>
              <Typography variant="h6">Comptes</Typography>
              {accounts.length === 0 && <Typography>Aucun compte</Typography>}
              {accounts.map((a) => (
                <Card key={a.rib} variant="outlined" sx={{ my: 1 }}>
                  <CardContent>
                    <Typography><b>RIB:</b> {a.rib}</Typography>
                    <Typography><b>Solde:</b> {a.balance}</Typography>
                    <Typography><b>Status:</b> {a.status}</Typography>
                    <Typography><b>Dernier mouvement:</b> {a.lastMovementAt}</Typography>
                    <Stack direction="row" spacing={1} sx={{ mt: 1 }}>
                      <Button size="small" component={Link} to={`/client/operations/${a.rib}`}>Opérations</Button>
                      <Button size="small" variant="contained" component={Link} to={`/client/transfer`} >Virement</Button>
                    </Stack>
                  </CardContent>
                </Card>
              ))}
            </CardContent>
          </Card>
        </Grid>

        <Grid item xs={12} md={6}>
          <Card>
            <CardContent>
              <Typography variant="h6">Compte sélectionné</Typography>
              {selected ? (
                <>
                  <Typography><b>RIB:</b> {selected.rib}</Typography>
                  <Typography><b>Solde:</b> {selected.balance}</Typography>
                  <Typography><b>Status:</b> {selected.status}</Typography>
                </>
              ) : (
                <Typography>Aucun compte</Typography>
              )}

              <Typography variant="h6" sx={{ mt: 2 }}>10 dernières opérations</Typography>
              {(data.lastOperations || []).length === 0 && <Typography>Aucune opération</Typography>}
              {(data.lastOperations || []).map((o, idx) => (
                <Card key={idx} variant="outlined" sx={{ my: 1 }}>
                  <CardContent>
                    <Typography><b>{o.type}</b> - {o.amount}</Typography>
                    <Typography>{o.label}</Typography>
                    <Typography variant="caption">{o.occurredAt}</Typography>
                  </CardContent>
                </Card>
              ))}
            </CardContent>
          </Card>
        </Grid>
      </Grid>
    </Stack>
  )
}
