const TOKEN_KEY = 'jwtToken';

function getToken() {
    try {
        return localStorage.getItem(TOKEN_KEY);
    } catch (e) {
        return null;
    }
}

function setToken(token) {
    try {
        localStorage.setItem(TOKEN_KEY, token);
    } catch (e) {
        // ignore
    }
}

function clearToken() {
    try {
        localStorage.removeItem(TOKEN_KEY);
    } catch (e) {
        // ignore
    }
}

function getCurrentUser() {
    const token = getToken();
    if (!token) return null;

    try {
        const payload = token.split('.')[1];
        const json = decodeURIComponent(atob(payload.replace(/-/g, '+').replace(/_/g, '/'))
            .split('')
            .map(c => '%' + ('00' + c.charCodeAt(0).toString(16)).slice(-2))
            .join(''));
        return JSON.parse(json);
    } catch (e) {
        return null;
    }
}

// 동시에 여러 요청이 401을 받아도 reissue는 한 번만 보내도록, 진행 중인 요청을 공유하는 변수
// (Rotation으로 기존 refresh가 삭제되므로, 두 번째 reissue는 반드시 실패함)
let reissuePromise = null;

// refresh 쿠키(브라우저가 자동 전송)로 새 Access 토큰을 받아 localStorage에 저장하고, 성공 여부를 반환
function reissueToken() {
    if (!reissuePromise) {
        reissuePromise = fetch('/api/auth/reissue', {method: 'POST'})
            .then(res => {
                if (!res.ok) return false;
                const header = res.headers.get('Authorization'); // "Bearer xxx"
                if (!header) return false;
                setToken(header.replace('Bearer ', ''));
                return true;
            })
            .catch(() => false)
            .finally(() => {
                reissuePromise = null;
            });
    }
    return reissuePromise;
}

async function authFetch(url, options = {}) {
    const send = () => {
        const token = getToken();
        const headers = Object.assign({}, options.headers);

        if (token) {
            headers['Authorization'] = 'Bearer ' + token;
        }

        return fetch(url, Object.assign({}, options, {headers}));
    };

    let res = await send();

    // 401: Access 토큰 만료 → reissue 성공 시 원래 요청을 한 번만 재시도
    if (res.status === 401 && await reissueToken()) {
        res = await send();
    }

    // 401: 토큰이 없거나 유효하지 않은 "인증 필요" 상태. 재발급 실패 또는 재시도 후에도 401이면 로그인 페이지로 이동한다.
    // 403: 로그인은 했지만 권한이 없는 상태이므로, 토큰을 유지하고 호출한 화면에서 처리한다.
    if (res.status === 401) {
        clearToken();
        window.location.href = '/login';
    }

    return res;
}

async function logout() {
    try {
        const res = await fetch('/api/auth/logout', {method: 'POST'});
        if (!res.ok) {
            throw new Error(`로그아웃 실패: ${res.status}`);
        }
    } catch (e) {
        console.error(e);
        alert('로그아웃에 실패했습니다. 다시 시도해 주세요.');
        return;
    }

    clearToken();
    window.location.href = '/login';
}

// "2027-01-01T12:00:00.123456" 형식을 "2027-01-01 12:00"으로 변환
function formatDateTime(value) {
    return value ? value.slice(0, 16).replace('T', ' ') : '';
}

async function readMessage(res) {
    const text = await res.text();
    try {
        return JSON.parse(text).message;
    } catch (e) {
        return text;
    }

}


