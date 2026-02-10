import os
from dotenv import load_dotenv

load_dotenv()

class Config:
    DEBUG = os.getenv('FLASK_DEBUG', 'False') == 'True'
    MODEL_PATH = os.getenv('MODEL_PATH', 'models/priority_model.pkl')
    SCALER_PATH = os.getenv('SCALER_PATH', 'models/scaler.pkl')
    SECRET_KEY = os.getenv('SECRET_KEY', 'your-secret-key-here')