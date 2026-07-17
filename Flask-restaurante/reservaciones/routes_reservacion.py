from flask import Blueprint, jsonify, request
from datetime import datetime

from models import db, Reservacion

reservaciones_bp = Blueprint("reservaciones", __name__)


""" Metodo para obtener reservaciones """
@reservaciones_bp.route("/reservaciones", methods=["GET"])
def obtener_reservaciones():

    reservaciones = Reservacion.query.all()

    resultado = []

    for r in reservaciones:
        resultado.append({
            "id": r.id,
            "cliente": r.cliente,
            "telefono": r.telefono,
            "fecha": r.fecha.strftime("%Y-%m-%d"),
            "hora": r.hora.strftime("%H:%M:%S"),
            "personas": r.personas,
            "mesa": r.mesa,
            "notas": r.notas
        })

    return jsonify(resultado)

""" Metodo para obtener reservaciones por id """
@reservaciones_bp.route("/reservaciones/<int:id>", methods=["GET"])
def obtener_reservacion(id):

    r = Reservacion.query.get(id)

    if not r:
        return jsonify({"error": "Reservación no encontrada"}), 404

    return jsonify({
        "id": r.id,
        "cliente": r.cliente,
        "telefono": r.telefono,
        "fecha": r.fecha.strftime("%Y-%m-%d"),
        "hora": r.hora.strftime("%H:%M:%S"),
        "personas": r.personas,
        "mesa": r.mesa,
        "notas": r.notas
    })

""" Metodo para crear una nueva reservacion """
@reservaciones_bp.route("/reservaciones", methods=["POST"])
def crear_reservacion():

    datos = request.get_json()

    if not datos:
        return jsonify({"error": "No se recibió información"}), 400

    obligatorios = [
        "cliente",
        "telefono",
        "fecha",
        "hora",
        "personas"
    ]

    for campo in obligatorios:
        if campo not in datos or datos[campo] == "":
            return jsonify({"error": f"El campo {campo} es obligatorio"}), 400

    nueva = Reservacion(
        cliente=datos["cliente"],
        telefono=datos["telefono"],
        fecha=datetime.strptime(datos["fecha"], "%Y-%m-%d").date(),
        hora=datetime.strptime(datos["hora"], "%H:%M").time(),
        personas=datos["personas"],
        mesa=datos.get("mesa"),
        notas=datos.get("notas")
    )

    db.session.add(nueva)
    db.session.commit()

    return jsonify({
        "mensaje": "Reservación creada",
        "id": nueva.id
    }), 201

""" Metodo para actualizar una reservacion a traves del id """
@reservaciones_bp.route("/reservaciones/<int:id>", methods=["PUT"])
def actualizar_reservacion(id):

    datos = request.get_json()
    reservacion = Reservacion.query.get(id)

    if not reservacion:
        return jsonify({"error": "Reservación no encontrada"}), 404

    reservacion.cliente = datos.get("cliente", reservacion.cliente)
    reservacion.telefono = datos.get("telefono", reservacion.telefono)

    if "fecha" in datos:
        reservacion.fecha = datetime.strptime(datos["fecha"], "%Y-%m-%d").date()

    if "hora" in datos: 
        reservacion.hora = datetime.strptime(datos["hora"], "%H:%M").time()

    reservacion.personas = datos.get("personas", reservacion.personas)
    reservacion.mesa = datos.get("mesa", reservacion.mesa)
    reservacion.notas = datos.get("notas", reservacion.notas)

    db.session.commit()

    return jsonify({"mensaje": "Reservación actualizada"})

""" Metodo para eliminar una reservacion """
@reservaciones_bp.route("/reservaciones/<int:id>", methods=["DELETE"])
def eliminar_reservacion(id):

    reservacion = Reservacion.query.get(id)

    if not reservacion:
        return jsonify({"error": "Reservación no encontrada"}), 404

    db.session.delete(reservacion)
    db.session.commit()

    return jsonify({
        "mensaje": "Reservación eliminada"
    })