import { useEffect, useState } from 'react';
import Alert from 'react-bootstrap/Alert';
import Spinner from 'react-bootstrap/Spinner';
import { useNavigate, useParams } from 'react-router-dom';
import GoalForm from '../components/GoalForm.jsx';
import { getGoal, updateGoal } from '../api/goalsApi.js';

export default function EditGoalPage() {
    const { id } = useParams();
    const navigate = useNavigate();
    const [goal, setGoal] = useState(null);
    const [error, setError] = useState(null);

    useEffect(() => {
        getGoal(id)
            .then((loaded) =>
                setGoal({
                    ...loaded,
                    xpPerHour: loaded.xpPerHour ?? '',
                    notes: loaded.notes ?? '',
                })
            )
            .catch((err) => setError(err.message));
    }, [id]);

    async function handleSubmit(updated) {
        await updateGoal(id, updated);
        navigate('/');
    }

    if (error) {
        return <Alert variant="danger">Could not load the goal: {error}</Alert>;
    }
    if (!goal) {
        return <Spinner animation="border" role="status" aria-label="Loading goal" />;
    }

    return (
        <>
            <h1 className="h3 mb-4">Edit goal</h1>
            <GoalForm initialGoal={goal} submitLabel="Save changes" onSubmit={handleSubmit} />
        </>
    );
}