const API_BASE = 'http://localhost:8080/api';

// ============================================
// AUTH UTILITIES
// ============================================
function getCurrentUser() {
    const raw = localStorage.getItem('codeprep_current_user');
    return raw ? JSON.parse(raw) : null;
}

function isLoggedIn() {
    return !!getCurrentUser();
}

function logoutUser() {
    localStorage.removeItem('codeprep_current_user');
    window.location.href = 'auth.html';
}

function requireAuth() {
    if (!isLoggedIn()) {
        window.location.href = 'auth.html';
        return false;
    }
    return true;
}

function hydrateUserNav() {
    const user = getCurrentUser();
    if (!user) return;
    
    const nameEl = document.getElementById('nav-user-name');
    const avatarEl = document.getElementById('nav-user-avatar');
    const welcomeEl = document.getElementById('welcome-name');
    
    if (nameEl) nameEl.textContent = user.name || 'User';
    if (avatarEl) avatarEl.textContent = (user.name || 'U').charAt(0).toUpperCase();
    if (welcomeEl) welcomeEl.textContent = `Welcome back, ${user.name || 'User'}!`;
}

// ============================================
// PROBLEM LIBRARY LOGIC
// ============================================
let allProblems = []; // cache for filtering

async function loadProblems() {
    if (!requireAuth()) return;
    hydrateUserNav();

    const tbody = document.getElementById('problems-list');
    if (!tbody) return;

    try {
        const response = await fetch(`${API_BASE}/problems`);
        const problems = await response.json();
        allProblems = problems;
        renderProblems(problems);

    } catch (error) {
        console.error('Error loading problems:', error);
        tbody.innerHTML = '<tr><td colspan="7" class="px-6 py-4 text-center text-error">Failed to load problems. Make sure the Java backend is running on port 8080.</td></tr>';
    }
}

function renderProblems(problems) {
    const tbody = document.getElementById('problems-list');
    if (!tbody) return;
    
    tbody.innerHTML = '';
    
    problems.forEach(p => {
        const diffClass = p.difficulty === 'Easy' ? 'text-emerald-400' : (p.difficulty === 'Medium' ? 'text-amber-400' : 'text-rose-400');
        
        const tr = document.createElement('tr');
        tr.className = "hover:bg-surface-container-highest/40 transition-colors group cursor-pointer";
        tr.onclick = () => window.location.href = `workspace.html?id=${p.id}`;
        tr.innerHTML = `
            <td class="px-6 py-4 text-outline font-label">${p.id}</td>
            <td class="px-6 py-4 text-on-surface font-semibold group-hover:text-primary">${p.title}</td>
            <td class="px-6 py-4">
                <span class="flex items-center gap-2 text-sm">${p.company}</span>
            </td>
            <td class="px-6 py-4"><span class="px-2 py-1 bg-surface-variant rounded-md text-[10px] text-on-surface-variant font-label">${p.topic}</span></td>
            <td class="px-6 py-4"><span class="${diffClass} font-semibold text-xs">${p.difficulty}</span></td>
            <td class="px-6 py-4 text-outline">--%</td>
            <td class="px-6 py-4 text-center"><span class="material-symbols-outlined text-outline/30 text-lg">radio_button_unchecked</span></td>
        `;
        tbody.appendChild(tr);
    });

    if (problems.length === 0) {
        tbody.innerHTML = '<tr><td colspan="7" class="px-6 py-4 text-center text-outline">No problems found.</td></tr>';
    }

    // Update footer count
    const countEl = document.getElementById('problems-count');
    if (countEl) {
        countEl.textContent = `Showing ${problems.length} problem${problems.length !== 1 ? 's' : ''}`;
    }
}

function filterProblems() {
    const search = (document.getElementById('search-input')?.value || '').toLowerCase();
    const company = document.getElementById('filter-company')?.value || 'All';
    const topic = document.getElementById('filter-topic')?.value || 'All';
    const difficulty = document.getElementById('filter-difficulty')?.value || 'All';

    let filtered = allProblems.filter(p => {
        const matchSearch = !search || p.title.toLowerCase().includes(search) || p.description.toLowerCase().includes(search);
        const matchCompany = company === 'All' || p.company === company;
        const matchTopic = topic === 'All' || p.topic === topic;
        const matchDifficulty = difficulty === 'All' || p.difficulty === difficulty;
        return matchSearch && matchCompany && matchTopic && matchDifficulty;
    });

    renderProblems(filtered);
}

// ============================================
// DASHBOARD LOGIC
// ============================================
async function loadDashboard() {
    if (!requireAuth()) return;
    hydrateUserNav();

    const list = document.getElementById('recent-activity-list');
    if (!list) return;

    try {
        const response = await fetch(`${API_BASE}/problems`);
        const problems = await response.json();
        
        list.innerHTML = '';
        // Show the first 5 as "recent"
        problems.slice(0, 5).forEach(p => {
            const diffClass = p.difficulty === 'Easy' ? 'bg-green-900/30 text-green-400' : (p.difficulty === 'Medium' ? 'bg-yellow-900/30 text-yellow-400' : 'bg-red-900/30 text-red-400');
            list.innerHTML += `
                <tr class="hover:bg-surface-variant/20 transition-colors group cursor-pointer" onclick="window.location.href='workspace.html?id=${p.id}'">
                    <td class="px-6 py-4 text-on-surface font-medium">${p.title}</td>
                    <td class="px-6 py-4">
                        <span class="inline-flex items-center gap-1.5 text-xs text-outline font-medium">
                            <span class="material-symbols-outlined text-[14px]">radio_button_unchecked</span>
                            Not Attempted
                        </span>
                    </td>
                    <td class="px-6 py-4">
                        <span class="px-2 py-1 rounded text-[10px] font-bold uppercase tracking-wider ${diffClass}">${p.difficulty}</span>
                    </td>
                    <td class="px-6 py-4">
                        <button class="p-2 opacity-0 group-hover:opacity-100 transition-opacity">
                            <span class="material-symbols-outlined text-on-surface-variant">chevron_right</span>
                        </button>
                    </td>
                </tr>
            `;
        });
    } catch (e) {
        list.innerHTML = '<tr><td colspan="4" class="px-6 py-4 text-center text-outline">Server offline. Cannot load activity.</td></tr>';
    }
}

// ============================================
// WORKSPACE LOGIC
// ============================================
async function submitCode() {
    const code = document.getElementById('code-editor').value;
    const resPanel = document.getElementById('evaluation-result');
    const params = new URLSearchParams(window.location.search);
    const qid = params.get('id') || 1;

    resPanel.classList.remove('hidden');
    resPanel.innerHTML = '<div class="p-8 text-center text-outline animate-pulse">Compiling and running tests on Java Backend...</div>';

    try {
        const response = await fetch(`${API_BASE}/submit`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({
                questionId: parseInt(qid),
                code: code
            })
        });

        const result = await response.json();
        
        let html = '<div class="grid grid-cols-12 gap-6 mt-6">';
        
        if (!result.compiled) {
            html += `
            <div class="col-span-12 bg-red-900/20 border border-red-500/30 p-6 rounded-xl">
                <div class="flex items-center gap-3 text-red-400 mb-4">
                    <span class="material-symbols-outlined">error</span>
                    <strong class="font-headline font-bold">Compilation Error</strong>
                </div>
                <div class="text-sm font-mono text-red-300 whitespace-pre-wrap">${result.compilationError}</div>
            </div>`;
        } else {
            const barColor = result.score === 100 ? 'bg-green-500' : (result.score > 0 ? 'bg-amber-500' : 'bg-red-500');
            const textColor = result.score === 100 ? 'text-green-400' : (result.score > 0 ? 'text-amber-400' : 'text-red-400');
            
            html += `
            <div class="col-span-4 space-y-3">
                <div class="flex justify-between items-end mb-1">
                    <span class="text-xs font-label text-outline uppercase">${result.verdict}</span>
                    <span class="text-xl font-headline font-bold ${textColor}">${result.score}%</span>
                </div>
                <div class="w-full h-2 bg-surface-container-highest rounded-full overflow-hidden">
                    <div class="h-full ${barColor}" style="width: ${result.score}%"></div>
                </div>
            </div>
            
            <div class="col-span-8 bg-surface-container-highest/40 backdrop-blur-md p-4 rounded-xl border border-tertiary-container/10 relative overflow-hidden group">
                <div class="absolute -right-4 -top-4 w-16 h-16 bg-tertiary/10 blur-3xl rounded-full"></div>
                <div class="flex gap-3">
                    <div class="bg-tertiary/20 p-2 rounded-lg h-fit">
                        <span class="material-symbols-outlined text-tertiary text-lg">auto_awesome</span>
                    </div>
                    <div class="space-y-1">
                        <h4 class="text-xs font-label font-bold text-tertiary uppercase tracking-wider">AI Evaluation Verdict</h4>
                        <p class="text-[13px] text-on-surface/80 leading-relaxed font-body">
                            ${result.aiFeedback || 'Your solution has been evaluated by the local Java agent.'}
                        </p>
                    </div>
                </div>
            </div>`;
            
            // Test Cases
            html += `<div class="col-span-12 grid grid-cols-2 gap-4 mt-2">`;
            result.testResults.forEach((tr, i) => {
                const passClass = tr.passed ? 'bg-green-500/10 text-green-400' : 'bg-red-500/10 text-red-400';
                html += `
                <div class="bg-surface-container-lowest p-4 rounded-lg border border-outline-variant/10">
                    <div class="flex justify-between items-center mb-4">
                        <span class="text-xs font-label text-outline">Test Case ${i+1}: ${tr.testDescription}</span>
                        <span class="text-[10px] px-2 py-0.5 rounded font-bold uppercase tracking-wider ${passClass}">${tr.passed ? 'Passed' : 'Failed'}</span>
                    </div>
                    <div class="text-[11px] font-mono space-y-2">
                        <div><span class="text-outline">In:</span> <span class="text-on-surface">${tr.input}</span></div>
                        <div><span class="text-outline">Expected:</span> <span class="text-on-surface">${tr.expectedOutput}</span></div>
                        <div><span class="text-outline">Actual:</span> <span class="${tr.passed ? 'text-green-400' : 'text-red-400'}">${tr.actualOutput}</span></div>
                    </div>
                </div>`;
            });
            html += `</div>`;
        }
        
        html += `</div>`;
        resPanel.innerHTML = html;

    } catch (error) {
        resPanel.innerHTML = `
        <div class="mt-6 bg-red-900/20 border border-red-500/30 p-6 rounded-xl">
            <div class="flex items-center gap-3 text-red-400">
                <span class="material-symbols-outlined">wifi_off</span>
                <strong class="font-headline font-bold">Server Connection Error</strong>
            </div>
            <p class="mt-2 text-sm text-red-300">Could not connect to the Java backend. Make sure the server is running on port 8080.</p>
        </div>`;
    }
}

async function loadWorkspace() {
    if (!requireAuth()) return;
    hydrateUserNav();

    const urlParams = new URLSearchParams(window.location.search);
    const qid = urlParams.get('id');
    if (!qid) return;

    try {
        const response = await fetch(`${API_BASE}/problems`);
        const problems = await response.json();
        const p = problems.find(prob => prob.id == qid);

        if (p) {
            document.getElementById('problem-title').innerText = p.title;
            document.title = `${p.title} | LogicMint Workspace`;
            
            const diffSpan = document.getElementById('problem-difficulty');
            diffSpan.innerText = p.difficulty;
            diffSpan.className = 'px-3 py-1 text-xs font-label rounded-md border ' + 
                (p.difficulty === 'Easy' ? 'bg-green-500/10 text-green-400 border-green-500/20' : 
                (p.difficulty === 'Medium' ? 'bg-yellow-500/10 text-yellow-400 border-yellow-500/20' : 
                'bg-red-500/10 text-red-400 border-red-500/20'));
            
            document.getElementById('problem-description').innerHTML = p.description.replace(/\\n/g, '<br/>');
            
            // Set starting code
            const editor = document.getElementById('code-editor');
            if (editor && p.solutionTemplate && editor.value.trim() === '') {
                editor.value = p.solutionTemplate;
            }

            // Populate Examples
            const exContainer = document.getElementById('problem-examples');
            if (exContainer && p.testCases && p.testCases.length > 0) {
                exContainer.innerHTML = '';
                p.testCases.slice(0, 2).forEach((tc, idx) => {
                    exContainer.innerHTML += `
                    <h3 class="text-sm font-label font-bold text-on-surface-variant uppercase tracking-widest">Example ${idx + 1}</h3>
                    <div class="bg-surface-container-lowest p-6 rounded-xl space-y-3 font-mono text-sm border-l-4 border-primary">
                        <div class="flex gap-4">
                            <span class="text-outline">Input:</span>
                            <span class="text-on-surface">${tc.input.replace(/\\n/g, ' ')}</span>
                        </div>
                        <div class="flex gap-4">
                            <span class="text-outline">Output:</span>
                            <span class="text-secondary">${tc.expectedOutput}</span>
                        </div>
                        <p class="text-outline-variant text-[11px] mt-2 italic">${tc.description}</p>
                    </div>`;
                });
            }

            // Populate Test Cases (Bottom Tab Bar)
            const tcContainer = document.getElementById('problem-testcases');
            if (tcContainer && p.testCases) {
                tcContainer.innerHTML = '';
                p.testCases.forEach((tc, idx) => {
                    tcContainer.innerHTML += `
                    <div class="bg-surface-container-lowest p-4 rounded-lg border border-outline-variant/10">
                        <div class="flex justify-between items-center mb-2">
                            <span class="text-xs font-label text-outline">Case ${idx + 1}</span>
                            <span class="text-[10px] px-1.5 py-0.5 bg-surface-variant text-on-surface-variant rounded">Pending</span>
                        </div>
                        <div class="text-[11px] font-mono space-y-1">
                            <div class="text-outline">In: <span class="text-on-surface">${tc.input.replace(/\\n/g, ' ')}</span></div>
                            <div class="text-outline">Out: <span class="text-on-surface">${tc.expectedOutput}</span></div>
                        </div>
                    </div>`;
                });
            }
        }
    } catch (error) {
        console.error('Failed to load workspace data', error);
    }
}

// ============================================
// ROUTER
// ============================================
document.addEventListener('DOMContentLoaded', () => {
    const path = window.location.pathname;
    if (path.includes('index.html') || path.endsWith('/')) {
        loadDashboard();
    } else if (path.includes('problems.html')) {
        loadProblems();
    } else if (path.includes('workspace.html')) {
        loadWorkspace();
    } else if (path.includes('progress.html') || path.includes('algorithms.html')) {
        if (requireAuth()) hydrateUserNav();
    }
});
