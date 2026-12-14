const KEY = 'osrsPlayer';

export function getSavedPlayer() {
    try {
        return localStorage.getItem(KEY) ?? '';
    } catch {
        return '';
    }
}

export function savePlayer(name) {
    try {
        localStorage.setItem(KEY, name);
    } catch {
        return false;
    }
    return true;
}