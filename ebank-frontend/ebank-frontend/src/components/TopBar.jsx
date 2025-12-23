import React from 'react'
import { AppBar, Toolbar, Typography, Button, Box } from '@mui/material'
import { Link, useNavigate } from 'react-router-dom'
import { useAuth } from '../state/auth.jsx'

export default function TopBar() {
  const { role, login, logout, isAuthenticated } = useAuth()
  const nav = useNavigate()

  const onLogout = () => {
    logout()
    nav('/login')
  }

  return (
      <AppBar
          position="sticky"
          elevation={0}
          sx={{
            background: 'linear-gradient(90deg, #6366F1 0%, #06B6D4 55%, #22C55E 100%)',
            borderBottom: '1px solid rgba(255,255,255,0.18)',
            backdropFilter: 'blur(10px)',
          }}
      >
        <Toolbar sx={{ minHeight: 72 }}>
          <Typography variant="h6" sx={{ flexGrow: 1, fontWeight: 800, letterSpacing: 0.3 }}>
            eBank
          </Typography>

          {isAuthenticated && (
              <Box sx={{ display: 'flex', gap: 1, alignItems: 'center' }}>
                <Typography variant="body2" sx={{ opacity: 0.95 }}>
                  {login} ({role})
                </Typography>

                {role === 'CLIENT' && (
                    <>
                      <Button color="inherit" component={Link} to="/client/dashboard">
                        Dashboard
                      </Button>
                      <Button color="inherit" component={Link} to="/client/transfer">
                        Virement
                      </Button>
                    </>
                )}

                {role === 'AGENT_GUICHET' && (
                    <>
                      <Button color="inherit" component={Link} to="/agent/create-client">
                        Ajouter client
                      </Button>
                      <Button color="inherit" component={Link} to="/agent/create-account">
                        Nouveau compte
                      </Button>
                    </>
                )}

                <Button
                    color="inherit"
                    onClick={onLogout}
                    sx={{
                      ml: 1,
                      border: '1px solid rgba(255,255,255,0.35)',
                      borderRadius: 999,
                      px: 2,
                    }}
                >
                  Déconnexion
                </Button>
              </Box>
          )}
        </Toolbar>
      </AppBar>
  )
}
