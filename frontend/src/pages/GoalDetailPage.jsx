import { useEffect, useState } from 'react';
import Alert from 'react-bootstrap/Alert';
import Button from 'react-bootstrap/Button';
import Card from 'react-bootstrap/Card';
import Form from 'react-bootstrap/Form';
import InputGroup from 'react-bootstrap/InputGroup';
import Spinner from 'react-bootstrap/Spinner';
import { Link, useParams } from 'react-router-dom';
import ProgressDisplay from '../components/ProgressDisplay.jsx';
import { getGoal, getProgress } from '../api/goalsApi.js';
import { describeGoal } from '../utils/describeGoal.js';

function savedPlayer() {
    try {
        return localStorage.getItem('osrsPlayer') ?? '';
    } catch {
        return '';
    }
}

export default function GoalDetailPage() {
    const { id } = useParams();
    const [goal, setGoal] = useState(null);
    const [error, setError] = useState(null);

    const [player, setPlayer] = useState(savedPlayer);
    const [progress, setProgress] = useState(null);
    const [checking, setChecking] = useState(false);
    const [progressError, setProgressError] = useState(null);

    useEffect(() => {
        getGoal(id)
            .then(setGoal)
            .catch((err) => setError(err.message));
    }, [id]);

    async function checkProgress(event) {
        event.preventDefault();
        if (!player.trim()) {
            setProgressError('Enter your OSRS username');
            return;
        }

        setChecking(true);
        setProgressError(null);
        setProgress(null);
        try {
            setProgress(await getProgress(id, player.trim()));
            try {
                localStorage.setItem('osrsPlayer', player.trim());
            } catch {
                //storage unavailable - username wont be remembered
            }
        } catch (err) {
            setProgressError(err.message);
        } finally {
            setChecking(false);
        }
    }

    if (error) {
        return <Alert variant="danger">Could not load the goal: {error}</Alert>;
    }
    if (!goal) {
        return <Spinner animation="border" role="status" aria-label="Loading goal" />;
    }

    return (
        <>
            <Link to="/" className="d-inline-block mb-3">&larr; Back to goals</Link>

            <Card style={{ maxWidth: 640 }}>
                <Card.Body>
                    <Card.Title as="h1" className="h4">{describeGoal(goal)}</Card.Title>
                    {goal.notes && <Card.Text className="text-muted">{goal.notes}</Card.Text>}

                    {goal.type !== 'SKILL' ? (
                        <Alert variant="info" className="mb-0">
                            Progress tracking is available for skill goals.
                        </Alert>
                    ) : (
                        <>
                            <Form onSubmit={checkProgress} className="mb-4">
                                <Form.Label htmlFor="player">Your OSRS username</Form.Label>
                                <InputGroup>
                                    <Form.Control
                                        id="player"
                                        value={player}
                                        onChange={(e) => setPlayer(e.target.value)}
                                        placeholder="e.g. Zezima"
                                    />
                                    <Button type="submit" disabled={checking}>
                                        {checking ? 'Checking...' : 'Check progress'}
                                    </Button>
                                </InputGroup>
                            </Form>

                            {checking && <Spinner animation="border" role="status" aria-label="Checking progress" />}
                            {progressError && <Alert variant="danger">{progressError}</Alert>}
                            {progress && <ProgressDisplay progress={progress} />}
                        </>
                    )}
                </Card.Body>
            </Card>
        </>
    );
}