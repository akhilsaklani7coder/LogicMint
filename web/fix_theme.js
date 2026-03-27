const fs = require('fs');
const files = [
  'web/index.html', 
  'web/workspace.html', 
  'web/problems.html', 
  'web/algorithms.html', 
  'web/progress.html', 
  'web/auth.html'
];

const regexTheme = /<script id="tailwind-config">[\s\S]*?<\/script>/s;

const newTheme = `<script id="tailwind-config">
        tailwind.config = {
            darkMode: 'class',
            theme: {
                extend: {
                    colors: {
                        primary: '#ffffff',
                        'on-primary': '#000000',
                        'primary-container': '#27272a',
                        'on-primary-container': '#ffffff',
                        
                        secondary: '#a1a1aa',
                        'on-secondary': '#000000',
                        'secondary-container': '#27272a',
                        'on-secondary-container': '#ffffff',

                        tertiary: '#d4d4d8',
                        'on-tertiary': '#000000',
                        'tertiary-container': '#27272a',
                        'on-tertiary-container': '#ffffff',

                        error: '#ef4444',
                        'on-error': '#000000',
                        'error-container': '#7f1d1d',
                        'on-error-container': '#fca5a5',

                        background: '#000000',
                        'on-background': '#fafafa',

                        surface: '#000000',
                        'on-surface': '#fafafa',
                        'surface-variant': '#18181b',
                        'on-surface-variant': '#a1a1aa',

                        outline: '#3f3f46',
                        'outline-variant': '#27272a',

                        'surface-container-lowest': '#000000',
                        'surface-container-low': '#09090b',
                        'surface-container': '#18181b',
                        'surface-container-high': '#27272a',
                        'surface-container-highest': '#3f3f46',
                        
                        'surface-dim': '#000000',
                        'surface-bright': '#18181b',
                        
                        'inverse-surface': '#fafafa',
                        'inverse-on-surface': '#000000',
                        'inverse-primary': '#a1a1aa'
                    },
                    fontFamily: {
                        sans: ['Inter', 'system-ui', 'sans-serif'],
                        headline: ['Inter'],
                        body: ['Inter'],
                        label: ['Space Grotesk']
                    },
                },
            },
        }
    </script>`;

files.forEach(path => {
    if(fs.existsSync(path)) {
        let content = fs.readFileSync(path, 'utf8');
        content = content.replace(regexTheme, newTheme);
        fs.writeFileSync(path, content, 'utf8');
        console.log('Processed', path);
    }
});
