const fs = require('fs');
const files = [
  'web/index.html', 
  'web/workspace.html', 
  'web/problems.html', 
  'web/algorithms.html', 
  'web/progress.html', 
  'web/auth.html'
];

files.forEach(path => {
    if(fs.existsSync(path)) {
        let content = fs.readFileSync(path, 'utf8');
        
        // Remove the inline body style
        content = content.replace(/body\s*\{\s*background-color:\s*#[0-9a-fA-F]+;\s*color:\s*#[0-9a-fA-F]+;\s*\}/, '');
        
        // Change glass card background
        content = content.replace(/background:\s*rgba\(45,\s*52,\s*73,\s*0\.4\);/, 'background: rgba(24, 24, 27, 0.4);');
        
        // Add bg-black text-on-surface to the body class list if not there
        content = content.replace(/<body class="/, '<body class="bg-black text-on-surface ');

        fs.writeFileSync(path, content, 'utf8');
        console.log('Processed', path);
    }
});
