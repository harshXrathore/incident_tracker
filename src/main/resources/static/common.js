const $ = id => document.getElementById(id);
const token = () => decodeURIComponent(document.cookie.match(/XSRF-TOKEN=([^;]+)/)?.[1] ?? '');

async function api(path, method = 'GET', body) {
  const res = await fetch('/api' + path, {
    method, headers: { 'Content-Type': 'application/json', 'X-XSRF-TOKEN': token() },
    body: body && JSON.stringify(body)
  });
  if (res.redirected) { location.href = '/login.html'; throw new Error('Session expired'); }
  const text = await res.text();
  const data = text ? JSON.parse(text) : null;
  if (!res.ok) { alert(data?.detail ?? `Request failed (${res.status})`); throw new Error(path); }
  return data;
}

// Builds rows with textContent, so stored text is never run as HTML
function rows(tbody, data, cells) {
  $(tbody).replaceChildren(...data.map(item => {
    const tr = document.createElement('tr');
    cells(item).forEach(v => tr.insertCell().append(v ?? ''));
    return tr;
  }));
}

const logout = $('logout');
if (logout) logout.onclick = async () => {
  await fetch('/logout', { method: 'POST', headers: { 'X-XSRF-TOKEN': token() } });
  location.href = '/login.html';
};
