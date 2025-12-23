import React from 'react'
import { Button, Card, CardContent, Paper, Stack, Typography } from '@mui/material'
import { useParams } from 'react-router-dom'
import { useHttp } from '../../App.jsx'

export default function ClientOperationsPage({ onToast }) {
  const { rib } = useParams()
  const http = useHttp()

  const [page, setPage] = React.useState(0)
  const [size] = React.useState(10)
  const [data, setData] = React.useState(null)
  const [loading, setLoading] = React.useState(true)

  const load = async (p) => {
    setLoading(true)
    try {
      const res = await http.get(`/api/client/accounts/${encodeURIComponent(rib)}/operations?page=${p}&size=${size}`)
      setData(res.data)
      setPage(res.data.page)
    } catch (err) {
      const msg = err?.response?.data?.message || 'Erreur'
      onToast?.({ open: true, severity: 'error', message: msg })
    } finally {
      setLoading(false)
    }
  }

  React.useEffect(() => { load(0) }, [rib])

  return (
    <Stack spacing={2}>
      <Typography variant="h5">Opérations - {rib}</Typography>

      {loading && <Typography>Chargement...</Typography>}
      {!loading && data && (
        <Paper sx={{ p: 2 }}>
          <Typography variant="body2">
            Page {data.page + 1} / {data.totalPages} — Total: {data.totalElements}
          </Typography>

          {(data.items || []).map((o, idx) => (
            <Card key={idx} variant="outlined" sx={{ my: 1 }}>
              <CardContent>
                <Typography><b>{o.type}</b> - {o.amount}</Typography>
                <Typography>{o.label}</Typography>
                <Typography variant="caption">{o.occurredAt}</Typography>
              </CardContent>
            </Card>
          ))}

          <Stack direction="row" spacing={1} sx={{ mt: 2 }}>
            <Button disabled={data.page <= 0} onClick={() => load(data.page - 1)}>Précédent</Button>
            <Button disabled={data.page >= data.totalPages - 1} onClick={() => load(data.page + 1)}>Suivant</Button>
          </Stack>
        </Paper>
      )}
    </Stack>
  )
}
