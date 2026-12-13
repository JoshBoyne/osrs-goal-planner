import { useSyncExternalStore } from 'react';

const KEY = 'osrsAuth';
const listeners = new Set();

function read() {
    try {
        return sessionStorage.getItem(KEY);
    } catch {
        return null;
    }
}

//saves the head or removes it if given null
//returns false if the browser blocks the storage
function store(header) {
    try {
        if (header === null) {
            sessionStorage.removeItem(KEY);
        } else {
            sessionStorage.setItem(KEY, header);
        }
    } catch {
        return false;
    }
    return true;
}

function notify() {
    listeners.forEach((listener) => listener());
}

export function getAuthHeader() {
    return read();
}

export function isLoggedIn() {
    return read() !== null;
}

function subscribe(listener) {
    listeners.add(listener);
    return () => listeners.delete(listener);
}

export function useLoggedIn() {
    return useSyncExternalStore(subscribe, isLoggedIn);
}

export async function login(username, password) {
    const header = 'Basic ' + btoa(`${username}:${password}`);

    let response;
    try {
        response = await fetch(`${import.meta.env.VITE_API_URL}/api/auth/check`, {
            headers: { Authorization: header },
        });
    } catch {
        throw new Error('Could not reach the server');
    }
    if (response.status === 429) {
        throw new Error('Too many attempts. Try again in a few minutes.');
    }
    if (!response.ok) {
        throw new Error('Wrong username or password');
    }

    store(header);
    notify();
}

export function logout() {
    store(null);
    notify();
}