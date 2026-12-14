import Button from 'react-bootstrap/Button';
import Container from 'react-bootstrap/Container';
import Nav from 'react-bootstrap/Nav';
import Navbar from 'react-bootstrap/Navbar';
import { NavLink, useNavigate } from 'react-router-dom';
import { logout, useLoggedIn } from '../api/auth.js';

export default function AppNavbar() {
    const loggedIn = useLoggedIn();
    const navigate = useNavigate();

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
                {loggedIn ? (
                    <Button variant="outline-light" size="sm" onClick={handleLogout}>
                        Log out
                    </Button>
                ) : (
                    <Button as={NavLink} to="/login" variant="outline-light" size="sm">
                        Admin login
                    </Button>
                )}
            </Container>
        </Navbar>
    );
}