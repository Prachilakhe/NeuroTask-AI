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