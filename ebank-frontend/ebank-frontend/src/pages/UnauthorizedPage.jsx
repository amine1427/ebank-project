import React from 'react'
import { Alert } from '@mui/material'

export default function UnauthorizedPage() {
  return (
    <Alert severity="error">
      Vous n'avez pas le droit d'accéder à cette fonctionnalité. Veuillez contacter votre administrateur
    </Alert>
  )
}
