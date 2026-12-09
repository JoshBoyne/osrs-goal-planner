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
    if (!response.ok) {
        throw new Error('Wrong username or password');
    }

    try {
        sessionStorage.setItem(KEY, header);
    } catch {
    }
    notify();
}

export function logout() {
    try {
        sessionStorage.removeItem(KEY);
    } catch {
        //nothing to remove
    }
    notify();
}