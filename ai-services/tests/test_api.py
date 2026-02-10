import unittest
from models.priority_model import calculate_urgency

class TestPriorityModel(unittest.TestCase):
    def test_calculate_urgency(self):
        task_data = {"days_remaining": 2, "pending_tasks": 4, "completion_rate": 0.8}
        score = calculate_urgency(task_data)
        # For now, just ensuring the score is within the expected range
        self.assertTrue(0 <= score <= 10)

if __name__ == '__main__':
    unittest.main()