# app.py
from flask import Flask, request, jsonify, render_template
from models.priority_model import calculate_urgency
from models.productivity_model import calculate_productivity_score

app = Flask(__name__)

@app.route('/prioritize', methods=['POST'])
def prioritize():
    """
    Accepts a JSON payload with task data and returns an urgency score.
    Expected input: { "tasks": [ { "days_remaining": 5, "pending_tasks": 4, "completion_rate": 0.6 }, ... ] }
    """



    data = request.get_json()
    tasks = data.get('tasks', [])
    results = []

    for task in tasks:
        score = calculate_urgency(task)
        results.append({ **task, "urgency_score": score })

    return jsonify({"results": results})

@app.route('/productivity_score', methods=['POST'])
def productivity_score():
    """
    Accepts a JSON payload with task history and returns a productivity score.
    Expected input: { "task_history": [ { "completed_on_time": true, "missed_deadline": false, "completion_date": "2023-06-01" }, ... ] }
    """
    data = request.get_json()
    task_history = data.get('task_history', [])
    score = calculate_productivity_score(task_history)
    return jsonify({"productivity_score": score})

@app.route('/')
def index():
    return render_template('index.html')

if __name__ == '__main__':
    app.run(debug=True, port=5000)