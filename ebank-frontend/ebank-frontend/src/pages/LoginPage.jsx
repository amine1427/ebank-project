import React from 'react'
import {
  Button,
  Paper,
  Stack,
  TextField,
  Typography,
  Box,
} from '@mui/material'
import { useNavigate } from 'react-router-dom'
import { useAuth } from '../state/auth.jsx'
import { useHttp } from '../App.jsx'

export default function LoginPage({ onToast }) {
  const [login, setLogin] = React.useState('')
  const [password, setPassword] = React.useState('')
  const [loading, setLoading] = React.useState(false)

  const auth = useAuth()
  const http = useHttp()
  const nav = useNavigate()

  const submit = async (e) => {
    e.preventDefault()
    setLoading(true)
    try {
      const res = await http.post('/api/auth/login', { login, password })
      auth.setAuth({ token: res.data.token, role: res.data.role, login: res.data.login })
      onToast?.({ open: true, severity: 'success', message: 'Connecté' })
      if (res.data.role === 'CLIENT') nav('/client/dashboard')
      else nav('/agent/create-client')
    } catch (err) {
      const msg = err?.response?.data?.message || 'Login ou mot de passe erronés'
      onToast?.({ open: true, severity: 'error', message: msg })
    } finally {
      setLoading(false)
    }
  }

  return (
      <Box sx={{ display: 'flex', justifyContent: 'center', mt: 6 }}>
        <Paper
            elevation={12}
            sx={{
              p: 4,
              maxWidth: 420,
              width: '100%',
              borderRadius: 4,
              backdropFilter: 'blur(12px)',
              background: 'rgba(255,255,255,0.9)',
            }}
        >
          <Typography variant="h5" sx={{ mb: 1 }}>
            Bienvenue sur eBank
          </Typography>
          <Typography variant="body2" sx={{ mb: 3, opacity: 0.8 }}>
            Connectez-vous à votre espace sécurisé
          </Typography>

          <form onSubmit={submit}>
            <Stack spacing={2}>
              <TextField
                  label="Login"
                  value={login}
                  onChange={(e) => setLogin(e.target.value)}
                  required
                  fullWidth
              />
              <TextField
                  label="Mot de passe"
                  type="password"
                  value={password}
                  onChange={(e) => setPassword(e.target.value)}
                  required
                  fullWidth
              />

              <Button type="submit" variant="contained" size="large" disabled={loading}>
                {loading ? 'Connexion...' : 'Se connecter'}
              </Button>

              <Typography variant="caption" sx={{ opacity: 0.7 }}>
              </Typography>
            </Stack>
          </form>
        </Paper>
      </Box>
  )
}
