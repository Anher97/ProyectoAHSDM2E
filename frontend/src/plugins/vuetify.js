// plugins/vuetify.js
import { createVuetify } from 'vuetify';
import { aliases, mdi } from 'vuetify/iconsets/mdi';
import { es } from 'vuetify/locale';
import * as components from 'vuetify/components';
import * as directives from 'vuetify/directives';

export default createVuetify({
    components,
    directives,
    theme: {
        defaultTheme: 'light', // Sigue el modo claro/oscuro del sistema
        themes: {
            light: {
                dark: false,
                colors: {
                    background: '#E3F2FD', // azul claro
                    surface: '#FFFFFF',
                    primary: '#1976D2',
                    secondary: '#03A9F4',
                },
            },
            dark: {
                dark: true,
                colors: {
                    background: '#212121', // gris oscuro
                    surface: '#1E1E1E',
                    primary: '#90CAF9',
                    secondary: '#BB86FC',
                },
            },
        },
    },
    icons: {
        defaultSet: 'mdi',
        aliases,
        sets: { mdi },
    },
    locale: {
        locale: 'es',
        messages: { es },
    }
});
