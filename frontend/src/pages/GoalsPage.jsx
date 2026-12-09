import { useEffect, useState } from 'react';
import Alert from 'react-bootstrap/Alert';
import Button from 'react-bootstrap/Button';
import Col from 'react-bootstrap/Col';
import Row from 'react-bootstrap/Row';
import Spinner from 'react-bootstrap/Spinner';
import { Link } from 'react-router-dom';
import ConfirmDeleteModal from '../components/ConfirmDeleteModal.jsx';
import GoalCard from '../components/GoalCard.jsx';
import { deleteGoal, listGoals } from '../api/goalsApi.js';

export default function GoalsPage() {
    const [goals, setGoals] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);
    const [actionError, setActionError] = useState(null);
    const [goalToDelete, setGoalToDelete] = useState(null);
    const [deleting, setDeleting] = useState(false);

    useEffect(() => {
        listGoals()
            .then(setGoals)
            .catch((err) => setError(err.message))
            .finally(() => setLoading(false));
    }, []);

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
                <Button as={Link} to="/goals/new">New goal</Button>
            </div>

            {loading && <Spinner animation="border" role="status" aria-label="Loading goals" />}

            {error && <Alert variant="danger">Could not load goals: {error}</Alert>}
            {actionError && <Alert variant="danger">Could not delete the goal: {actionError}</Alert>}

            {!loading && !error && goals.length === 0 && (
                <Alert variant="info">No goals yet. Create your first one.</Alert>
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