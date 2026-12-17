/**
 * Traffic Fine Management System - Interactive Frontend Controller
 * Connects to Java backend API and visualizes all 4 DSA phases.
 */

// Live Server serves only static files, so its pages must call the Java API directly.
// When served by Main.java (including a custom port), use the same origin for UI and API.
const isLiveServer = ['5500', '5501'].includes(window.location.port);
const API_BASE = (window.location.protocol === 'file:' || isLiveServer) ? 'http://localhost:8080' : '';
let currentFines = [];
let currentUser = null;

// ============================================================================
// INITIALIZATION & AUTHENTICATION
// ============================================================================

document.addEventListener('DOMContentLoaded', () => {
    initAuth();
    initTabs();
    initModals();
});

function initAuth() {
    const savedUser = sessionStorage.getItem('tf_user');
    if (savedUser) {
        currentUser = JSON.parse(savedUser);
        showApp();
    } else {
        showLoginModal();
    }

    const loginForm = document.getElementById('login-form');
    loginForm.addEventListener('submit', async (e) => {
        e.preventDefault();
        const u = document.getElementById('username').value.trim();
        const p = document.getElementById('password').value.trim();
        const errDiv = document.getElementById('login-error');

        try {
            const res = await fetch(`${API_BASE}/api/auth/login`, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ username: u, password: p })
            });
            const data = await res.json();
            if (data.success) {
                currentUser = data;
                sessionStorage.setItem('tf_user', JSON.stringify(data));
                errDiv.classList.add('hidden');
                showApp();
            } else {
                errDiv.textContent = data.message || 'Invalid credentials';
                errDiv.classList.remove('hidden');
            }
        } catch (err) {
            errDiv.textContent = 'The Java server is not responding. Run run.bat in the extracted project folder, then open http://localhost:8080. Live Server alone cannot run the login service.';
            errDiv.classList.remove('hidden');
        }
    });
}

function fillLogin(u, p) {
    document.getElementById('username').value = u;
    document.getElementById('password').value = p;
    document.getElementById('login-form').dispatchEvent(new Event('submit'));
}

function showLoginModal() {
    document.getElementById('login-modal').classList.remove('hidden');
    document.getElementById('app-wrapper').classList.add('hidden');
}

function showApp() {
    document.getElementById('login-modal').classList.add('hidden');
    document.getElementById('app-wrapper').classList.remove('hidden');
    document.getElementById('nav-user-name').textContent = currentUser.name || currentUser.username;
    document.getElementById('nav-user-role').textContent = currentUser.role || 'Officer';

    loadAllData();
}

function logout() {
    sessionStorage.removeItem('tf_user');
    currentUser = null;
    showLoginModal();
}

// ============================================================================
// TABS CONTROLLER
// ============================================================================

function initTabs() {
    const tabBtns = document.querySelectorAll('.tab-btn');
    tabBtns.forEach(btn => {
        btn.addEventListener('click', () => {
            tabBtns.forEach(b => b.classList.remove('active'));
            document.querySelectorAll('.tab-pane').forEach(p => p.classList.remove('active'));

            btn.classList.add('active');
            const targetId = btn.getAttribute('data-tab');
            const targetPane = document.getElementById(targetId);
            if (targetPane) targetPane.classList.add('active');

            // Trigger tab specific visualizers
            if (targetId === 'tab-phase1') {
                renderLinkedListVisual();
                loadQueueVisual();
            } else if (targetId === 'tab-phase2') {
                loadBSTVisual();
                loadGraphVisual();
            } else if (targetId === 'tab-phase4') {
                loadGreedyShiftsList();
            }
        });
    });
}

// ============================================================================
// DATA FETCHING & HUB
// ============================================================================

async function loadAllData() {
    try {
        const res = await fetch(`${API_BASE}/api/fines`);
        currentFines = await res.json();
        renderFinesTable(currentFines);
        updateMetrics(currentFines);
        renderLinkedListVisual();
        loadQueueVisual();
    } catch (err) {
        console.error('Error loading fines:', err);
    }
}

function updateMetrics(fines) {
    document.getElementById('stat-total-fines').textContent = fines.length;
    document.getElementById('badge-total-fines').textContent = fines.length;

    let unpaidSum = 0;
    let contestedCount = 0;

    fines.forEach(f => {
        if (f.status === 'UNPAID' || f.status === 'CONTESTED') {
            unpaidSum += f.fineAmount;
        }
        if (f.status === 'CONTESTED') {
            contestedCount++;
        }
    });

    document.getElementById('stat-unpaid-amount').textContent = `₹${unpaidSum.toLocaleString('en-IN')}`;
    document.getElementById('stat-contested-count').textContent = contestedCount;
}

function renderFinesTable(fines) {
    const tbody = document.getElementById('fines-table-body');
    tbody.innerHTML = '';

    if (!fines || fines.length === 0) {
        tbody.innerHTML = `<tr><td colspan="9" style="text-align: center; color: var(--text-muted); padding: 2rem;">No citations found.</td></tr>`;
        return;
    }

    fines.forEach(f => {
        const tr = document.createElement('tr');
        const tagClass = getStatusTagClass(f.status);

        tr.innerHTML = `
            <td><strong>#${f.fineId}</strong></td>
            <td><code>${f.vehicleNumber}</code></td>
            <td>${escapeHtml(f.driverName)}</td>
            <td>${escapeHtml(f.violationType)}</td>
            <td><strong>₹${f.fineAmount.toLocaleString('en-IN')}</strong></td>
            <td>${escapeHtml(f.location)}</td>
            <td>${f.date}</td>
            <td><span class="tag ${tagClass}">${f.status}</span></td>
            <td>
                <div style="display: flex; gap: 0.35rem;">
                    <button class="btn btn-sm btn-outline" title="Contest this fine" onclick="openContestForId(${f.fineId}, '${escapeHtml(f.driverName)}')">⚖️ Contest</button>
                    <button class="btn btn-sm btn-outline" style="color: var(--rose);" title="Delete from Linked List & BST" onclick="deleteFineRecord(${f.fineId})">🗑️ Delete</button>
                </div>
            </td>
        `;
        tbody.appendChild(tr);
    });
}

function getStatusTagClass(status) {
    switch (status) {
        case 'PAID': return 'tag-paid';
        case 'UNPAID': return 'tag-unpaid';
        case 'CONTESTED': return 'tag-contested';
        case 'REVIEWED': return 'tag-reviewed';
        default: return 'tag-primary';
    }
}

function filterFinesTable() {
    const query = document.getElementById('filter-search').value.toLowerCase().trim();
    const status = document.getElementById('filter-status').value;

    const filtered = currentFines.filter(f => {
        const matchQuery = !query || 
            f.vehicleNumber.toLowerCase().includes(query) || 
            f.driverName.toLowerCase().includes(query) ||
            f.fineId.toString().includes(query);
        const matchStatus = !status || f.status === status;
        return matchQuery && matchStatus;
    });

    renderFinesTable(filtered);
}

// ============================================================================
// CRUD & ACTIONS
// ============================================================================

async function deleteFineRecord(fineId) {
    if (!confirm(`Are you sure you want to delete Fine #${fineId}? (Action can be undone via Stack)`)) return;
    try {
        const res = await fetch(`${API_BASE}/api/fines/delete?id=${fineId}`, { method: 'DELETE' });
        const data = await res.json();
        if (data.success) {
            loadAllData();
        }
    } catch (e) {
        alert('Failed to delete fine record: ' + e);
    }
}

async function undoLastAction() {
    try {
        const res = await fetch(`${API_BASE}/api/fines/undo`, { method: 'POST' });
        const data = await res.json();
        if (data.success) {
            alert(`LIFO Stack Pop Success! Rolled back Fine #${data.record.fineId} (${data.record.vehicleNumber})`);
            loadAllData();
        } else {
            alert(data.message || 'Undo stack is currently empty.');
        }
    } catch (e) {
        alert('Undo error: ' + e);
    }
}

async function generateRandomData(count) {
    try {
        const res = await fetch(`${API_BASE}/api/data/generate?count=${count}`, { method: 'POST' });
        const data = await res.json();
        if (data.success) {
            loadAllData();
        }
    } catch (e) {
        alert('Error generating random data: ' + e);
    }
}

async function resetToDefaults() {
    if (!confirm('Reset all citations, queue appeals, and BST back to seed 20 records?')) return;
    try {
        const res = await fetch(`${API_BASE}/api/data/reset`, { method: 'POST' });
        const data = await res.json();
        if (data.success) {
            loadAllData();
        }
    } catch (e) {
        alert('Reset error: ' + e);
    }
}

// ============================================================================
// PHASE 1: LINEAR DATA STRUCTURES
// ============================================================================

function renderLinkedListVisual() {
    const container = document.getElementById('ll-chain-container');
    if (!container) return;
    container.innerHTML = '';

    if (currentFines.length === 0) {
        container.innerHTML = '<div class="ll-null">[Head] -> NULL (Empty Linked List)</div>';
        return;
    }

    // Display first 8 nodes with visual chain
    const displayCount = Math.min(8, currentFines.length);
    for (let i = 0; i < displayCount; i++) {
        const f = currentFines[i];
        const nodeDiv = document.createElement('div');
        nodeDiv.className = 'll-node';
        nodeDiv.id = `ll-node-${i}`;
        nodeDiv.innerHTML = `
            <div class="ll-data">
                <strong>#${f.fineId}</strong>
                <span>${f.vehicleNumber}</span>
                <span>₹${f.fineAmount}</span>
            </div>
            <div class="ll-ptr">next</div>
        `;
        container.appendChild(nodeDiv);

        const arrowDiv = document.createElement('div');
        arrowDiv.className = 'll-arrow';
        arrowDiv.textContent = '➔';
        container.appendChild(arrowDiv);
    }

    if (currentFines.length > 8) {
        const moreDiv = document.createElement('div');
        moreDiv.className = 'll-node';
        moreDiv.innerHTML = `<div class="ll-data"><strong>+${currentFines.length - 8} more</strong><span>nodes</span></div>`;
        container.appendChild(moreDiv);

        const arrowDiv = document.createElement('div');
        arrowDiv.className = 'll-arrow';
        arrowDiv.textContent = '➔';
        container.appendChild(arrowDiv);
    }

    const nullDiv = document.createElement('div');
    nullDiv.className = 'll-null';
    nullDiv.textContent = 'NULL';
    container.appendChild(nullDiv);
}

function animateLinkedListTraversal() {
    const nodes = document.querySelectorAll('.ll-node');
    if (!nodes || nodes.length === 0) return;

    let idx = 0;
    const interval = setInterval(() => {
        nodes.forEach(n => n.classList.remove('highlighted'));
        if (idx < nodes.length) {
            nodes[idx].classList.add('highlighted');
            idx++;
        } else {
            clearInterval(interval);
            setTimeout(() => {
                nodes.forEach(n => n.classList.remove('highlighted'));
            }, 800);
        }
    }, 400);
}

// Expression Evaluator (Stack)
async function evaluateExpression() {
    const expr = document.getElementById('expr-input').value.trim();
    const box = document.getElementById('expr-result-box');
    box.classList.remove('hidden');

    try {
        const res = await fetch(`${API_BASE}/api/expression/eval`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ expression: expr })
        });
        const data = await res.json();

        if (data.valid) {
            box.innerHTML = `
                <div style="color: var(--emerald); font-weight: bold; margin-bottom: 0.5rem;">✓ Valid Formula (Balanced Parentheses Stack Check Passed)</div>
                <div><strong>Infix Input:</strong> <code>${escapeHtml(data.infix)}</code></div>
                <div><strong>Postfix (RPN):</strong> <code>${escapeHtml(data.postfix)}</code></div>
                <div style="font-size: 1.1rem; margin-top: 0.5rem; color: var(--cyan);">
                    <strong>Evaluated Penalty:</strong> ₹${data.result.toLocaleString('en-IN', { minimumFractionDigits: 2 })}
                </div>
                <div style="margin-top: 0.5rem; border-top: 1px solid var(--border-color); padding-top: 0.4rem; color: var(--text-muted);">
                    ${data.steps.map(s => `<div>• ${escapeHtml(s)}</div>`).join('')}
                </div>
            `;
        } else {
            box.innerHTML = `
                <div style="color: var(--rose); font-weight: bold;">✕ Evaluation Error</div>
                <div>${escapeHtml(data.error || 'Invalid expression syntax')}</div>
            `;
        }
    } catch (e) {
        box.innerHTML = `<div style="color: var(--rose);">Error communicating with server: ${e}</div>`;
    }
}

function setFormula(formula) {
    document.getElementById('expr-input').value = formula;
    evaluateExpression();
}

// Queue Pipeline Visual
async function loadQueueVisual() {
    const container = document.getElementById('queue-chain-container');
    if (!container) return;
    try {
        const res = await fetch(`${API_BASE}/api/queue`);
        const queue = await res.json();

        container.innerHTML = '';
        if (queue.length === 0) {
            container.innerHTML = '<div style="color: var(--text-muted); font-size: 0.85rem;">Queue is empty. No contested citations pending.</div>';
            return;
        }

        queue.forEach((item, idx) => {
            const div = document.createElement('div');
            div.className = 'queue-node';
            div.innerHTML = `
                <div style="color: var(--cyan); font-weight: bold;">${idx === 0 ? '[FRONT] ' : ''}Appeal #${item.appealId}</div>
                <div>Fine #${item.fineId}</div>
                <div style="color: var(--text-secondary); font-size: 0.7rem;">${escapeHtml(item.citizenName)}</div>
            `;
            container.appendChild(div);

            if (idx < queue.length - 1) {
                const arrow = document.createElement('div');
                arrow.className = 'll-arrow';
                arrow.textContent = '➔';
                container.appendChild(arrow);
            }
        });
    } catch (e) {
        console.error('Error loading queue:', e);
    }
}

async function dequeueDispute() {
    try {
        const res = await fetch(`${API_BASE}/api/queue/dequeue`, { method: 'POST' });
        const data = await res.json();
        const alertBox = document.getElementById('dequeued-alert');
        alertBox.classList.remove('hidden');

        if (data.success) {
            alertBox.className = 'alert-box success mt-3';
            alertBox.innerHTML = `
                <strong>FIFO Dequeued & Reviewed:</strong> Appeal #${data.appeal.appealId} for Fine #${data.appeal.fineId}<br>
                Applicant: <em>${escapeHtml(data.appeal.citizenName)}</em> | Reason: "${escapeHtml(data.appeal.reason)}"
            `;
            loadAllData();
        } else {
            alertBox.className = 'alert-box error mt-3';
            alertBox.textContent = data.message || 'No pending appeals in queue.';
        }
    } catch (e) {
        alert('Dequeue error: ' + e);
    }
}

// ============================================================================
// PHASE 2: BST & GRAPH STRUCTURES
// ============================================================================

async function loadBSTVisual() {
    const container = document.getElementById('bst-tree-container');
    if (!container) return;
    try {
        const res = await fetch(`${API_BASE}/api/bst/tree`);
        const treeData = await res.json();

        container.innerHTML = '';
        if (!treeData) {
            container.innerHTML = '<div style="color: var(--text-muted);">BST is empty.</div>';
            return;
        }

        // Render SVG Tree
        const svg = document.createElementNS('http://www.w3.org/2000/svg', 'svg');
        svg.setAttribute('width', '100%');
        svg.setAttribute('height', '360');
        svg.style.overflow = 'visible';

        renderBSTNode(svg, treeData, 450, 40, 200, 1);
        container.appendChild(svg);
    } catch (e) {
        console.error('Error rendering BST:', e);
    }
}

function renderBSTNode(svg, node, x, y, xOffset, depth) {
    if (!node) return;

    // Left child
    if (node.left) {
        const nextX = x - xOffset;
        const nextY = y + 70;
        const line = document.createElementNS('http://www.w3.org/2000/svg', 'line');
        line.setAttribute('x1', x);
        line.setAttribute('y1', y);
        line.setAttribute('x2', nextX);
        line.setAttribute('y2', nextY);
        line.setAttribute('stroke', '#334155');
        line.setAttribute('stroke-width', '2');
        svg.appendChild(line);

        renderBSTNode(svg, node.left, nextX, nextY, xOffset / 1.8, depth + 1);
    }

    // Right child
    if (node.right) {
        const nextX = x + xOffset;
        const nextY = y + 70;
        const line = document.createElementNS('http://www.w3.org/2000/svg', 'line');
        line.setAttribute('x1', x);
        line.setAttribute('y1', y);
        line.setAttribute('x2', nextX);
        line.setAttribute('y2', nextY);
        line.setAttribute('stroke', '#334155');
        line.setAttribute('stroke-width', '2');
        svg.appendChild(line);

        renderBSTNode(svg, node.right, nextX, nextY, xOffset / 1.8, depth + 1);
    }

    // Circle Node
    const g = document.createElementNS('http://www.w3.org/2000/svg', 'g');
    g.id = `bst-node-${node.fineId}`;

    const circle = document.createElementNS('http://www.w3.org/2000/svg', 'circle');
    circle.setAttribute('cx', x);
    circle.setAttribute('cy', y);
    circle.setAttribute('r', '22');
    circle.setAttribute('fill', '#1e293b');
    circle.setAttribute('stroke', '#06b6d4');
    circle.setAttribute('stroke-width', '2');
    g.appendChild(circle);

    const text = document.createElementNS('http://www.w3.org/2000/svg', 'text');
    text.setAttribute('x', x);
    text.setAttribute('y', y + 5);
    text.setAttribute('text-anchor', 'middle');
    text.setAttribute('fill', '#f8fafc');
    text.setAttribute('font-size', '11px');
    text.setAttribute('font-weight', 'bold');
    text.setAttribute('font-family', 'JetBrains Mono');
    text.textContent = node.fineId;
    g.appendChild(text);

    svg.appendChild(g);
}

async function searchBST() {
    const id = document.getElementById('bst-search-id').value;
    const box = document.getElementById('bst-search-result');
    box.classList.remove('hidden');

    try {
        const res = await fetch(`${API_BASE}/api/bst/search?id=${id}`);
        const data = await res.json();

        if (data.found) {
            box.innerHTML = `
                <span style="color: var(--emerald); font-weight: bold;">✓ Fine Found in BST:</span><br>
                <strong>Challan #${data.record.fineId}</strong>: ${escapeHtml(data.record.vehicleNumber)} - ${escapeHtml(data.record.driverName)} 
                (₹${data.record.fineAmount}) • Status: ${data.record.status}
            `;
            // Highlight node in SVG
            document.querySelectorAll('#bst-tree-container circle').forEach(c => c.setAttribute('fill', '#1e293b'));
            const targetGroup = document.getElementById(`bst-node-${id}`);
            if (targetGroup) {
                targetGroup.querySelector('circle').setAttribute('fill', '#0284c7');
            }
        } else {
            box.innerHTML = `<span style="color: var(--rose);">✕ Fine ID ${id} not found in Binary Search Tree.</span>`;
        }
    } catch (e) {
        box.innerHTML = `<span style="color: var(--rose);">Search error: ${e}</span>`;
    }
}

async function runTraversal(mode) {
    const box = document.getElementById('traversal-output-box');
    const title = document.getElementById('traversal-title');
    const chips = document.getElementById('traversal-chips');
    box.classList.remove('hidden');

    try {
        const res = await fetch(`${API_BASE}/api/bst/traversals`);
        const data = await res.json();
        const records = data[mode] || [];

        title.textContent = `${mode.toUpperCase()} Traversal Output (${records.length} Nodes Visited):`;
        chips.innerHTML = '';

        records.forEach(r => {
            const chip = document.createElement('span');
            chip.className = 'chip';
            chip.style.borderColor = 'var(--cyan)';
            chip.innerHTML = `<strong>#${r.fineId}</strong> (${r.vehicleNumber})`;
            chips.appendChild(chip);
        });
    } catch (e) {
        chips.innerHTML = `<div>Error fetching traversals: ${e}</div>`;
    }
}

// City Traffic Graph
let cachedGraph = null;

async function loadGraphVisual() {
    try {
        const res = await fetch(`${API_BASE}/api/graph`);
        cachedGraph = await res.json();

        renderGraphMatrix(cachedGraph);
        renderGraphList(cachedGraph);
        renderGraphSVG(cachedGraph);
    } catch (e) {
        console.error('Error loading graph:', e);
    }
}

function renderGraphMatrix(graph) {
    const container = document.getElementById('graph-matrix-view');
    if (!container) return;

    let html = '<table class="matrix-table"><thead><tr><th>Checkpoints</th>';
    graph.vertices.forEach(v => {
        html += `<th>J${v.id}</th>`;
    });
    html += '</tr></thead><tbody>';

    for (let i = 0; i < graph.vertices.length; i++) {
        html += `<tr><th>J${i}: ${escapeHtml(graph.vertices[i].name)}</th>`;
        for (let j = 0; j < graph.vertices.length; j++) {
            const w = graph.adjacencyMatrix[i][j];
            if (w > 0) {
                html += `<td class="has-edge">${w} km</td>`;
            } else {
                html += `<td>-</td>`;
            }
        }
        html += '</tr>';
    }
    html += '</tbody></table>';
    container.innerHTML = html;
}

function renderGraphList(graph) {
    const container = document.getElementById('graph-list-view');
    if (!container) return;

    let html = '';
    graph.adjacencyList.forEach(item => {
        const nbrs = item.neighbors.map(n => `[➔ ${escapeHtml(n.targetName)} (${n.weight} km)]`).join(' ');
        html += `<div class="adj-list-item"><strong>${escapeHtml(item.vertex)}</strong>: ${nbrs || 'None'}</div>`;
    });
    container.innerHTML = html;
}

function switchGraphView(type) {
    const matrixView = document.getElementById('graph-matrix-view');
    const listView = document.getElementById('graph-list-view');
    const btns = document.querySelectorAll('.tab-sub-btn');

    if (type === 'matrix') {
        matrixView.classList.remove('hidden');
        listView.classList.add('hidden');
        btns[0].classList.add('active');
        btns[1].classList.remove('active');
    } else {
        matrixView.classList.add('hidden');
        listView.classList.remove('hidden');
        btns[0].classList.remove('active');
        btns[1].classList.add('active');
    }
}

function renderGraphSVG(graph) {
    const container = document.getElementById('graph-svg-container');
    if (!container) return;
    container.innerHTML = '';

    const svg = document.createElementNS('http://www.w3.org/2000/svg', 'svg');
    svg.setAttribute('width', '100%');
    svg.setAttribute('height', '100%');
    svg.setAttribute('viewBox', '0 0 600 320');

    // Coordinate positions for 7 checkpoints
    const coords = [
        { x: 300, y: 150 }, // 0: HQ (Center)
        { x: 180, y: 80 },  // 1: MG Road (NW)
        { x: 420, y: 80 },  // 2: Metro (NE)
        { x: 520, y: 180 }, // 3: Toll Plaza (E)
        { x: 100, y: 220 }, // 4: Cyber Hub (SW)
        { x: 300, y: 260 }, // 5: Outer Ring Road (S)
        { x: 480, y: 280 }  // 6: Airport (SE)
    ];

    // Draw edges
    for (let i = 0; i < graph.vertices.length; i++) {
        for (let j = i + 1; j < graph.vertices.length; j++) {
            const w = graph.adjacencyMatrix[i][j];
            if (w > 0) {
                const line = document.createElementNS('http://www.w3.org/2000/svg', 'line');
                line.setAttribute('x1', coords[i].x);
                line.setAttribute('y1', coords[i].y);
                line.setAttribute('x2', coords[j].x);
                line.setAttribute('y2', coords[j].y);
                line.setAttribute('stroke', '#334155');
                line.setAttribute('stroke-width', '2');
                line.id = `edge-${i}-${j}`;
                svg.appendChild(line);

                // Distance label
                const midX = (coords[i].x + coords[j].x) / 2;
                const midY = (coords[i].y + coords[j].y) / 2;
                const distText = document.createElementNS('http://www.w3.org/2000/svg', 'text');
                distText.setAttribute('x', midX);
                distText.setAttribute('y', midY - 4);
                distText.setAttribute('text-anchor', 'middle');
                distText.setAttribute('fill', '#94a3b8');
                distText.setAttribute('font-size', '9px');
                distText.textContent = `${w}km`;
                svg.appendChild(distText);
            }
        }
    }

    // Draw vertex nodes
    graph.vertices.forEach((v, idx) => {
        const c = coords[idx];
        const g = document.createElementNS('http://www.w3.org/2000/svg', 'g');
        g.id = `graph-node-${idx}`;

        const circle = document.createElementNS('http://www.w3.org/2000/svg', 'circle');
        circle.setAttribute('cx', c.x);
        circle.setAttribute('cy', c.y);
        circle.setAttribute('r', '16');
        circle.setAttribute('fill', '#0f172a');
        circle.setAttribute('stroke', '#38bdf8');
        circle.setAttribute('stroke-width', '2');
        g.appendChild(circle);

        const text = document.createElementNS('http://www.w3.org/2000/svg', 'text');
        text.setAttribute('x', c.x);
        text.setAttribute('y', c.y + 4);
        text.setAttribute('text-anchor', 'middle');
        text.setAttribute('fill', '#f8fafc');
        text.setAttribute('font-size', '10px');
        text.setAttribute('font-weight', 'bold');
        text.textContent = `J${v.id}`;
        g.appendChild(text);

        const label = document.createElementNS('http://www.w3.org/2000/svg', 'text');
        label.setAttribute('x', c.x);
        label.setAttribute('y', c.y + 28);
        label.setAttribute('text-anchor', 'middle');
        label.setAttribute('fill', '#cbd5e1');
        label.setAttribute('font-size', '9px');
        label.textContent = v.name.split(' ')[0]; // short name
        g.appendChild(label);

        svg.appendChild(g);
    });

    container.appendChild(svg);
}

async function runGraphTraversal(type) {
    const start = document.getElementById('graph-start-node').value;
    const resBox = document.getElementById('graph-traversal-res');
    resBox.classList.remove('hidden');

    try {
        const res = await fetch(`${API_BASE}/api/graph/${type}?start=${start}`);
        const data = await res.json();

        resBox.innerHTML = `<strong>${type.toUpperCase()} Traversal Order:</strong> ` + 
            data.traversal.map(t => `<span class="chip">J${t.id}: ${escapeHtml(t.name)}</span>`).join(' ➔ ');

        // Animate nodes in SVG
        animateGraphTraversal(data.traversal.map(t => t.id));
    } catch (e) {
        resBox.innerHTML = `Error running graph traversal: ${e}`;
    }
}

function animateGraphTraversal(nodeIds) {
    // Reset nodes
    document.querySelectorAll('#graph-svg-container circle').forEach(c => {
        c.setAttribute('fill', '#0f172a');
        c.setAttribute('stroke', '#38bdf8');
    });

    let idx = 0;
    const interval = setInterval(() => {
        if (idx < nodeIds.length) {
            const g = document.getElementById(`graph-node-${nodeIds[idx]}`);
            if (g) {
                const circle = g.querySelector('circle');
                circle.setAttribute('fill', '#0284c7');
                circle.setAttribute('stroke', '#34d399');
            }
            idx++;
        } else {
            clearInterval(interval);
        }
    }, 450);
}

async function runDijkstraShortestPath() {
    const src = document.getElementById('graph-start-node').value;
    const dest = document.getElementById('graph-dest-node').value;
    const resBox = document.getElementById('graph-traversal-res');
    resBox.classList.remove('hidden');

    try {
        const res = await fetch(`${API_BASE}/api/graph/shortest-path?src=${src}&dest=${dest}`);
        const data = await res.json();

        resBox.innerHTML = `
            <div style="color: var(--emerald); font-weight: bold;">⚡ Dijkstra Shortest Patrol Route:</div>
            <div><strong>Shortest Distance:</strong> ${data.distanceKm} km</div>
            <div><strong>Interception Route:</strong> <span style="color: var(--cyan);">${escapeHtml(data.path)}</span></div>
        `;
    } catch (e) {
        resBox.innerHTML = `Dijkstra calculation error: ${e}`;
    }
}

// ============================================================================
// PHASE 3: SEARCHING & SORTING BENCHMARKS
// ============================================================================

async function runSearchBenchmark() {
    const id = document.getElementById('search-target-id').value;

    try {
        // Run Linear Search
        const linearRes = await (await fetch(`${API_BASE}/api/search?type=linear&id=${id}`)).json();
        document.getElementById('linear-time').textContent = `${linearRes.durationMicros} µs`;
        document.getElementById('linear-comps').textContent = linearRes.comparisons;
        document.getElementById('linear-status').textContent = linearRes.found ? `Found at index ${linearRes.index}` : 'Not Found';
        document.getElementById('linear-trace').innerHTML = linearRes.steps.map(s => `<div>${escapeHtml(s)}</div>`).join('');

        // Run Binary Search
        const binaryRes = await (await fetch(`${API_BASE}/api/search?type=binary&id=${id}`)).json();
        document.getElementById('binary-time').textContent = `${binaryRes.durationMicros} µs`;
        document.getElementById('binary-comps').textContent = binaryRes.comparisons;
        document.getElementById('binary-status').textContent = binaryRes.found ? `Found at index ${binaryRes.index}` : 'Not Found';
        document.getElementById('binary-trace').innerHTML = binaryRes.steps.map(s => `<div>${escapeHtml(s)}</div>`).join('');

    } catch (e) {
        alert('Search benchmark error: ' + e);
    }
}

async function runSortingBenchmark() {
    const field = document.getElementById('sort-field').value;
    const asc = document.getElementById('sort-order').value;

    try {
        // Run Merge Sort
        const mergeRes = await (await fetch(`${API_BASE}/api/sort?algo=mergesort&field=${field}&asc=${asc}`)).json();
        document.getElementById('merge-comps').textContent = mergeRes.comparisons;
        document.getElementById('merge-swaps').textContent = `${mergeRes.swapsOrMerges} merges`;
        document.getElementById('merge-time').textContent = `${mergeRes.durationMicros} µs`;

        // Run Quick Sort
        const quickRes = await (await fetch(`${API_BASE}/api/sort?algo=quicksort&field=${field}&asc=${asc}`)).json();
        document.getElementById('quick-comps').textContent = quickRes.comparisons;
        document.getElementById('quick-swaps').textContent = `${quickRes.swapsOrMerges} partitions/swaps`;
        document.getElementById('quick-time').textContent = `${quickRes.durationMicros} µs`;

        // Populate Sorted Preview table
        const tbody = document.getElementById('sorted-table-body');
        tbody.innerHTML = '';
        quickRes.data.forEach(r => {
            const tr = document.createElement('tr');
            tr.innerHTML = `
                <td><strong>#${r.fineId}</strong></td>
                <td><code>${r.vehicleNumber}</code></td>
                <td>${escapeHtml(r.driverName)}</td>
                <td>${escapeHtml(r.violationType)}</td>
                <td><strong>₹${r.fineAmount.toLocaleString('en-IN')}</strong></td>
                <td>${r.date}</td>
                <td><span class="tag ${getStatusTagClass(r.status)}">${r.status}</span></td>
            `;
            tbody.appendChild(tr);
        });

    } catch (e) {
        alert('Sorting benchmark error: ' + e);
    }
}

// ============================================================================
// PHASE 4: ADVANCED ALGORITHMS
// ============================================================================

async function loadGreedyShiftsList() {
    try {
        const res = await fetch(`${API_BASE}/api/algorithms/greedy`);
        const data = await res.json();
        const container = document.getElementById('greedy-shifts-list');
        if (!container) return;

        container.innerHTML = '';
        data.all.forEach(s => {
            const div = document.createElement('div');
            div.className = 'shift-card';
            div.id = `shift-card-${s.id}`;
            div.innerHTML = `
                <div>
                    <strong>Shift #${s.id}: ${escapeHtml(s.checkpointName)}</strong><br>
                    <span style="color: var(--text-muted);">Window: ${String(s.startHour).padStart(2, '0')}:00 - ${String(s.endHour).padStart(2, '0')}:00</span>
                </div>
                <div style="text-align: right;">
                    <span class="tag tag-primary">~${s.expectedViolations} violations</span>
                </div>
            `;
            container.appendChild(div);
        });
    } catch (e) {
        console.error('Error loading shifts:', e);
    }
}

async function solveGreedyShifts() {
    try {
        const res = await fetch(`${API_BASE}/api/algorithms/greedy`);
        const data = await res.json();

        // Highlight selected shifts
        document.querySelectorAll('.shift-card').forEach(c => {
            c.className = 'shift-card rejected';
        });

        data.selected.forEach(s => {
            const card = document.getElementById(`shift-card-${s.id}`);
            if (card) card.className = 'shift-card selected';
        });

        // Decision Log
        const box = document.getElementById('greedy-decision-box');
        box.innerHTML = `
            <div style="color: var(--emerald); font-weight: bold; margin-bottom: 0.5rem;">
                ✓ Optimal Schedule: Selected ${data.totalSelected} of ${data.totalAvailable} non-overlapping shifts.
            </div>
            ${data.decisionLog.map(d => `<div>• ${escapeHtml(d)}</div>`).join('')}
        `;
    } catch (e) {
        alert('Greedy algorithm error: ' + e);
    }
}

async function solveKnapsackDP() {
    const cap = document.getElementById('knapsack-capacity').value;
    const sumBox = document.getElementById('knapsack-summary-box');
    sumBox.classList.remove('hidden');

    try {
        const res = await fetch(`${API_BASE}/api/algorithms/knapsack?capacity=${cap}`);
        const data = await res.json();

        sumBox.innerHTML = `
            <div style="color: var(--emerald); font-weight: bold;">
                Optimal Fine Audit Subset (Shift Limit: ${data.maxCapacityHours} Hours):
            </div>
            <div style="font-size: 1.2rem; color: var(--cyan); margin: 0.35rem 0;">
                <strong>Max Recovered Revenue: ₹${data.maxFineRecovered.toLocaleString('en-IN')}</strong>
            </div>
            <div>Selected ${data.selectedFines.length} Violations to Audit: ` + 
            data.selectedFines.map(f => `<span class="chip">#${f.fineId} (${f.vehicleNumber}: ₹${f.fineAmount})</span>`).join(' ') +
            `</div>`;

        // Render 2D DP table
        const gridContainer = document.getElementById('dp-matrix-container');
        let html = '<table class="dp-table"><thead><tr><th>Item \\ Cap (Hrs)</th>';
        for (let w = 0; w <= data.maxCapacityHours; w++) {
            html += `<th>${w}h</th>`;
        }
        html += '</tr></thead><tbody>';

        for (let i = 0; i <= data.numItems; i++) {
            html += `<tr><th>Item ${i}</th>`;
            for (let w = 0; w <= data.maxCapacityHours; w++) {
                const val = data.dpTable[i][w];
                const isOptimal = (i === data.numItems && w === data.maxCapacityHours);
                html += `<td class="${isOptimal ? 'optimal-cell' : ''}">₹${val}</td>`;
            }
            html += '</tr>';
        }
        html += '</tbody></table>';
        gridContainer.innerHTML = html;

    } catch (e) {
        alert('Knapsack DP error: ' + e);
    }
}

async function solveBacktrackingRoutes() {
    const src = document.getElementById('bt-src').value;
    const dest = document.getElementById('bt-dest').value;
    const box = document.getElementById('bt-results-box');
    const list = document.getElementById('bt-routes-list');
    box.classList.remove('hidden');

    try {
        const res = await fetch(`${API_BASE}/api/algorithms/backtracking?src=${src}&dest=${dest}`);
        const data = await res.json();

        list.innerHTML = '';
        if (data.totalPathsFound === 0) {
            list.innerHTML = '<div>No acyclic routes found between selected checkpoints.</div>';
            return;
        }

        data.paths.forEach((p, idx) => {
            const div = document.createElement('div');
            div.className = 'route-item';
            div.innerHTML = `<strong>Route #${idx + 1}:</strong> ${p.join(' ➔ ')}`;
            list.appendChild(div);
        });
    } catch (e) {
        alert('Backtracking error: ' + e);
    }
}

// ============================================================================
// MODALS
// ============================================================================

function initModals() {
    window.addEventListener('click', (e) => {
        if (e.target.classList.contains('modal-overlay')) {
            e.target.classList.add('hidden');
        }
    });
}

function openAddFineModal() {
    document.getElementById('modal-add-fine').classList.remove('hidden');
}

function openContestModal() {
    document.getElementById('modal-contest').classList.remove('hidden');
}

function openContestForId(fineId, driverName) {
    document.getElementById('contest-fine-id').value = fineId;
    document.getElementById('contest-name').value = driverName || '';
    openContestModal();
}

function closeModal(id) {
    document.getElementById(id).classList.add('hidden');
}

async function submitAddFine(e) {
    e.preventDefault();
    const payload = {
        vehicleNumber: document.getElementById('add-vehicle').value.trim(),
        driverName: document.getElementById('add-driver').value.trim(),
        violationType: document.getElementById('add-violation').value,
        fineAmount: document.getElementById('add-amount').value,
        location: document.getElementById('add-location').value,
        date: new Date().toISOString().slice(0, 10)
    };

    try {
        const res = await fetch(`${API_BASE}/api/fines/add`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(payload)
        });
        const created = await res.json();
        closeModal('modal-add-fine');
        e.target.reset();
        loadAllData();
        alert(`Citation #${created.fineId} successfully inserted into Linked List and BST!`);
    } catch (err) {
        alert('Error adding fine: ' + err);
    }
}

async function submitContest(e) {
    e.preventDefault();
    const payload = {
        fineId: document.getElementById('contest-fine-id').value,
        citizenName: document.getElementById('contest-name').value.trim(),
        reason: document.getElementById('contest-reason').value.trim()
    };

    try {
        const res = await fetch(`${API_BASE}/api/queue/enqueue`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(payload)
        });
        const appeal = await res.json();
        closeModal('modal-contest');
        e.target.reset();
        loadAllData();
        alert(`Dispute Appeal #${appeal.appealId} enqueued into Dispute FIFO Queue! Status of Fine #${payload.fineId} updated to CONTESTED.`);
    } catch (err) {
        alert('Error submitting contest: ' + err);
    }
}

function escapeHtml(text) {
    if (!text) return '';
    const map = {
        '&': '&amp;',
        '<': '&lt;',
        '>': '&gt;',
        '"': '&quot;',
        "'": '&#039;'
    };
    return text.toString().replace(/[&<>"']/g, m => map[m]);
}
