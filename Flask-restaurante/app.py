from flask import Flask
from config import DevelopmentConfig
from models import db
from reservaciones.routes_reservacion import reservaciones_bp

app = Flask(__name__)

app.config.from_object(DevelopmentConfig)

db.init_app(app)

# Registrar rutas
app.register_blueprint(reservaciones_bp)

if __name__ == "__main__":
    with app.app_context(): 
        db.create_all() 
    app.run(host="0.0.0.0", port=5000, debug=True)