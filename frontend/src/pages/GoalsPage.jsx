import { useEffect, useState } from 'react';
import Alert from 'react-bootstrap/Alert';
import Button from 'react-bootstrap/Button';
import Col from 'react-bootstrap/Col';
import Form from 'react-bootstrap/Form';
import InputGroup from 'react-bootstrap/InputGroup';
import Row from 'react-bootstrap/Row';
import Spinner from 'react-bootstrap/Spinner';
import { Link } from 'react-router-dom';
import ConfirmDeleteModal from '../components/ConfirmDeleteModal.jsx';
import GoalCard from '../components/GoalCard.jsx';
import GoalFilters from '../components/GoalFilters.jsx';
import { deleteGoal, listGoals } from '../api/goalsApi.js';
import { useLoggedIn } from '../api/auth.js';
import { loadProgress } from '../utils/loadProgress.js';
import { getSavedPlayer, savePlayer } from '../utils/playerStorage.js';

export default function GoalsPage() {
    const loggedIn = useLoggedIn();
    const [goals, setGoals] = useState([]);
    const [filters, setFilters] = useState({ type: '', completed: '' });
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);
    const [actionError, setActionError] = useState(null);
    const [goalToDelete, setGoalToDelete] = useState(null);
    const [deleting, setDeleting] = useState(false);

    const [player, setPlayer] = useState(getSavedPlayer);
    const [progressById, setProgressById] = useState({});
    const [progressLoading, setProgressLoading] = useState(false);
    const [progressError, setProgressError] = useState(null);

    const filtersActive = filters.type !== '' || filters.completed !== '';
    const hasSkillGoals = goals.some((goal) => goal.type === 'SKILL');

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

    async function showProgress(event) {
        event.preventDefault();
        const name = player.trim();
        if (!name) {
            setProgressError('Enter your OSRS username');
            return;
        }
        if (!hasSkillGoals) {
            setProgressError('There are no skill goals to check progress for.');
            return;
        }

        setProgressLoading(true);
        setProgressError(null);
        const result = await loadProgress(goals, name);
        const found = Object.keys(result.byId).length > 0;

        setProgressById(result.byId);
        setProgressError(found ? null : result.error);
        if (found) {
            savePlayer(name);
        }
        setProgressLoading(false);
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

            <Form onSubmit={showProgress} className="mb-3">
                <Form.Label htmlFor="player" visuallyHidden>Your OSRS username</Form.Label>
                <InputGroup style={{ maxWidth: 480 }}>
                    <Form.Control
                        id="player"
                        value={player}
                        onChange={(e) => setPlayer(e.target.value)}
                        placeholder="Your OSRS username, e.g. Zezima"
                    />
                    <Button type="submit" disabled={progressLoading || goals.length === 0}>
                        {progressLoading ? 'Checking...' : 'Show my progress'}
                    </Button>
                </InputGroup>
            </Form>
            {progressError && <Alert variant="warning">{progressError}</Alert>}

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
                        <GoalCard
                            goal={goal}
                            onDelete={setGoalToDelete}
                            progress={progressById[goal.id]}
                        />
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