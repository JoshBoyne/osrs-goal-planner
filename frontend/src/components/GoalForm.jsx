import { useState } from 'react';
import Alert from 'react-bootstrap/Alert';
import Button from 'react-bootstrap/Button';
import Form from 'react-bootstrap/Form';
import { Link } from 'react-router-dom';
import { SKILLS } from '../constants/skills.js';
import { validateGoal } from '../utils/validateGoal.js';

const EMPTY_GOAL = {
    type: 'SKILL',
    target: SKILLS[0],
    targetValue: '',
    xpPerHour: '',
    notes: '',
    completed: false,
};

export default function GoalForm({ initialGoal, submitLabel, onSubmit }) {
    const [goal, setGoal] = useState(initialGoal ?? EMPTY_GOAL);
    const [errors, setErrors] = useState({});
    const [submitError, setSubmitError] = useState(null);
    const [saving, setSaving] = useState(false);

    const isSkill = goal.type === 'SKILL';

    function change(field, value) {
        setGoal((previous) => ({ ...previous, [field]: value }));
    }

    function changeType(type) {
        setGoal((previous) => ({
            ...previous,
            type,
            target: type === 'SKILL' ? SKILLS[0] : '',
        }));
    }

    async function handleSubmit(event) {
        event.preventDefault();

        const found = validateGoal(goal);
        setErrors(found);
        if (Object.keys(found).length > 0) {
            return;
        }

        setSaving(true);
        setSubmitError(null);
        try {
            await onSubmit({
                type: goal.type,
                target: goal.target.trim(),
                targetValue: Number(goal.targetValue),
                xpPerHour: isSkill && goal.xpPerHour !== '' ? Number(goal.xpPerHour) : null,
                notes: goal.notes.trim() || null,
                completed: goal.completed,
            });
        } catch (err) {
            setSubmitError(err.message);
            setSaving(false);
        }
    }

    return (
        <Form onSubmit={handleSubmit} noValidate style={{ maxWidth: 560 }}>
            {submitError && <Alert variant="danger">Could not save the goal: {submitError}</Alert>}

            <Form.Group className="mb-3" controlId="goal-type">
                <Form.Label>Goal type</Form.Label>
                <Form.Select value={goal.type} onChange={(e) => changeType(e.target.value)}>
                    <option value="SKILL">Skill level</option>
                    <option value="ITEM">Item</option>
                </Form.Select>
            </Form.Group>

            <Form.Group className="mb-3" controlId="goal-target">
                <Form.Label>{isSkill ? 'Skill' : 'Item name'}</Form.Label>
                {isSkill ? (
                    <Form.Select
                        value={goal.target}
                        onChange={(e) => change('target', e.target.value)}
                        isInvalid={!!errors.target}
                    >
                        {SKILLS.map((skill) => (
                            <option key={skill} value={skill}>{skill}</option>
                        ))}
                    </Form.Select>
                ) : (
                    <Form.Control
                        type="text"
                        value={goal.target}
                        onChange={(e) => change('target', e.target.value)}
                        isInvalid={!!errors.target}
                        placeholder="e.g. Abyssal whip"
                    />
                )}
                <Form.Control.Feedback type="invalid">{errors.target}</Form.Control.Feedback>
            </Form.Group>

            <Form.Group className="mb-3" controlId="goal-value">
                <Form.Label>{isSkill ? 'Target level (1 to 99)' : 'Quantity'}</Form.Label>
                <Form.Control
                    type="number"
                    min="1"
                    max={isSkill ? 99 : undefined}
                    value={goal.targetValue}
                    onChange={(e) => change('targetValue', e.target.value)}
                    isInvalid={!!errors.targetValue}
                />
                <Form.Control.Feedback type="invalid">{errors.targetValue}</Form.Control.Feedback>
            </Form.Group>

            {isSkill && (
                <Form.Group className="mb-3" controlId="goal-rate">
                    <Form.Label>XP per hour (optional)</Form.Label>
                    <Form.Control
                        type="number"
                        min="1"
                        value={goal.xpPerHour}
                        onChange={(e) => change('xpPerHour', e.target.value)}
                        isInvalid={!!errors.xpPerHour}
                        placeholder="Used to estimate hours remaining"
                    />
                    <Form.Control.Feedback type="invalid">{errors.xpPerHour}</Form.Control.Feedback>
                </Form.Group>
            )}

            <Form.Group className="mb-3" controlId="goal-notes">
                <Form.Label>Notes (optional)</Form.Label>
                <Form.Control
                    as="textarea"
                    rows={3}
                    value={goal.notes}
                    onChange={(e) => change('notes', e.target.value)}
                    isInvalid={!!errors.notes}
                />
                <Form.Control.Feedback type="invalid">{errors.notes}</Form.Control.Feedback>
            </Form.Group>

            <Form.Group className="mb-4" controlId="goal-completed">
                <Form.Check
                    type="checkbox"
                    label="Completed"
                    checked={goal.completed}
                    onChange={(e) => change('completed', e.target.checked)}
                />
            </Form.Group>

            <Button type="submit" disabled={saving}>
                {saving ? 'Saving...' : submitLabel}
            </Button>{' '}
            <Button as={Link} to="/" variant="outline-secondary">Cancel</Button>
        </Form>
    );
}