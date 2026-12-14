import ProgressBar from 'react-bootstrap/ProgressBar';

export default function GoalProgressMini({ progress }) {
    const percent = Math.min(100, progress.percentComplete);

    return (
        <div className="mt-3">
            <ProgressBar
                now={percent}
                variant={progress.achieved ? 'success' : undefined}
                className="progress-xp mb-1"
                style={{ height: '0.6rem' }}
                aria-label="Progress towards goal"
            />
            <small className="text-muted">
                {progress.achieved
                    ? 'Goal reached'
                    : `${percent.toFixed(1)}% · Level ${progress.currentLevel} of ${progress.targetLevel}`}
                {!progress.achieved &&
                    progress.hoursRemaining != null &&
                    ` · ${progress.hoursRemaining.toLocaleString()} h left`}
            </small>
        </div>
    );
}