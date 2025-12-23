import React, { useMemo } from 'react'
import { Routes, Route, Navigate, useNavigate } from 'react-router-dom'
import { Box, Container, Snackbar, Alert } from '@mui/material'
import TopBar from './components/TopBar.jsx'
import ProtectedRoute from './components/ProtectedRoute.jsx'
import LoginPage from './pages/LoginPage.jsx'
import UnauthorizedPage from './pages/UnauthorizedPage.jsx'
import ClientDashboardPage from './pages/client/ClientDashboardPage.jsx'
import ClientTransferPage from './pages/client/ClientTransferPage.jsx'
import ClientOperationsPage from './pages/client/ClientOperationsPage.jsx'
import AgentCreateClientPage from './pages/agent/AgentCreateClientPage.jsx'
import AgentCreateAccountPage from './pages/agent/AgentCreateAccountPage.jsx'
import { useAuth } from './state/auth.jsx'
import { createHttpClient } from './api/http.js'

export const HttpContext = React.createContext(null)
export function useHttp() {
    const ctx = React.useContext(HttpContext)
    if (!ctx) throw new Error('useHttp must be used inside HttpContext.Provider')
    return ctx
}

export default function App() {
    const { token, logout } = useAuth()
    const nav = useNavigate()

    const [toast, setToast] = React.useState({ open: false, severity: 'info', message: '' })

    const http = useMemo(
        () =>
            createHttpClient(() => token, (err) => {
                const msg = err?.response?.data?.message || "Session invalide, veuillez s'authentifier"
                setToast({ open: true, severity: 'warning', message: msg })
                logout()
                nav('/login', { replace: true })
            }),
        [token]
    )

    // ✅ Photo stylée (safe): URL externe (ne casse pas si elle ne charge pas)
    const bgImage =
        'https://images.unsplash.com/photo-1526304640581-d334cdbbf45e?auto=format&fit=crop&w=2400&q=70'

    return (
        <HttpContext.Provider value={http}>
            <TopBar />

            {/* Background global: photo + overlay gradient + blur léger */}
            <Box
                sx={{
                    minHeight: 'calc(100vh - 72px)',
                    position: 'relative',
                    overflow: 'hidden',
                    py: 6,
                    backgroundImage: `url(${bgImage})`,
                    backgroundSize: 'cover',
                    backgroundPosition: 'center',
                    backgroundAttachment: 'fixed',
                }}
            >
                {/* Overlay pour look premium (et lisibilité) */}
                <Box
                    sx={{
                        position: 'absolute',
                        inset: 0,
                        background:
                            'radial-gradient(circle at 20% 20%, rgba(99,102,241,0.55) 0%, rgba(6,182,212,0.35) 45%, rgba(2,6,23,0.65) 100%)',
                    }}
                />
                {/* Fog/blur light */}
                <Box
                    sx={{
                        position: 'absolute',
                        inset: 0,
                        backdropFilter: 'blur(2px)',
                    }}
                />

                {/* Content */}
                <Box sx={{ position: 'relative' }}>
                    <Container>
                        <Routes>
                            <Route path="/" element={<Navigate to="/login" replace />} />

                            <Route path="/login" element={<LoginPage onToast={setToast} />} />
                            <Route path="/unauthorized" element={<UnauthorizedPage />} />

                            <Route
                                path="/client/dashboard"
                                element={
                                    <ProtectedRoute allowRoles={['CLIENT']}>
                                        <ClientDashboardPage onToast={setToast} />
                                    </ProtectedRoute>
                                }
                            />
                            <Route
                                path="/client/transfer"
                                element={
                                    <ProtectedRoute allowRoles={['CLIENT']}>
                                        <ClientTransferPage onToast={setToast} />
                                    </ProtectedRoute>
                                }
                            />
                            <Route
                                path="/client/operations/:rib"
                                element={
                                    <ProtectedRoute allowRoles={['CLIENT']}>
                                        <ClientOperationsPage onToast={setToast} />
                                    </ProtectedRoute>
                                }
                            />

                            <Route
                                path="/agent/create-client"
                                element={
                                    <ProtectedRoute allowRoles={['AGENT_GUICHET']}>
                                        <AgentCreateClientPage onToast={setToast} />
                                    </ProtectedRoute>
                                }
                            />
                            <Route
                                path="/agent/create-account"
                                element={
                                    <ProtectedRoute allowRoles={['AGENT_GUICHET']}>
                                        <AgentCreateAccountPage onToast={setToast} />
                                    </ProtectedRoute>
                                }
                            />

                            <Route path="*" element={<Navigate to="/login" replace />} />
                        </Routes>

                        <Snackbar
                            open={toast.open}
                            autoHideDuration={4500}
                            onClose={() => setToast((t) => ({ ...t, open: false }))}
                        >
                            <Alert severity={toast.severity} sx={{ width: '100%' }}>
                                {toast.message}
                            </Alert>
                        </Snackbar>
                    </Container>
                </Box>
            </Box>
        </HttpContext.Provider>
    )
}
