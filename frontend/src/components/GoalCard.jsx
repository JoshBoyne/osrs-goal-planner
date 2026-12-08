import Badge from 'react-bootstrap/Badge';
import Card from 'react-bootstrap/Card';

export default function GoalCard({ goal }) {
    const target =
        goal.type === 'SKILL'
            ? `${goal.target} level ${goal.targetValue}`
            : `${goal.target} x${goal.targetValue}`;

    return (
        <Card className="h-100 shadow-sm">
            <Card.Body>
                <div className="d-flex justify-content-between align-items-start mb-2">
                    <Badge bg={goal.type === 'SKILL' ? 'primary' : 'warning'} text={goal.type === 'SKILL' ? undefined : 'dark'}>
                        {goal.type}
                    </Badge>
                    {goal.completed && <Badge bg="success">Completed</Badge>}
                </div>
                <Card.Title>{target}</Card.Title>
                {goal.xpPerHour && (
                    <Card.Subtitle className="text-muted mb-2">
                        {goal.xpPerHour.toLocaleString()} XP per hour
                    </Card.Subtitle>
                )}
                {goal.notes && <Card.Text>{goal.notes}</Card.Text>}
            </Card.Body>
        </Card>
    );
}