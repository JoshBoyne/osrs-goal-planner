import { getProgress } from '../api/goalsApi.js';

const BATCH_SIZE = 5;

/**
 * Fetches the progress for every skill goal - a few at a time so a long list doesn't
 * trip the servers rate limit
 * Returns the successful results by goal id and the first error message if any failed
 */
export async function loadProgress(goals, player) {
    const skillGoals = goals.filter((goal) => goal.type === 'SKILL');
    const byId = {};
    let firstError = null;

    for (let start = 0; start < skillGoals.length; start += BATCH_SIZE) {
        const batch = skillGoals.slice(start, start + BATCH_SIZE);
        const results = await Promise.allSettled(
            batch.map((goal) => getProgress(goal.id, player)),
        );

        results.forEach((result, index) => {
            if (result.status === 'fulfilled') {
                byId[batch[index].id] = result.value;
            } else if (firstError === null) {
                firstError = result.reason.message;
            }
        });

        //everything in the first batch failed (unknown player, hiscores down, rate limited)
        //stops instead of repeating the same failure
        if (Object.keys(byId).length === 0 && firstError !== null) {
            break;
        }
    }

    return { byId, error: firstError };
}