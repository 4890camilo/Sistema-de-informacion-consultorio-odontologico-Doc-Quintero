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

def pieza(n, condicion, superficies=None, cie=None, cie_desc=None, cups=None, cups_desc=None, notas=None, estado=None):
    return {'numeroPieza': n, 'condicion': condicion, 'superficiesEstado': superficies or {},
            'superficiesAfectadas': [s.upper() for s in (superficies or {})], 'codigoCie10': cie, 'descripcionCie10': cie_desc,
            'codigoCups': cups, 'descripcionCups': cups_desc, 'notas': notas, 'estado': estado}

def sondaje(n, profundidad, sangrado=False, movilidad='NINGUNA', furca='NINGUNA', ausente=False):
    return {'numeroPieza': n, 'profundidadSondaje': profundidad, 'margenGingival': [0] * 6,
            'sangrado': [sangrado] * 6, 'placa': [sangrado] * 6, 'furca': furca, 'movilidad': movilidad, 'ausente': ausente}

PERFILES = {
    '1000000001': {
        'anamnesis': {'motivoConsulta': 'Control y limpieza semestral', 'enTratamientoMedico': True,
                      'detalleTratamiento': 'Control de hipertensión arterial con medicina interna', 'medicamentos': 'Losartán 50 mg cada 24 h',
                      'alergias': 'Ninguna conocida', 'enfermedadesSistemicas': ['Hipertensión arterial controlada'],
                      'antecedentesFamiliares': ['Diabetes tipo 2 (madre)'], 'antecedentesQuirurgicos': 'Ninguno',
                      'habitos': ['Bruxismo nocturno'], 'antecedentesOdontologicos': 'Resinas en molares hace 3 años',
                      'embarazo': False, 'alertasMedicas': 'Tomar la presión arterial antes de procedimientos', 'comentarios': 'Usa placa de descarga nocturna'},
        'odontograma': [pieza(16, 'RESTAURACION', {'mesial': 'RESTAURACION'}, cups='232101', cups_desc='Resina de fotocurado', estado='REALIZADO'),
                        pieza(26, 'RESTAURACION', {'distal': 'RESTAURACION'}, cups='232101', cups_desc='Resina de fotocurado', estado='REALIZADO'),
                        pieza(36, 'CARIES', {'mesial': 'CARIES'}, 'K02.1', 'Caries de la dentina', '232101', 'Resina de fotocurado', estado='PENDIENTE'),
                        pieza(11, 'SANO', notas='Desgaste incisal leve por bruxismo')],
        'odontograma_obs': 'Desgaste incisal compatible con bruxismo. Caries mesial en 36.',
        'evoluciones': [('Gingivitis asociada a placa', 'K05.1', 'Profilaxis, detartraje supragingival y pulido', 'Control en 6 meses', ''),
                        ('Caries de la dentina en 36', 'K02.1', 'Resina de fotocurado en superficie mesial de 36', 'Sin sensibilidad posoperatoria', '36')],
    },
    '1000000002': {
        'anamnesis': {'motivoConsulta': 'Dolor en molar inferior derecho al masticar y con el frío', 'enTratamientoMedico': False,
                      'medicamentos': 'Ninguno', 'alergias': 'Penicilina', 'enfermedadesSistemicas': [], 'antecedentesFamiliares': ['Hipertensión (padre)'],
                      'antecedentesQuirurgicos': 'Apendicectomía (2010)', 'habitos': ['Consumo alto de café'],
                      'antecedentesOdontologicos': 'Última consulta hace 2 años', 'embarazo': False,
                      'alertasMedicas': 'ALÉRGICO A LA PENICILINA', 'comentarios': ''},
        'odontograma': [pieza(46, 'ENDODONCIA', {'mesial': 'CARIES', 'distal': 'CARIES'}, 'K04.0', 'Pulpitis', '237301', 'Endodoncia', estado='EN_PROGRESO'),
                        pieza(45, 'CARIES', {'distal': 'CARIES'}, 'K02.1', 'Caries de la dentina', '232101', 'Resina de fotocurado', estado='PENDIENTE'),
                        pieza(37, 'AMALGAMA', {'vestibular': 'AMALGAMA'}, estado='REALIZADO'),
                        pieza(18, 'EXTRACCION_INDICADA', cie='K01.1', cie_desc='Diente impactado', notas='Tercer molar semi-incluido', estado='PENDIENTE')],
        'odontograma_obs': 'Pulpitis en 46 con tratamiento de conductos en curso.',
        'evoluciones': [('Pulpitis irreversible en 46', 'K04.0', 'Apertura cameral, pulpectomía y medicación intraconducto', 'Se formula analgésico; evitar masticar del lado derecho', '46'),
                        ('Pulpitis irreversible en 46 (continuación)', 'K04.0', 'Obturación de conductos y restauración provisional', 'Paciente asintomático; pendiente corona', '46')],
        'plan': ('Rehabilitación sector posterior derecho', 20000,
                 [('232101', 'Resina de fotocurado', '45', 120000), ('237301', 'Endodoncia multirradicular', '46', 450000),
                  ('237401', 'Corona en metal-porcelana', '46', 650000), ('997301', 'Profilaxis', '', 80000)], [3]),
        'receta': ('Ibuprofeno 400 mg: 1 tableta cada 8 horas por 3 días', 'Tomar después de las comidas. No usar penicilinas (alérgico).'),
    },
    '1000000003': {
        'anamnesis': {'motivoConsulta': 'Valoración de ortodoncia por dientes apiñados', 'enTratamientoMedico': False, 'medicamentos': 'Ninguno',
                      'alergias': 'Ninguna conocida', 'enfermedadesSistemicas': [], 'antecedentesFamiliares': ['Maloclusión clase II (padre)'],
                      'antecedentesQuirurgicos': 'Ninguno', 'habitos': ['Respiración oral', 'Onicofagia'],
                      'antecedentesOdontologicos': 'Sellantes a los 8 años', 'embarazo': False,
                      'alertasMedicas': 'Paciente menor de edad: atender con acudiente', 'comentarios': 'Acudiente: Patricia Hernández (madre)'},
        'odontograma': [pieza(16, 'SELLANTE', estado='REALIZADO'), pieza(26, 'SELLANTE', estado='REALIZADO'),
                        pieza(36, 'SELLANTE', estado='REALIZADO'), pieza(46, 'SELLANTE', estado='REALIZADO'),
                        pieza(13, 'SANO', cie='K07.3', cie_desc='Anomalías de la posición del diente', notas='Canino en vestibuloversión'),
                        pieza(23, 'SANO', cie='K07.3', cie_desc='Anomalías de la posición del diente', notas='Canino en vestibuloversión')],
        'odontograma_obs': 'Apiñamiento anterosuperior. Sellantes en primeros molares en buen estado.',
        'evoluciones': [('Apiñamiento dental anterosuperior', 'K07.3', 'Valoración de ortodoncia, toma de fotografías y modelos', 'Se solicitan radiografía panorámica y cefalométrica', ''),
                        ('Maloclusión clase II', 'K07.2', 'Explicación del plan de ortodoncia a la paciente y su acudiente', 'Se entrega consentimiento informado para firma', '')],
    },
    '1000000004': {
        'anamnesis': {'motivoConsulta': 'Sensibilidad dental al frío y sangrado de encías', 'enTratamientoMedico': True,
                      'detalleTratamiento': 'Diabetes tipo 2 en control', 'medicamentos': 'Metformina 850 mg cada 12 h', 'alergias': 'Látex',
                      'enfermedadesSistemicas': ['Diabetes mellitus tipo 2'], 'antecedentesFamiliares': ['Diabetes (padre y hermano)'],
                      'antecedentesQuirurgicos': 'Ninguno', 'habitos': ['Tabaquismo (10 cigarrillos al día)'],
                      'antecedentesOdontologicos': 'Extracción de 17 hace 5 años', 'embarazo': False,
                      'alertasMedicas': 'ALÉRGICO AL LÁTEX. Diabético: verificar glucemia', 'comentarios': 'Usar guantes de nitrilo'},
        'odontograma': [pieza(17, 'AUSENTE', estado='REALIZADO'), pieza(21, 'CORONA', estado='REALIZADO'),
                        pieza(31, 'SANO', cie='K05.3', cie_desc='Periodontitis crónica', notas='Movilidad grado I'),
                        pieza(41, 'SANO', cie='K05.3', cie_desc='Periodontitis crónica', notas='Movilidad grado I')],
        'odontograma_obs': 'Periodontitis crónica generalizada. Recesión gingival en sector anteroinferior.',
        'periodontograma': [sondaje(16, [5, 4, 5, 5, 4, 6], True, furca='CLASE_I'), sondaje(17, [0] * 6, ausente=True),
                            sondaje(31, [4, 5, 4, 4, 5, 4], True, movilidad='GRADO_I'), sondaje(41, [4, 4, 5, 5, 4, 4], True, movilidad='GRADO_I'),
                            sondaje(36, [3, 3, 4, 3, 3, 4], True), sondaje(46, [4, 3, 3, 4, 3, 3])],
        'evoluciones': [('Gingivitis crónica', 'K05.1', 'Profilaxis y detartraje supragingival', 'Refuerzo de técnica de cepillado', ''),
                        ('Periodontitis crónica generalizada', 'K05.3', 'Raspaje y alisado radicular, cuadrantes 3 y 4', 'Se recomienda dejar de fumar; control de glucemia', '31, 41, 36, 46')],
        'plan': ('Tratamiento periodontal', 0,
                 [('240100', 'Raspaje y alisado radicular por cuadrante', '', 180000), ('240100', 'Raspaje y alisado radicular por cuadrante', '', 180000),
                  ('997301', 'Control periodontal', '', 80000)], [0]),
    },
    '1000000005': {
        'anamnesis': {'motivoConsulta': 'Mejorar el color y la forma de los dientes anteriores', 'enTratamientoMedico': False,
                      'medicamentos': 'Ninguno', 'alergias': 'Ninguna conocida', 'enfermedadesSistemicas': [], 'antecedentesFamiliares': [],
                      'antecedentesQuirurgicos': 'Ninguno', 'habitos': ['Consumo de café y té'],
                      'antecedentesOdontologicos': 'Ortodoncia terminada hace 6 años', 'embarazo': False, 'alertasMedicas': '', 'comentarios': ''},
        'odontograma': [pieza(11, 'RESTAURACION', {'mesial': 'RESTAURACION'}, cups='232101', cups_desc='Resina de fotocurado', estado='REALIZADO'),
                        pieza(21, 'RESTAURACION_MAL_ESTADO', {'distal': 'RESTAURACION_MAL_ESTADO'}, 'K08.8', 'Otros trastornos de los dientes',
                              '232101', 'Cambio de resina', estado='PENDIENTE')],
        'odontograma_obs': 'Pigmentaciones extrínsecas. Resina desadaptada en 21.',
        'evoluciones': [('Pigmentación extrínseca', 'K03.6', 'Profilaxis y blanqueamiento en consultorio (primera sesión)', 'Evitar café, té y vino por 48 horas', '')],
    },
    '1000000006': {
        'anamnesis': {'motivoConsulta': 'Le faltan dientes y quiere una prótesis para masticar mejor', 'enTratamientoMedico': True,
                      'detalleTratamiento': 'Cardiología: control de arritmia', 'medicamentos': 'Warfarina 5 mg diaria', 'alergias': 'Ibuprofeno',
                      'enfermedadesSistemicas': ['Fibrilación auricular', 'Hipertensión arterial'], 'antecedentesFamiliares': ['Cardiopatía (padre)'],
                      'antecedentesQuirurgicos': 'Cateterismo cardiaco (2022)', 'habitos': ['Exfumador'],
                      'antecedentesOdontologicos': 'Extracciones múltiples hace más de 10 años', 'embarazo': False,
                      'alertasMedicas': 'ANTICOAGULADO (warfarina): solicitar INR antes de extracciones. Alérgico al ibuprofeno', 'comentarios': ''},
        'odontograma': [pieza(16, 'AUSENTE', estado='REALIZADO'), pieza(26, 'AUSENTE', estado='REALIZADO'),
                        pieza(36, 'AUSENTE', estado='REALIZADO'), pieza(46, 'AUSENTE', estado='REALIZADO'),
                        pieza(13, 'CORONA', estado='REALIZADO'),
                        pieza(44, 'EXTRACCION_INDICADA', cie='K04.7', cie_desc='Absceso periapical sin fístula', notas='Requiere INR previo', estado='PENDIENTE')],
        'odontograma_obs': 'Edentulismo parcial posterior. Indicación de prótesis parcial removible.',
        'periodontograma': [sondaje(13, [3, 2, 3, 3, 2, 3]), sondaje(44, [6, 5, 6, 6, 5, 6], True, movilidad='GRADO_II'),
                            sondaje(16, [0] * 6, ausente=True), sondaje(46, [0] * 6, ausente=True)],
        'evoluciones': [('Edentulismo parcial', 'K08.1', 'Valoración protésica y toma de impresiones preliminares', 'Se solicita INR a cardiología antes de la extracción de 44', '16, 26, 36, 46'),
                        ('Absceso periapical en 44', 'K04.7', 'Drenaje y formulación', 'Control en 1 semana; no prescribir AINES (alergia y anticoagulación)', '44')],
        'plan': ('Rehabilitación oral con prótesis', 50000,
                 [('231100', 'Extracción dental simple', '44', 90000), ('234401', 'Prótesis parcial removible superior', '', 900000),
                  ('234401', 'Prótesis parcial removible inferior', '', 900000)], []),
        'receta': ('Acetaminofén 500 mg: 1 tableta cada 6 horas si hay dolor', 'No tomar ibuprofeno ni aspirina (alergia y anticoagulación).'),
    },
}

def pdf_demo(titulo, lineas):

    texto = ['BT /F1 18 Tf 60 760 Td (' + titulo + ') Tj ET'] + \
            [f'BT /F1 11 Tf 60 {720 - 18 * i} Td (' + l + ') Tj ET' for i, l in enumerate(lineas)]
    contenido = '\n'.join(texto).encode('latin-1', 'replace')
    objetos = [b'<< /Type /Catalog /Pages 2 0 R >>', b'<< /Type /Pages /Kids [3 0 R] /Count 1 >>',
               b'<< /Type /Page /Parent 2 0 R /MediaBox [0 0 612 792] /Contents 4 0 R /Resources << /Font << /F1 5 0 R >> >> >>',
               b'<< /Length ' + str(len(contenido)).encode() + b' >>\nstream\n' + contenido + b'\nendstream',
               b'<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica /Encoding /WinAnsiEncoding >>']
    salida, offsets = b'%PDF-1.4\n', []
    for i, o in enumerate(objetos, 1):
        offsets.append(len(salida))
        salida += f'{i} 0 obj\n'.encode() + o + b'\nendobj\n'
    xref = len(salida)
    salida += f'xref\n0 {len(objetos) + 1}\n0000000000 65535 f \n'.encode() + ''.join(f'{x:010d} 00000 n \n' for x in offsets).encode()
    salida += f'trailer\n<< /Size {len(objetos) + 1} /Root 1 0 R >>\nstartxref\n{xref}\n%%EOF\n'.encode()
    return salida

def subir_documento(token, paciente_id, hc_id, tipo, descripcion, nombre, contenido):
    limite = 'demo' + str(abs(hash(nombre)))
    partes = []
    for k, v in (('pacienteId', paciente_id), ('historiaClinicaId', hc_id), ('tipo', tipo), ('descripcion', descripcion)):
        partes.append(f'--{limite}\r\nContent-Disposition: form-data; name="{k}"\r\n\r\n{v}\r\n'.encode('utf-8'))
    partes.append(f'--{limite}\r\nContent-Disposition: form-data; name="file"; filename="{nombre}"\r\nContent-Type: application/pdf\r\n\r\n'.encode('utf-8')
                  + contenido + b'\r\n')
    cuerpo = b''.join(partes) + f'--{limite}--\r\n'.encode()
    req = urllib.request.Request(API + '/documentos', data=cuerpo, method='POST')
    req.add_header('Content-Type', f'multipart/form-data; boundary={limite}')
    req.add_header('Authorization', 'Bearer ' + token)
    try:
        with urllib.request.urlopen(req, timeout=60) as r:
            return r.status
    except urllib.error.HTTPError as e:
        return e.code

ahora = datetime.datetime.now().replace(second=0, microsecond=0)
resumen = {'historias': 0, 'odontogramas': 0, 'periodontogramas': 0, 'evoluciones': 0, 'planes': 0, 'recetas': 0, 'documentos': 0}
for p in pacientes:
    perfil = PERFILES.get(p['identificationNumber'])
    if not perfil:
        continue
    nombre = f"{p['firstName']} {p['lastName']}"
    s, hc = llamar('GET', f"/historia-clinica/paciente/{p['id']}", odo)
    if s != 200:
        s, hc = llamar('POST', '/historia-clinica', odo, {'pacienteId': p['id'], 'anamnesis': perfil['anamnesis']})
    else:
        s, hc = llamar('PUT', f"/historia-clinica/{hc['id']}", odo, {'pacienteId': p['id'], 'anamnesis': perfil['anamnesis']})
    if s not in (200, 201):
        print(f'  No se pudo crear/actualizar la historia de {nombre}: {s} {hc}')
        continue
    resumen['historias'] += 1
    hc_id = hc['id']

    s, _ = llamar('GET', f'/historia-clinica/{hc_id}/odontograma/actual', odo)
    if s != 200:
        llamar('POST', f'/historia-clinica/{hc_id}/odontograma', odo,
               {'piezas': perfil['odontograma'], 'observaciones': perfil['odontograma_obs'], 'odontologoId': odo_id})
        resumen['odontogramas'] += 1

    if perfil.get('periodontograma'):
        s, _ = llamar('GET', f'/historia-clinica/{hc_id}/periodontograma/actual', odo)
        if s != 200 or _ is None:
            llamar('POST', f'/historia-clinica/{hc_id}/periodontograma', odo, {'registros': perfil['periodontograma'], 'odontologoId': odo_id})
            resumen['periodontogramas'] += 1

    s, evoluciones = llamar('GET', f'/historia-clinica/{hc_id}/evoluciones', odo)
    existentes = {e['diagnostico'] for e in (evoluciones or [])} if s == 200 else set()
    total = len(perfil['evoluciones'])
    for i, (dx, cie, tto, obs, piezas) in enumerate(perfil['evoluciones']):
        if dx in existentes:
            continue
        fecha = ahora - datetime.timedelta(days=20 * (total - i) + 3)
        s, _ = llamar('POST', f'/historia-clinica/{hc_id}/evoluciones', odo, {
            'fecha': fecha.isoformat(), 'diagnostico': dx, 'codigoCie10': cie, 'tratamiento': tto, 'observaciones': obs, 'piezasDentales': piezas})
        resumen['evoluciones'] += 1 if s in (200, 201) else 0

    if perfil.get('plan'):
        s, planes = llamar('GET', f"/planes-tratamiento/paciente/{p['id']}", odo)
        if s == 200 and not planes:
            nombre_plan, descuento, items, realizados = perfil['plan']
            s, plan = llamar('POST', '/planes-tratamiento', odo, {'pacienteId': p['id'], 'nombre': nombre_plan, 'descuento': descuento,
                'prestaciones': [{'codigo': c, 'nombre': n, 'piezaDental': pz, 'valor': v} for c, n, pz, v in items]})
            if s in (200, 201):
                llamar('PATCH', f"/planes-tratamiento/{plan['id']}/estado", odo, {'estado': 'ACEPTADO'})
                for idx in realizados:
                    llamar('PATCH', f"/planes-tratamiento/{plan['id']}/prestaciones/{idx}/realizar", odo)
                resumen['planes'] += 1

    if perfil.get('receta'):
        s, recetas = llamar('GET', f"/documentos-clinicos/paciente/{p['id']}", odo)
        if s == 200 and not recetas:
            meds, indic = perfil['receta']
            s, _ = llamar('POST', '/documentos-clinicos/generar-receta', odo, {'pacienteId': p['id'], 'pacienteNombre': nombre,
                'profesionalNombre': cuentas['ODONTOLOGO'][1], 'medicamentos': meds, 'indicaciones': indic})
            resumen['recetas'] += 1 if s in (200, 201) else 0

    s, docs = llamar('GET', f"/documentos/paciente/{p['id']}", odo)
    if s == 200 and not docs:
        for tipo, desc, archivo, lineas in [
            ('CONSENTIMIENTO', 'Consentimiento informado firmado', 'consentimiento-informado.pdf',
             [f'Paciente: {nombre}', f'Documento: {p["identificationNumber"]}', 'Procedimiento explicado, riesgos y beneficios.',
              'Firma del paciente: ____________________', 'DOCUMENTO DE DEMOSTRACION - DATOS FICTICIOS']),
            ('RADIOGRAFIA', 'Radiografía panorámica', 'radiografia-panoramica.pdf',
             [f'Paciente: {nombre}', 'Estudio: radiografía panorámica digital.', 'Hallazgos: ver odontograma de la historia clínica.',
              'DOCUMENTO DE DEMOSTRACION - DATOS FICTICIOS'])]:
            if subir_documento(odo, p['id'], hc_id, tipo, desc, archivo, pdf_demo(desc, lineas)) in (200, 201):
                resumen['documentos'] += 1
print('Historias clínicas completas:', resumen)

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
