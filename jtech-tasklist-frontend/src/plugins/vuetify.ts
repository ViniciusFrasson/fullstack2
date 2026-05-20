import 'vuetify/styles'
import '@mdi/font/css/materialdesignicons.css'
import { createVuetify } from 'vuetify'
import { aliases, mdi } from 'vuetify/iconsets/mdi'

const lightTheme = {
  dark: false,
  colors: {
    primary: '#1976D2',
    secondary: '#26A69A',
    accent: '#82B1FF',
    error: '#E53935',
    info: '#0288D1',
    success: '#43A047',
    warning: '#FB8C00',
    surface: '#FFFFFF',
    background: '#F5F7FA',
  },
}

const darkTheme = {
  dark: true,
  colors: {
    primary: '#90CAF9',
    secondary: '#80CBC4',
    background: '#121212',
    surface: '#1E1E1E',
  },
}

export default createVuetify({
  theme: {
    defaultTheme: 'lightTheme',
    themes: { lightTheme, darkTheme },
  },
  icons: {
    defaultSet: 'mdi',
    aliases,
    sets: { mdi },
  },
  defaults: {
    VBtn: { variant: 'flat', rounded: 'lg' },
    VTextField: { variant: 'outlined', density: 'comfortable' },
    VCard: { rounded: 'lg' },
  },
})
