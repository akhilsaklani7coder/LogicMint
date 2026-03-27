const fs = require('fs');
const path = require('path');

const webDir = path.join(__dirname, 'web');
const files = ['index.html', 'problems.html', 'workspace.html', 'algorithms.html', 'progress.html'];

files.forEach(file => {
    const filePath = path.join(webDir, file);
    if (fs.existsSync(filePath)) {
        let content = fs.readFileSync(filePath, 'utf8');

        // Fix Navigation Links
        content = content.replace(/>Dashboard<\/a>/g, 'href="index.html">Dashboard</a>');
        content = content.replace(/>Problems<\/a>/g, 'href="problems.html">Problems</a>');
        content = content.replace(/>Algorithms<\/a>/g, 'href="algorithms.html">Algorithms</a>');
        content = content.replace(/>Progress<\/a>/g, 'href="progress.html">Progress</a>');
        
        // Ensure href is not duplicated, e.g. href="#" href="index.html"
        content = content.replace(/href="#"\s*(href="[^"]+")/g, '$1');
        // Actually, the replace above creates `href="#" class="..." href="index.html">Dashboard</a>`
        // Let's do a smarter replace
        content = content.replace(/href="#"([^>]*)>Dashboard<\/a>/gi, 'href="index.html"$1>Dashboard</a>');
        content = content.replace(/href="#"([^>]*)>Problems<\/a>/gi, 'href="problems.html"$1>Problems</a>');
        content = content.replace(/href="#"([^>]*)>Algorithms<\/a>/gi, 'href="algorithms.html"$1>Algorithms</a>');
        content = content.replace(/href="#"([^>]*)>Progress<\/a>/gi, 'href="progress.html"$1>Progress</a>');

        // Inject app.js if missing
        if (!content.includes('<script src="app.js"></script>')) {
            content = content.replace('</body></html>', '<script src="app.js"></script></body></html>');
        }

        fs.writeFileSync(filePath, content, 'utf8');
        console.log('Fixed navigation in ' + file);
    }
});
