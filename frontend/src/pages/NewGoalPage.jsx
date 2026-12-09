import { useNavigate } from 'react-router-dom';
import GoalForm from '../components/GoalForm.jsx';
import { createGoal } from '../api/goalsApi.js';

export default function NewGoalPage() {
    const navigate = useNavigate();

    async function handleSubmit(goal) {
        await createGoal(goal);
        navigate('/');
    }

    return (
        <>
            <h1 className="h3 mb-4">New goal</h1>
            <GoalForm submitLabel="Create goal" onSubmit={handleSubmit} />
        </>
    );
}