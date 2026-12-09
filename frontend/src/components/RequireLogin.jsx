import { Navigate } from 'react-router-dom';
import { useLoggedIn } from '../api/auth.js';

export default function RequireLogin({ children }) {
    const loggedIn = useLoggedIn();
    return loggedIn ? children : <Navigate to="/login" replace />;
}