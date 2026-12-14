import Button from 'react-bootstrap/Button';
import Container from 'react-bootstrap/Container';
import Nav from 'react-bootstrap/Nav';
import Navbar from 'react-bootstrap/Navbar';
import { NavLink, useNavigate } from 'react-router-dom';
import { logout, useLoggedIn } from '../api/auth.js';
import { useTheme } from '../utils/theme.js';

export default function AppNavbar() {
    const loggedIn = useLoggedIn();
    const navigate = useNavigate();
    const { theme, toggleTheme } = useTheme();
    const dark = theme === 'dark';

    function handleLogout() {
        logout();
        navigate('/');
    }

    return (
        <Navbar data-bs-theme="dark" expand="sm" className="app-navbar mb-4">
            <Container>
                <Navbar.Brand as={NavLink} to="/">
                    <span aria-hidden="true">&#9876; </span>OSRS Goal Planner
                </Navbar.Brand>
                <Nav className="me-auto">
                    <Nav.Link as={NavLink} to="/" end>Goals</Nav.Link>
                    {loggedIn && <Nav.Link as={NavLink} to="/goals/new">New goal</Nav.Link>}
                </Nav>
                <div className="d-flex gap-2">
                    <Button
                        variant="outline-light"
                        size="sm"
                        onClick={toggleTheme}
                        aria-label={dark ? 'Switch to light mode' : 'Switch to dark mode'}
                    >
                        {dark ? 'Light' : 'Dark'}
                    </Button>
                    {loggedIn ? (
                        <Button variant="outline-light" size="sm" onClick={handleLogout}>
                            Log out
                        </Button>
                    ) : (
                        <Button as={NavLink} to="/login" variant="outline-light" size="sm">
                            Admin login
                        </Button>
                    )}
                </div>
            </Container>
        </Navbar>
    );
}