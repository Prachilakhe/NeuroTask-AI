# AI Services Overview

## Project Structure and Key Files

- `ai-services/`
  - `app.py`: Flask application providing AI-powered task prioritization API.
  - `config.py`: Configuration settings for the AI service.
  - `models/`: Contains AI models and logic.
    - `priority_model.py`: Implements urgency score calculation based on task features.
    - `storage.py`: Data storage or caching utilities.
  - `tests/`: Unit tests for AI models and API.
    - `test_api.py`: Tests for API endpoints.
    - `test_model.py`: Tests for model logic.
  - `README.md`: Documentation (currently empty or minimal).
  - `requirements.txt`: Python dependencies.

## Functionality

- Provides `/prioritize` POST endpoint accepting task data JSON and returning urgency scores.
- Uses AI/ML models to calculate task urgency based on features like days remaining, pending tasks, and completion rate.
- Runs independently on port 5000.
- Can be integrated with backend or frontend to enhance task prioritization.

## Current Status

- Basic AI prioritization model implemented and exposed via API.
- Flask app running with debug mode enabled.
- Unit tests present but coverage and robustness can be improved.

## Future Implementation Suggestions

- Improve AI models with more features and training data.
- Add authentication and rate limiting to AI API.
- Enhance error handling and input validation.
- Provide batch processing and asynchronous prioritization.
- Integrate AI service more tightly with backend and frontend.
- Add monitoring and logging for AI service performance.

---
