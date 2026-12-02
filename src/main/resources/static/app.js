
let authMode = 'login';
let currentUser = null;
let selectedTopic = null;
let currentMode = 'PUZZLE';

window.onload = () => {
    const saved = localStorage.getItem('codequest_user');
    if (saved) {
        currentUser = JSON.parse(saved);
        showDashboard();
    }
};

function switchAuthMode(mode) {
    authMode = mode;
    document.getElementById('tab-login').classList.toggle('active', mode === 'login');
    document.getElementById('tab-signup').classList.toggle('active', mode === 'signup');
    document.getElementById('name-field').classList.toggle('hidden', mode === 'login');
    document.getElementById('auth-submit-btn').innerText =
        mode === 'login' ? 'Login to CodeQuest' : 'Create Account & Start';
    document.getElementById('auth-error').innerText = '';
}

async function handleAuth(event) {
    event.preventDefault();
    const email = document.getElementById('email').value.trim();
    const password = document.getElementById('password').value.trim();
    const fullName = document.getElementById('fullName').value.trim();

    const url = authMode === 'login' ? '/api/auth/login' : '/api/auth/signup';
    const body = authMode === 'login' ? { email, password } : { fullName, email, password };

    try {
        const res = await fetch(url, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(body)
        });
        const data = await res.json();
        if (!res.ok) {
            document.getElementById('auth-error').innerText = data.message || 'Authentication failed';
            return;
        }
        currentUser = data;
        localStorage.setItem('codequest_user', JSON.stringify(currentUser));
        showDashboard();
    } catch (err) {
        document.getElementById('auth-error').innerText = 'Server error. Make sure Spring Boot is running.';
    }
}

function showDashboard() {
    document.getElementById('auth-section').classList.add('hidden');
    document.getElementById('dashboard-section').classList.remove('hidden');
    document.getElementById('user-greeting').innerText = `Hi, ${currentUser.fullName || currentUser.email}`;
    document.getElementById('user-xp').innerText = `${currentUser.points} XP`;
    loadTopics('ALL');
}

function logout() {
    localStorage.removeItem('codequest_user');
    location.reload();
}

async function loadTopics(level, btnElement) {
    if (btnElement) {
        document.querySelectorAll('.level-btn').forEach(b => b.classList.remove('active'));
        btnElement.classList.add('active');
    }

    const res = await fetch(`/api/content/topics?level=${level}`);
    const topics = await res.json();
    const grid = document.getElementById('topics-grid');
    grid.innerHTML = '';

    topics.forEach((topic, index) => {
        const card = document.createElement('div');
        card.className = 'topic-card';
        card.id = `topic-card-${topic.id}`;
        card.innerHTML = `
            <span class="badge ${topic.level}">${topic.level}</span>
            <h3>${topic.title}</h3>
            <p style="color:#64748b; font-size:0.88rem; margin:0;">${topic.description}</p>
            <div class="topic-meta">
                <span>${topic.puzzleCount} Puzzles</span>
                <span>${topic.mcqCount} MCQs</span>
                <span>${topic.blankCount} Blanks</span>
                <span>${topic.codeCount} Code</span>
                <span>${topic.interviewCount} Interview</span>
            </div>
        `;
        card.onclick = () => openTopic(topic);
        grid.appendChild(card);

        if (index === 0 && !selectedTopic) {
            openTopic(topic);
        }
    });
}

function openTopic(topic) {
    selectedTopic = topic;
    document.querySelectorAll('.topic-card').forEach(c => c.classList.remove('selected'));
    const activeCard = document.getElementById(`topic-card-${topic.id}`);
    if (activeCard) activeCard.classList.add('selected');

    document.getElementById('workspace').classList.remove('hidden');
    document.getElementById('selected-topic-title').innerText = topic.title;
    const lvlBadge = document.getElementById('selected-topic-level');
    lvlBadge.innerText = topic.level;
    lvlBadge.className = `badge ${topic.level}`;

    document.getElementById('cnt-PUZZLE').innerText = topic.puzzleCount;
    document.getElementById('cnt-MCQ').innerText = topic.mcqCount;
    document.getElementById('cnt-FILL_BLANK').innerText = topic.blankCount;
    document.getElementById('cnt-CODE_PRACTICE').innerText = topic.codeCount;
    document.getElementById('cnt-INTERVIEW').innerText = topic.interviewCount;

    const puzzleBtn = document.getElementById('btn-PUZZLE');
    selectMode('PUZZLE', puzzleBtn);
}

async function selectMode(mode, btnElement) {
    currentMode = mode;
    document.querySelectorAll('.mode-btn').forEach(b => b.classList.remove('active'));
    if (btnElement) btnElement.classList.add('active');

    const container = document.getElementById('activity-container');
    container.innerHTML = '<p>Loading...</p>';

    if (mode === 'INTERVIEW') {
        const res = await fetch(`/api/content/interview/${selectedTopic.id}`);
        const items = await res.json();
        renderInterviewQuestions(items);
    } else {
        const res = await fetch(`/api/content/questions/${selectedTopic.id}/${mode}`);
        const questions = await res.json();
        renderPracticeQuestions(questions);
    }
}

function renderPracticeQuestions(questions) {
    const container = document.getElementById('activity-container');
    if (questions.length === 0) {
        container.innerHTML = '<p>No items available in this section yet.</p>';
        return;
    }

    container.innerHTML = '';
    questions.forEach((q, idx) => {
        const card = document.createElement('div');
        card.className = 'q-card';

        const snippetHtml = q.codeSnippet ? `<pre>${escapeHtml(q.codeSnippet)}</pre>` : '';
        let inputHtml = '';

        if (q.type === 'MCQ') {
            const opts = [q.optionA, q.optionB, q.optionC, q.optionD].filter(Boolean);
            inputHtml = `<div class="options-list">` + opts.map((opt, oIdx) =>
                `<button class="option-btn" id="opt-${q.id}-${oIdx}">${escapeHtml(opt)}</button>`
            ).join('') + `</div>`;
        } else {
            const placeholder = q.type === 'PUZZLE'
                ? 'Enter the exact output (e.g., 12, true, Nothing)...'
                : q.type === 'FILL_BLANK'
                    ? 'Fill in the missing Java keyword/method...'
                    : 'Write the Java code statement...';
            inputHtml = `
                <input type="text" id="ans-${q.id}" class="code-input" placeholder="${placeholder}">
                <button class="btn-primary" style="width:auto; padding:9px 20px;" id="sub-${q.id}">
                    Submit Answer
                </button>
            `;
        }

        card.innerHTML = `
            <strong>#${idx + 1}. ${escapeHtml(q.prompt)}</strong>
            ${snippetHtml}
            ${inputHtml}
            <div id="fb-${q.id}" class="feedback hidden"></div>
        `;
        container.appendChild(card);

        if (q.type === 'MCQ') {
            const opts = [q.optionA, q.optionB, q.optionC, q.optionD].filter(Boolean);
            opts.forEach((opt, oIdx) => {
                document.getElementById(`opt-${q.id}-${oIdx}`).onclick = () =>
                    checkAnswer(q.id, opt, q.correctAnswer, q.explanation);
            });
        } else {
            const inputEl = document.getElementById(`ans-${q.id}`);
            const subBtn = document.getElementById(`sub-${q.id}`);
            subBtn.onclick = () => checkAnswer(q.id, inputEl.value, q.correctAnswer, q.explanation);
            inputEl.addEventListener('keypress', (e) => {
                if (e.key === 'Enter') checkAnswer(q.id, inputEl.value, q.correctAnswer, q.explanation);
            });
        }
    });
}

function renderInterviewQuestions(items) {
    const container = document.getElementById('activity-container');
    if (items.length === 0) {
        container.innerHTML = '<p>No interview questions available for this topic yet.</p>';
        return;
    }

    container.innerHTML = '';
    items.forEach((item, idx) => {
        const card = document.createElement('div');
        card.className = 'q-card';
        card.innerHTML = `
            <span class="badge ${item.difficulty}">${item.difficulty}</span>
            <h4 style="margin:10px 0;">Q${idx + 1}: ${escapeHtml(item.question)}</h4>
            <textarea class="code-input" rows="3" placeholder="Write your own explanation here to practice before checking the model answer..."></textarea>
            <button class="btn-outline" onclick="document.getElementById('iq-ans-${item.id}').classList.toggle('hidden')">
                Reveal / Hide Model Answer
            </button>
            <div id="iq-ans-${item.id}" class="interview-answer hidden">
                <strong>Model Answer:</strong>
                <p style="margin:6px 0 10px;">${escapeHtml(item.modelAnswer)}</p>
                <div style="font-size:0.84rem; color:#0f766e;"><strong>Key Interview Points:</strong> ${escapeHtml(item.keyPoints)}</div>
            </div>
        `;
        container.appendChild(card);
    });
}

const solvedSet = new Set();

async function checkAnswer(qId, userVal, correct, explanation) {
    const fb = document.getElementById(`fb-${qId}`);
    fb.classList.remove('hidden', 'correct', 'wrong');

    const cleanUser = (userVal || '').replace(/\s+/g, ' ').trim();
    const cleanCorrect = (correct || '').replace(/\s+/g, ' ').trim();

    if (cleanUser.toLowerCase() === cleanCorrect.toLowerCase()) {
        fb.classList.add('correct');
        const firstTime = !solvedSet.has(qId);
        solvedSet.add(qId);
        fb.innerHTML = `<strong>Correct! ${firstTime ? '(+10 XP)' : ''}</strong><br>${escapeHtml(explanation)}`;
        if (firstTime) await rewardPoints(10);
    } else {
        fb.classList.add('wrong');
        fb.innerHTML = `<strong>Incorrect.</strong> Expected answer: <code>${escapeHtml(correct)}</code><br>${escapeHtml(explanation)}`;
    }
}

async function rewardPoints(pts) {
    if (!currentUser) return;
    const res = await fetch(`/api/auth/add-points/${currentUser.id}`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ points: pts })
    });
    if (res.ok) {
        currentUser = await res.json();
        localStorage.setItem('codequest_user', JSON.stringify(currentUser));
        document.getElementById('user-xp').innerText = `${currentUser.points} XP`;
    }
}

function escapeHtml(str) {
    if (!str) return '';
    return str.replace(/&/g, "&amp;").replace(/</g, "&lt;").replace(/>/g, "&gt;");
}
