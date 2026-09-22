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

async function authFetch(url, options = {}) {
    const token = getToken();
    const headers = Object.assign({}, options.headers);

    if (token) {
        headers['Authorization'] = 'Bearer ' + token;
    }

    const res = await fetch(url, Object.assign({}, options, { headers }));

    // JWTFilter는 Authorization 헤더가 아예 없으면 그냥 통과시키고,
    // 이후 인가 단계에서 403으로 막힘. 헤더는 있지만 유효하지 않은 토큰일 때만 401을 명시적으로 반환.
    // 두 경우 모두 "인증 필요" 상태이므로 동일하게 처리한다.
    if (res.status === 401 || res.status === 403) {
        clearToken();
        window.location.href = '/login';
    }

    return res;
}

function logout() {
    clearToken();
    window.location.href = '/login';
}
