export function describeGoal(goal) {
    return goal.type === 'SKILL'
        ? `${goal.target} level ${goal.targetValue}`
        : `${goal.target} x${goal.targetValue}`;
}