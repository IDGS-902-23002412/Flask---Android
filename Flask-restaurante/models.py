from flask_sqlalchemy import SQLAlchemy
 
db = SQLAlchemy()
 
 
class Reservacion(db.Model):
    __tablename__ = 'reservaciones'
 
    id = db.Column(db.Integer, primary_key=True)
    cliente = db.Column(db.String(100), nullable=False)
    telefono = db.Column(db.String(20), nullable=False)
    fecha = db.Column(db.Date, nullable=False)
    hora = db.Column(db.Time, nullable=False)
    personas = db.Column(db.Integer, nullable=False)
    mesa = db.Column(db.Integer, nullable=True)
    notas = db.Column(db.String(255), nullable=True)


