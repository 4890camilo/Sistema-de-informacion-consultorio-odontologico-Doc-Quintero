#!/usr/bin/env python3

import datetime
import json
import os
import sys
import urllib.error
import urllib.request

API = sys.argv[1].rstrip('/') if len(sys.argv) > 1 else 'http://localhost:8080/api'

def llamar(metodo, ruta, token=None, cuerpo=None):
    datos = json.dumps(cuerpo).encode() if cuerpo is not None else None
    req = urllib.request.Request(API + ruta, data=datos, method=metodo)
    if datos is not None:
        req.add_header('Content-Type', 'application/json')
    if token:
        req.add_header('Authorization', 'Bearer ' + token)
    try:
        with urllib.request.urlopen(req, timeout=60) as r:
            txt = r.read().decode()
            return r.status, (json.loads(txt) if txt else None)
    except urllib.error.HTTPError as e:
        txt = e.read().decode()
        try:
            return e.code, json.loads(txt)
        except ValueError:
            return e.code, txt

def entrar(email, clave):
    s, r = llamar('POST', '/auth/login', cuerpo={'email': email, 'password': clave})
    if s != 200:
        sys.exit(f'No se pudo iniciar sesión con {email}: {s} {r}')
    return r['token']

def requerido(nombre):
    v = os.environ.get(nombre)
    if not v:
        sys.exit(f'Defina la variable de entorno {nombre}')
    return v

admin = entrar(requerido('DEMO_ADMIN_EMAIL'), requerido('DEMO_ADMIN_PASSWORD'))
cuentas = {
    'ODONTOLOGO': ('demo.odontologo@docquintero.com', 'Dra. Valentina Rojas (demo)', requerido('DEMO_PASSWORD_ODONTOLOGO')),
    'AUXILIAR': ('demo.auxiliar@docquintero.com', 'Laura Pérez (demo)', requerido('DEMO_PASSWORD_AUXILIAR')),
}
for rol, (email, nombre, clave) in cuentas.items():
    s, r = llamar('POST', '/auth/register', admin, {'email': email, 'password': clave, 'nombre': nombre, 'roles': [rol]})
    print(f'Cuenta {rol}: {"creada" if s in (200, 201) else "ya existía o no se creó (" + str(s) + ")"}')

odo = entrar(cuentas['ODONTOLOGO'][0], cuentas['ODONTOLOGO'][2])
aux = entrar(cuentas['AUXILIAR'][0], cuentas['AUXILIAR'][2])
s, odontologos = llamar('GET', '/odontologos', aux)
odo_id = next(o['id'] for o in odontologos if o['nombre'] == cuentas['ODONTOLOGO'][1])

franjas = []
for dia in ['MONDAY', 'TUESDAY', 'WEDNESDAY', 'THURSDAY', 'FRIDAY']:
    franjas += [{'dia': dia, 'inicio': '08:00', 'fin': '12:00', 'intervaloMinutos': 30},
                {'dia': dia, 'inicio': '14:00', 'fin': '18:00', 'intervaloMinutos': 30}]
franjas.append({'dia': 'SATURDAY', 'inicio': '08:00', 'fin': '12:00', 'intervaloMinutos': 30})
s, _ = llamar('PUT', f'/horarios/{odo_id}', admin, franjas)
print('Horario de atención:', 'guardado' if s == 200 else s)

pacientes_demo = [
    ('1000000001', 'Andrea', 'Gómez Demo', '1990-04-12', 'F', 'Bogotá', 'Ninguna', 'O+'),
    ('1000000002', 'Carlos', 'Martínez Demo', '1985-09-30', 'M', 'Bogotá', 'Penicilina', 'A+'),
    ('1000000003', 'Sofía', 'Hernández Demo', '2012-02-05', 'F', 'Chía', 'Ninguna', 'O-'),
    ('1000000004', 'Jorge', 'Ramírez Demo', '1972-11-20', 'M', 'Soacha', 'Látex', 'B+'),
    ('1000000005', 'María', 'Torres Demo', '1998-07-18', 'F', 'Bogotá', 'Ninguna', 'AB+'),
    ('1000000006', 'Luis', 'Castro Demo', '1965-01-25', 'M', 'Bogotá', 'Ibuprofeno', 'O+'),
]
s, existentes = llamar('GET', '/pacientes', aux)
por_documento = {p['identificationNumber']: p for p in existentes}
pacientes = []
for doc, nombre, apellido, nac, sexo, ciudad, alergias, sangre in pacientes_demo:
    if doc in por_documento:
        pacientes.append(por_documento[doc])
        continue
    datos = {'identificationNumber': doc, 'tipoDocumento': 'TI' if nac.startswith('2012') else 'CC', 'firstName': nombre,
             'lastName': apellido, 'birthDate': nac, 'sexo': sexo, 'email': f'{nombre.lower()}.demo@ejemplo.com',
             'phone': '300' + doc[-7:], 'address': 'Dirección de prueba ' + doc[-2:], 'ciudad': ciudad,
             'bloodType': sangre, 'allergies': alergias, 'insurance': 'Particular', 'tipoPaciente': 'Particular'}
    if nac.startswith('2012'):
        datos['acudiente'] = {'nombre': 'Patricia Hernández Demo', 'identificacion': '52000001', 'parentesco': 'Madre', 'telefono': '3109990001'}
    s, p = llamar('POST', '/pacientes', aux, datos)
    pacientes.append(p)
print('Pacientes ficticios:', len(pacientes))

historias = {}
anamnesis = [
    ('Control y limpieza semestral', ['Hipertensión controlada'], ['Bruxismo']),
    ('Dolor en molar inferior derecho', [], ['Consumo de café']),
    ('Valoración de ortodoncia', [], []),
    ('Sensibilidad dental al frío', ['Diabetes tipo 2'], ['Tabaquismo']),
]
for p, (motivo, personales, habitos) in zip(pacientes[:4], anamnesis):
    s, hc = llamar('GET', f"/historia-clinica/paciente/{p['id']}", odo)
    if s != 200:
        s, hc = llamar('POST', '/historia-clinica', odo, {'pacienteId': p['id'], 'anamnesis': {
            'motivoConsulta': motivo, 'alergias': 'Ninguna conocida', 'medicamentos': 'Ninguno',
            'enfermedadesSistemicas': personales, 'habitos': habitos, 'antecedentesOdontologicos': 'Restauraciones previas'}})
    historias[p['id']] = hc
    if hc.get('evolutionsCount', 0) == 0:
        hoy = datetime.datetime.now().replace(second=0, microsecond=0)
        for i, (dx, cie, tto, obs, piezas) in enumerate([
            ('Caries de la dentina', 'K02.1', 'Resina de fotocurado', 'Control en 6 meses', '46'),
            ('Gingivitis crónica', 'K05.1', 'Profilaxis y detartraje', 'Refuerzo de técnica de cepillado', ''),
        ]):
            llamar('POST', f"/historia-clinica/{hc['id']}/evoluciones", odo, {
                'fecha': (hoy - datetime.timedelta(days=30 - i * 15)).isoformat(), 'diagnostico': dx, 'codigoCie10': cie,
                'tratamiento': tto, 'observaciones': obs, 'piezasDentales': piezas})
print('Historias clínicas:', len(historias))

s, planes = llamar('GET', f"/planes-tratamiento/paciente/{pacientes[1]['id']}", odo)
if s == 200 and not planes:
    s, plan = llamar('POST', '/planes-tratamiento', odo, {'pacienteId': pacientes[1]['id'], 'nombre': 'Rehabilitación sector posterior', 'descuento': 20000,
        'prestaciones': [{'codigo': '232101', 'nombre': 'Resina de fotocurado', 'piezaDental': '46', 'valor': 120000},
                         {'codigo': '237301', 'nombre': 'Endodoncia unirradicular', 'piezaDental': '45', 'valor': 350000},
                         {'codigo': '997301', 'nombre': 'Profilaxis', 'piezaDental': '', 'valor': 80000}]})
    llamar('PATCH', f"/planes-tratamiento/{plan['id']}/estado", odo, {'estado': 'ACEPTADO'})
    llamar('PATCH', f"/planes-tratamiento/{plan['id']}/prestaciones/2/realizar", odo)
    print('Plan de tratamiento: creado')

dia = datetime.date.today() + datetime.timedelta(days=1)
citas = 0
agenda = [('08:00', 0, 'CONFIRMADA'), ('09:00', 1, 'RESERVADA'), ('10:30', 2, 'ATENDIDA'), ('14:00', 3, 'RESERVADA'),
          ('15:00', 4, 'NO_ASISTIO'), ('16:30', 5, 'CONFIRMADA')]
dias_usados = 0
while dias_usados < 3:
    if dia.weekday() < 5:
        for hora, i, estado in agenda[dias_usados::2] if dias_usados else agenda:
            s, c = llamar('POST', '/citas', aux, {'pacienteId': pacientes[i]['id'], 'odontologoId': odo_id,
                'fechaHora': f'{dia}T{hora}:00', 'duracionMinutos': 30, 'duracionBloque': 30, 'tipo': 'CONSULTA_GENERAL',
                'notas': 'Cita de demostración', 'comentarioInterno': '', 'notificarPaciente': False})
            if s in (200, 201):
                citas += 1
                if estado != 'RESERVADA':
                    llamar('PATCH', f"/citas/{c['id']}/estado", odo, {'estado': estado})
        dias_usados += 1
    dia += datetime.timedelta(days=1)
print('Citas de demostración creadas:', citas)
print('Listo. Odontólogo:', cuentas['ODONTOLOGO'][0], '| Auxiliar:', cuentas['AUXILIAR'][0])
