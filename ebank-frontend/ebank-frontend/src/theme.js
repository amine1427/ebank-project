import { createTheme } from '@mui/material/styles'

const theme = createTheme({
    palette: {
        mode: 'light',
        primary: {
            main: '#6366F1', // Indigo moderne
        },
        secondary: {
            main: '#06B6D4', // Cyan
        },
        background: {
            default: '#F4F6FB',
            paper: 'rgba(255,255,255,0.85)',
        },
    },
    shape: {
        borderRadius: 20,
    },
    typography: {
        fontFamily: `'Inter', 'Roboto', 'Helvetica', 'Arial', sans-serif`,
        h5: {
            fontWeight: 700,
        },
        h6: {
            fontWeight: 600,
        },
        button: {
            textTransform: 'none',
            fontWeight: 600,
        },
    },
})

export default theme
