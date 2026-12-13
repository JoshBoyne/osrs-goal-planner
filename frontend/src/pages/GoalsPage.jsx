import { useEffect, useState } from 'react';
import Alert from 'react-bootstrap/Alert';
import Button from 'react-bootstrap/Button';
import Col from 'react-bootstrap/Col';
import Row from 'react-bootstrap/Row';
import Spinner from 'react-bootstrap/Spinner';
import { Link } from 'react-router-dom';
import ConfirmDeleteModal from '../components/ConfirmDeleteModal.jsx';
import GoalCard from '../components/GoalCard.jsx';
import GoalFilters from '../components/GoalFilters.jsx';
import { deleteGoal, listGoals } from '../api/goalsApi.js';
import { useLoggedIn } from '../api/auth.js';

export default function GoalsPage() {
    const loggedIn = useLoggedIn();
    const [goals, setGoals] = useState([]);
    const [filters, setFilters] = useState({ type: '', completed: '' });
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);
    const [actionError, setActionError] = useState(null);
    const [goalToDelete, setGoalToDelete] = useState(null);
    const [deleting, setDeleting] = useState(false);

    const filtersActive = filters.type !== '' || filters.completed !== '';

    useEffect(() => {
        let ignore = false;
        listGoals(filters)
            .then((data) => {
                if (!ignore) setGoals(data);
            })
            .catch((err) => {
                if (!ignore) setError(err.message);
            })
            .finally(() => {
                if (!ignore) setLoading(false);
            });
        return () => {
            ignore = true;
        };
    }, [filters]);

    function handleFiltersChange(next) {
        setLoading(true);
        setError(null);
        setFilters(next);
    }

    async function confirmDelete() {
        setDeleting(true);
        setActionError(null);
        try {
            await deleteGoal(goalToDelete.id);
            setGoals((previous) => previous.filter((goal) => goal.id !== goalToDelete.id));
        } catch (err) {
            setActionError(err.message);
        } finally {
            setDeleting(false);
            setGoalToDelete(null);
        }
    }

    return (
        <>
            <div className="d-flex justify-content-between align-items-center mb-4">
                <h1 className="h3 mb-0">My goals</h1>
                {loggedIn && <Button as={Link} to="/goals/new">New goal</Button>}
            </div>

            <GoalFilters filters={filters} onChange={handleFiltersChange} />

            {loading && <Spinner animation="border" role="status" aria-label="Loading goals" />}

            {error && <Alert variant="danger">Could not load goals: {error}</Alert>}
            {actionError && <Alert variant="danger">Could not delete the goal: {actionError}</Alert>}

            {!loading && !error && goals.length === 0 && (
                <Alert variant="info">
                    {filtersActive
                        ? 'No goals match these filters.'
                        : loggedIn
                            ? 'No goals yet. Create your first one.'
                            : 'No goals yet.'}
                </Alert>
            )}

            <Row xs={1} md={2} lg={3} className="g-3">
                {goals.map((goal) => (
                    <Col key={goal.id}>
                        <GoalCard goal={goal} onDelete={setGoalToDelete} />
                    </Col>
                ))}
            </Row>
            <ConfirmDeleteModal
                goal={goalToDelete}
                deleting={deleting}
                onConfirm={confirmDelete}
                onCancel={() => setGoalToDelete(null)}
            />
        </>
    );
}