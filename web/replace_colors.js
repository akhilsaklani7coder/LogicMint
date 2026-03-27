const fs = require('fs');

const files = [
  'web/index.html', 
  'web/workspace.html', 
  'web/problems.html', 
  'web/algorithms.html', 
  'web/progress.html', 
  'web/auth.html'
];

const colorMap = {
    'bg-[#131b2e]': 'bg-zinc-950',
    'bg-[#0b1326]': 'bg-black',
    'bg-[#060e20]': 'bg-black',
    'bg-[#2d3449]': 'bg-zinc-900',
    'bg-[#42447b]': 'bg-zinc-800',
    'text-[#c0c1ff]': 'text-white',
    'text-[#dae2fd]': 'text-zinc-200',
    'border-[#464554]': 'border-zinc-800',
    'border-[#c0c1ff]': 'border-white',
    'bg-[#464554]': 'bg-zinc-800',
    'text-[#42447b]': 'text-zinc-400',
    'bg-[#13144a]': 'bg-black',
    'text-[10px]': 'text-[10px]' // dummy to end
};

const regexTheme = /<script id="tailwind-config">[\s\S]*?<\/script>/s;
const newTheme = `<script id="tailwind-config">
        tailwind.config = {
            darkMode: 'class',
            theme: {
                extend: {
                    colors: {
                        primary: '#ffffff',
                        surface: '#000000',
                        'surface-container-low': '#09090b',
                        'surface-container': '#18181b',
                        'surface-container-highest': '#27272a',
                        'on-surface': '#fafafa',
                        'on-surface-variant': '#a1a1aa',
                        outline: '#3f3f46',
                        'outline-variant': '#27272a',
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
        
        // Update the tailwind config script
        content = content.replace(regexTheme, newTheme);
        
        // Update all hardcoded bg and text styles
        for (const [oldClass, newClass] of Object.entries(colorMap)) {
            content = content.split(oldClass).join(newClass);
        }
        
        fs.writeFileSync(path, content, 'utf8');
        console.log('Processed', path);
    } else {
        console.log('Not found:', path);
    }
});
