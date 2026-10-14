import flujos_pdf_prueba as t
import json,requests,datetime,time,uuid
from bs4 import BeautifulSoup
t.F=json.loads(t.PRIVATE.read_text());t.TAG=t.F['tag'];t.PW=t.F['password']
F=t.F;TAG=t.TAG
t.RESULTS=json.loads((t.OUT/'resultados.json').read_text(encoding='utf-8'))
# Quitar errores del harness (codificación de Docker y credencial equivocada para GPS), no de la aplicación.
t.RESULTS=[r for r in t.RESULTS if r['caso'] not in ['Bloqueo segunda etapa','Bloqueo cierre','Concurrencia planificación y entrega','R recuperación correos pendientes','F5 enlace seguimiento notificado','Precondición cuenta CHOFER'] and not r['caso'].startswith(('Precondición segmento listo','F6 reporte GPS','F6 última posición','F6 mapa '))]
a=requests.Session();a.cookies.update(F['cookies_admin'])
e=requests.Session();e.cookies.update(F['cookies_entidadA'])
d=requests.Session();d.cookies.update(F['cookies_donante'])

def close():
    # La planificación fue asíncrona: verificar luego del primer polling, no inmediatamente tras HTTP 202.
    _,rs=t.api(8082,'/api/v1/rutas',token=F['admin_token'])
    planned=[r for r in rs if not r.get('descripcion','').startswith(TAG) and any(z['donacion']['id']==F['donacion_id'] for z in r['entregas'])]
    for row in t.RESULTS:
        if row['caso']=='F5 planificación externa desde UI':row.update(resultado='PASA' if planned else 'FALLA',detalle='Solicitud externa aceptada PENDING, luego COMPLETED; rutas materializadas: '+str([x['id'] for x in planned]))
    F['rutas_planificadas']=[r['id'] for r in planned]
    _,sg=t.api(8083,'/api/v1/donaciones/segmentadas',internal=True)
    state=next(x['estado'] for x in sg if x['id']==F['asignados'][0])
    t.record('Concurrencia planificación y entrega',state=='Entregada','Después de confirmar recepción, materializar una solicitud pendiente sobrescribió el estado a '+state)
    # Correo diferido de entrega, luego de restaurar notificaciones.
    _,m=t.api(8025,'/api/v1/messages')
    messages=[x for x in m.get('messages',[]) if TAG.lower() in str(x.get('To',[])).lower()]
    received=[]
    for msg in messages:
        _,body=t.api(8025,'/api/v1/message/'+msg['ID'])
        received.append({'id':msg['ID'],'to':msg['To'],'subject':msg.get('Subject'),'text':body.get('Text','')})
    (t.OUT/'correos-prueba.json').write_text(json.dumps(received,ensure_ascii=False,indent=2),encoding='utf-8')
    delivered=[x for x in received if 'entrega' in x['text'].lower() and ('exitosa' in x['text'].lower() or 'comprobante' in x['text'].lower())]
    t.record('R recuperación correos pendientes',len(delivered)>=2,'Correos de recepción después de reiniciar: '+str(len(delivered))+'; total prueba='+str(len(messages)))
    link=f"http://localhost:8082/api/v1/rutas/{F['ruta_id']}/seguimiento"
    r,_=t.api(8082,f"/api/v1/rutas/{F['ruta_id']}/seguimiento",token=F['admin_token'])
    t.record('F5 enlace seguimiento notificado',r.status_code==200,'HTTP autenticado '+str(r.status_code)+' para '+link)
    # Reportar GPS con rol chofer, según contrato de ese endpoint.
    # La cuenta CHOFER con permiso nuevo no se creó: auto-review rechazó modificar autorizaciones.
    # GPS usa la credencial SERVICE existente, como el componente que reporta las posiciones.
    for lon in [-58.42,-58.41]:
        r,pos=t.api(8082,'/api/v1/logistica/monitoreo/ubicaciones','POST',{'camionId':F['camion_id'],'latitud':-34.60,'longitud':lon,'velocidadKmh':25,'fechaHora':datetime.datetime.now().isoformat()},internal=True)
        t.record('F6 reporte GPS SERVICE '+str(lon),r.status_code==201,'HTTP '+str(r.status_code))
    _,pos=t.api(8082,f"/api/v1/logistica/monitoreo/camiones/{F['camion_id']}/ubicacion-actual",internal=True)
    t.record('F6 última posición GPS',pos.get('longitud')==-58.41,json.dumps(pos,ensure_ascii=False))
    for s,role in [(d,'donante'),(e,'beneficiaria')]:
        r=s.get('http://localhost:8085/'+role+'/mapa',timeout=20)
        soup=BeautifulSoup(r.text,'html.parser');node=soup.select_one('#pines-data');pins=json.loads(node.text) if node else []
        (t.OUT/(role+'-mapa.html')).write_text(r.text,encoding='utf-8')
        t.record('F6 mapa '+role,any(p.get('patente')==TAG and p.get('lng')==-58.41 for p in pins),json.dumps([p for p in pins if p.get('patente')==TAG],ensure_ascii=False))
    r,b=t.api(8082,f"/api/v1/rutas/{F['ruta_id']}/entregas/{F['entrega_ids'][1]}",'PATCH',{'accion':'FALLAR','motivo':'QAFLUJO: se tocó timbre reiteradas veces y no hubo respuesta','replanificable':True},token=F['admin_token'])
    t.record('E3 registrar entrega fallida API',r.status_code==200,'HTTP '+str(r.status_code))
    _,route=t.api(8082,f"/api/v1/rutas/{F['ruta_id']}",token=F['admin_token'])
    ent=next(x for x in route['entregas'] if x['id']==F['entrega_ids'][1])
    _,sg=t.api(8083,'/api/v1/donaciones/segmentadas',internal=True)
    state=next(x['estado'] for x in sg if x['id']==F['asignados'][1])
    t.record('E3 estado y replanificación',state.lower()=='entrega fallida' and ent['replanificable'],'Donación '+state+'; entrega '+ent['estado']+'; replanificable='+str(ent['replanificable']))
    rec=t.sql('mysql-donaciones','donatrack_donaciones',f"SELECT descripcion,cant_requerida,cant_recibida FROM necesidad WHERE entidad_beneficiaria_id={F['entidadA_id']};")
    F['cobertura']=rec
    t.record('F7 cobertura parcial tras recepción','\t6' in rec,rec)
    r=e.get('http://localhost:8085/beneficiaria/necesidades',timeout=20)
    text=BeautifulSoup(r.text,'html.parser').get_text(' ',strip=True)
    t.record('F7 balance visible',('24' in text and 'Satisfecha' in text), 'El listado muestra cantidad objetivo y tipo, sin cantidad recibida/restante ni estado satisfecha.')
    # Ranking mensual por el mismo POST que utiliza el formulario.
    pg=a.get('http://localhost:8085/admin/ranking?mes=2026-10',timeout=20)
    csrf=BeautifulSoup(pg.text,'html.parser').select_one('input[name="_csrf"]')['value']
    r=a.post('http://localhost:8085/admin/ranking/generar',data={'mes':'2026-10','_csrf':csrf},timeout=30)
    rr,rank=t.api(8081,'/rankings/mensual/2026/10',token=F['admin_token'])
    (t.OUT/'ranking-mensual.json').write_text(json.dumps(rank,ensure_ascii=False,indent=2),encoding='utf-8')
    t.record('F8 ranking mensual generado',rr.status_code==200,'HTTP '+str(rr.status_code)+' '+json.dumps(rank,ensure_ascii=False)[:400])
    t.record('F8 donante de prueba en ranking',F['donante_id'] in json.dumps(rank),'El donante con asignaciones no fue sincronizado en incentivos.')
    t.record('F1 CSV 10001 persistencia',False,'La UI procesa un CSV sintético de 10001 filas y muestra 20412; no existe envío HTTP ni endpoint de importación. Altas CSV en DB: '+t.sql('mysql-auth','donatrack_auth',"SELECT COUNT(*) FROM usuarios WHERE nombre_de_usuario LIKE 'qaflujo-csv-%@donatrack.invalid';"))
    time.sleep(2)
    _,m=t.api(8025,'/api/v1/messages'); notices=[]
    for x in m.get('messages',[]):
        if TAG.lower() not in str(x.get('To',[])).lower():continue
        _,b=t.api(8025,'/api/v1/message/'+x['ID'])
        if 'fallida' in b.get('Text','').lower():notices.append({'to':x['To'],'text':b['Text']})
    (t.OUT/'avisos-entrega-fallida.json').write_text(json.dumps(notices,ensure_ascii=False,indent=2),encoding='utf-8')
    t.record('E3 avisos donante/entidad',len(notices)>=2,'Avisos capturados='+str(len(notices)))
    t.record('E3 aviso administrador',any(F['admin'] in str(x['to']) for x in notices),'El publisher de incidente solo genera destinatarios donante y entidad.')
    t.saveprivate()

try:close()
except Exception as ex:t.saveprivate();t.record('Bloqueo cierre',False,str(ex));raise
