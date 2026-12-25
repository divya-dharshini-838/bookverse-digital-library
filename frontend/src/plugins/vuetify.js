import 'vuetify/styles'
import '@mdi/font/css/materialdesignicons.css'
import { createVuetify } from 'vuetify'

const bookverseLight = {
  dark: false,
  colors: {
    background: '#FFF8E7',
    surface: '#FFFFFF',
    primary: '#34265C',
    secondary: '#F9C74F',
    accent: '#FF9874',
    info: '#4A89C7',
    success: '#2D8A56',
    warning: '#D98A1C',
    error: '#D1495B'
  }
}

const bookverseDark = {
  dark: true,
  colors: {
    background: '#1C162D',
    surface: '#2D2547',
    primary: '#F9C74F',
    secondary: '#FF9874',
    accent: '#E8DCFF',
    info: '#7FC4F7',
    success: '#6CD49B',
    warning: '#F9C74F',
    error: '#FF7B8C'
  }
}

export default createVuetify({
  theme: {
    defaultTheme: 'bookverseLight',
    themes: { bookverseLight, bookverseDark }
  },
  defaults: {
    VBtn: { rounded: 'lg' },
    VTextField: { variant: 'outlined', density: 'comfortable', rounded: 'lg', color: 'primary' },
    VSelect: { variant: 'outlined', density: 'comfortable', rounded: 'lg', color: 'primary' },
    VTextarea: { variant: 'outlined', density: 'comfortable', rounded: 'lg', color: 'primary' },
    VAutocomplete: { variant: 'outlined', density: 'comfortable', rounded: 'lg', color: 'primary' }
  }
})
