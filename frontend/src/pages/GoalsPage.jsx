import { useEffect, useState } from 'react';
import Alert from 'react-bootstrap/Alert';
import Col from 'react-bootstrap/Col';
import Row from 'react-bootstrap/Row';
import Spinner from 'react-bootstrap/Spinner';
import GoalCard from '../components/GoalCard.jsx';
import { listGoals } from '../api/goalsApi.js';

export default function GoalsPage() {
    const [goals, setGoals] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);

    useEffect(() => {
        listGoals()
            .then(setGoals)
            .catch((err) => setError(err.message))
            .finally(() => setLoading(false));
    }, []);

    return (
        <>
            <h1 className="h3 mb-4">My goals</h1>

            {loading && <Spinner animation="border" role="status" aria-label="Loading goals" />}

            {error && <Alert variant="danger">Could not load goals: {error}</Alert>}

            {!loading && !error && goals.length === 0 && (
                <Alert variant="info">No goals yet.</Alert>
            )}

            <Row xs={1} md={2} lg={3} className="g-3">
                {goals.map((goal) => (
                    <Col key={goal.id}>
                        <GoalCard goal={goal} />
                    </Col>
                ))}
            </Row>
        </>
    );
}