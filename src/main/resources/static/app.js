const state = { videos: [], category: 'All', query: '', user: null, authMode: 'register' };
const fallbackImages = [
  'https://images.unsplash.com/photo-1499750310107-5fef28a66643?auto=format&fit=crop&w=900&q=80',
  'https://images.unsplash.com/photo-1516321318423-f06f85e504b3?auto=format&fit=crop&w=900&q=80',
  'https://images.unsplash.com/photo-1531482615713-2afd69097998?auto=format&fit=crop&w=900&q=80'
];
const $ = (selector) => document.querySelector(selector);

function openModal(id) { $('#' + id).classList.add('open'); }
function closeModal(id) { $('#' + id).classList.remove('open'); }
function toast(message) { const el = $('#toast'); el.textContent = message; el.classList.add('show'); setTimeout(() => el.classList.remove('show'), 3000); }
function setMessage(id, message, good = false) { const el = $('#' + id); el.textContent = message; el.style.color = good ? '#71893d' : ''; }

async function request(url, options = {}) {
  const response = await fetch(url, { credentials: 'same-origin', ...options });
  if (!response.ok) throw new Error(await response.text() || `Request failed (${response.status})`);
  const type = response.headers.get('content-type') || '';
  return type.includes('json') ? response.json() : response.text();
}

function renderVideos() {
  const grid = $('#videoGrid');
  const query = state.query.toLowerCase();
  const videos = state.videos.filter(video => {
    const categoryMatch = state.category === 'All' || video.category === state.category;
    const queryMatch = !query || [video.title, video.description, video.author, video.category].join(' ').toLowerCase().includes(query);
    return categoryMatch && queryMatch;
  });
  $('#feedTitle').textContent = state.query ? `Results for “${state.query}”` : state.category === 'All' ? 'For you' : state.category;
  if (!videos.length) {
    grid.innerHTML = `<div class="empty-state"><h3>${state.videos.length ? 'Nothing here yet.' : 'The feed is waiting for you.'}</h3><p>${state.videos.length ? 'Try another category or search.' : 'Be the first person to publish something worth watching.'}</p><button class="primary-button" onclick="openModal('uploadModal')">Upload a video <span>→</span></button></div>`;
    return;
  }
  grid.innerHTML = videos.map((video, index) => {
    const image = video.thumbnailUrl || fallbackImages[index % fallbackImages.length];
    const playable = video.storedFileName || video.url;
    return `<article class="video-card" data-id="${video.id}" tabindex="0"><div class="thumbnail">${video.thumbnailUrl ? `<img src="${escapeHtml(image)}" alt="">` : `<img src="${image}" alt="">`}<span class="duration">WATCH</span></div><div class="video-info"><span class="channel-dot">${escapeHtml((video.author || 'C')[0].toUpperCase())}</span><div class="video-copy"><h3>${escapeHtml(video.title)}</h3><p>${escapeHtml(video.author || 'Vyzora creator')}</p><small>${escapeHtml(video.category || 'Video')} · ${relativeDate(video.createdAt)}</small></div></div></article>`;
  }).join('');
  grid.querySelectorAll('.video-card').forEach(card => card.addEventListener('click', () => openVideo(card.dataset.id)));
}

async function loadVideos() {
  try { state.videos = await request('/api/videos'); renderVideos(); }
  catch (error) { $('#videoGrid').innerHTML = `<div class="empty-state"><h3>We lost the signal.</h3><p>Could not connect to the local video feed.</p><button class="primary-button" onclick="loadVideos()">Try again <span>↻</span></button></div>`; }
}

function openVideo(id) {
  const video = state.videos.find(item => String(item.id) === String(id));
  if (!video) return;
  const stream = video.storedFileName ? `/api/videos/${video.id}/stream` : video.url;
  const backdrop = document.createElement('div');
  backdrop.className = 'modal-backdrop open';
  backdrop.innerHTML = `<div class="modal" style="max-width:850px;padding:18px"><button class="modal-close">×</button><video controls autoplay style="width:100%;max-height:65vh;background:#101412;border-radius:6px" src="${escapeHtml(stream)}"></video><div style="padding:12px 4px 0"><p class="eyebrow" style="margin:0 0 8px">${escapeHtml(video.category || 'VIDEO')}</p><h2 style="font-size:26px">${escapeHtml(video.title)}</h2><p style="color:var(--muted);font-size:13px">${escapeHtml(video.description || '')}</p></div></div>`;
  document.body.appendChild(backdrop);
  backdrop.querySelector('.modal-close').addEventListener('click', () => backdrop.remove());
  backdrop.addEventListener('click', event => { if (event.target === backdrop) backdrop.remove(); });
}

async function handleAuth(event) {
  event.preventDefault(); const form = event.target; const data = new URLSearchParams(new FormData(form));
  setMessage('authMessage', 'Working...');
  try {
    if (state.authMode === 'register') await request('/api/auth/register', { method: 'POST', headers: { 'Content-Type': 'application/x-www-form-urlencoded' }, body: data });
    await request('/login', { method: 'POST', headers: { 'Content-Type': 'application/x-www-form-urlencoded' }, body: data });
    state.user = data.get('username'); updateUser(); closeModal('authModal'); toast(`Welcome, ${state.user}.`);
  } catch (error) { setMessage('authMessage', state.authMode === 'register' ? 'That username may already be taken.' : 'Could not sign you in. Check your details.'); }
}

async function handleUpload(event) {
  event.preventDefault(); if (!state.user) { closeModal('uploadModal'); openModal('authModal'); return; }
  const form = event.target; const data = new FormData(form); setMessage('uploadMessage', 'Uploading...');
  try { await request('/api/videos/upload', { method: 'POST', body: data }); closeModal('uploadModal'); form.reset(); setMessage('uploadMessage', ''); await loadVideos(); toast('Your video is live.'); }
  catch (error) { setMessage('uploadMessage', 'Upload failed. Make sure you have created a channel first.'); }
}

async function handleChannel(event) {
  event.preventDefault(); if (!state.user) { closeModal('channelModal'); openModal('authModal'); return; }
  const data = new URLSearchParams(new FormData(event.target)); data.set('ownerUsername', state.user); setMessage('channelMessage', 'Creating...');
  try { await request('/api/channels', { method: 'POST', body: data, headers: { 'Content-Type': 'application/x-www-form-urlencoded' } }); closeModal('channelModal'); event.target.reset(); toast('Your channel is ready.'); }
  catch (error) { setMessage('channelMessage', 'Could not create channel. You may already have one.'); }
}

function updateUser() { const name = state.user || 'Guest mode'; $('#topName').textContent = state.user ? state.user : 'Sign in'; $('#sidebarName').textContent = name; $('#sidebarStatus').textContent = state.user ? 'Creator account' : 'Sign in to upload'; $('#topAvatar').textContent = name[0].toUpperCase(); $('#sidebarAvatar').textContent = name[0].toUpperCase(); $('#signOut').hidden = !state.user; }
function relativeDate(date) { if (!date) return 'just now'; const days = Math.max(0, Math.floor((Date.now() - new Date(date)) / 86400000)); return days < 1 ? 'today' : `${days}d ago`; }
function escapeHtml(value = '') { return String(value).replace(/[&<>'"]/g, character => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', "'": '&#39;', '"': '&quot;' }[character])); }

$('#searchForm').addEventListener('submit', event => { event.preventDefault(); state.query = $('#searchInput').value.trim(); renderVideos(); });
$('#searchInput').addEventListener('input', event => { state.query = event.target.value.trim(); renderVideos(); });
$('#uploadForm').addEventListener('submit', handleUpload); $('#channelForm').addEventListener('submit', handleChannel); $('#authForm').addEventListener('submit', handleAuth);
$('#openAuth').addEventListener('click', () => openModal('authModal')); $('#openUpload').addEventListener('click', () => state.user ? openModal('uploadModal') : openModal('authModal')); $('#openChannel').addEventListener('click', () => state.user ? openModal('channelModal') : openModal('authModal'));
$('#heroExplore').addEventListener('click', () => $('#feedSection').scrollIntoView({ behavior: 'smooth' })); $('#menuButton').addEventListener('click', () => $('#sidebar').classList.toggle('open'));
$('#signOut').addEventListener('click', async () => { await request('/logout', { method: 'POST' }).catch(() => {}); state.user = null; updateUser(); toast('Signed out.'); });
$('#switchAuth').addEventListener('click', event => { event.preventDefault(); state.authMode = state.authMode === 'register' ? 'login' : 'register'; $('#authTitle').textContent = state.authMode === 'register' ? 'Join the flow' : 'Welcome back'; $('#authSubmit').innerHTML = state.authMode === 'register' ? 'Create account <span>→</span>' : 'Sign in <span>→</span>'; $('#switchAuth').textContent = state.authMode === 'register' ? 'Already have an account? Sign in' : 'Need an account? Create one'; setMessage('authMessage', ''); });
document.querySelectorAll('[data-close]').forEach(button => button.addEventListener('click', () => closeModal(button.dataset.close)));
document.querySelectorAll('.filter-button').forEach(button => button.addEventListener('click', () => { document.querySelectorAll('.filter-button').forEach(item => item.classList.remove('active')); button.classList.add('active'); state.category = button.dataset.category; renderVideos(); }));
$('#themeButton').addEventListener('click', () => document.body.classList.toggle('dark'));
window.addEventListener('keydown', event => { if (event.key === '/' && document.activeElement.tagName !== 'INPUT') { event.preventDefault(); $('#searchInput').focus(); } if (event.key === 'Escape') document.querySelectorAll('.modal-backdrop.open').forEach(modal => modal.classList.remove('open')); });
updateUser(); loadVideos();
