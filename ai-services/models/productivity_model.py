def calculate_urgency(task_data):
    """
    Calculate the urgency score based on:
    - days_remaining: Number of days until the task is due.
    - pending_tasks: Number of pending tasks.
    - completion_rate: Historical completion rate (between 0 and 1).
    """
    days_remaining = task_data.get('days_remaining', 10)
    pending_tasks = task_data.get('pending_tasks', 0)
    completion_rate = task_data.get('completion_rate', 0.5)

    # Convert days_remaining into a due score (the sooner the due date, the higher the score)
    due_score = max(0, 10 - days_remaining)
    # Assume each 2 pending tasks contribute 1 point (capped at 10)
    workload_score = min(10, pending_tasks / 2)
    # Scale the completion rate to a score from 0 to 10
    completion_score = completion_rate * 10

    # Weigh the contributions (tweak these weights according to your needs)
    score = (0.5 * due_score) + (0.3 * workload_score) + (0.2 * completion_score)
    return round(score, 2)

def calculate_productivity_score(task_history):
    """
    Calculate a productivity score based on user's task completion history.

    task_history: list of dicts with keys:
      - 'completed_on_time': bool
      - 'missed_deadline': bool
      - 'completion_date': date or None

    Scoring logic:
    - Start with base score 100
    - Deduct points for missed deadlines
    - Add points for tasks completed on time
    - Weight recent tasks more heavily (optional)

    Returns a float score between 0 and 100.
    """
    total_tasks = len(task_history)
    if total_tasks == 0:
        return 0.0

    score = 100.0
    missed_deadline_penalty = 5
    on_time_bonus = 3

    for task in task_history:
        if task.get('missed_deadline', False):
            score -= missed_deadline_penalty
        elif task.get('completed_on_time', False):
            score += on_time_bonus

    # Clamp score between 0 and 100
    score = max(0, min(100, score))
    return round(score, 2)
