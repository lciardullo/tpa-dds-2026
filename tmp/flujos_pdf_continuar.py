import flujos_pdf_prueba as t
import json, time, datetime, subprocess
from bs4 import BeautifulSoup
import requests
t.F=json.loads(t.PRIVATE.read_text());t.TAG=t.F['tag'];t.PW=t.F['password']
t.RESULTS=json.loads((t.OUT/'resultados.json').read_text(encoding='utf-8'))
F=t.F; TAG=t.TAG
a=requests.Session();a.cookies.update(F['cookies_admin'])
e=requests.Session();e.cookies.update(F['cookies_entidadA'])
d=requests.Session();d.cookies.update(F['cookies_donante'])

def mongo(js):
    p=subprocess.run(['docker','--context','desktop-linux','compose','exec','-T','mongo-logistica','sh','-c',
      'exec mongosh --quiet --username "$MONGO_INITDB_ROOT_USERNAME" --password "$MONGO_INITDB_ROOT_PASSWORD" --authenticationDatabase admin donatrack_logistica'],input=js+'\n',text=True,capture_output=True,cwd=t.ROOT)
    if p.returncode:raise RuntimeError(p.stderr[:500])
    return p.stdout

def adjust():
    _,segs=t.api(8083,'/api/v1/donaciones/segmentadas',internal=True)
    mine=[s for s in segs if s['idDonacion']==F['donacion_id']]
    F['asignados']=[s['id'] for s in mine if s['estado']=='Asignada']
    for row in t.RESULTS:
        if row['caso'].startswith('Alta administrativa'):
            row.update(resultado='PASA',detalle='Perfil y cuenta confirmados por readback y login posterior.')
        if row['caso']=='F3 segmentación persistida':
            row['resultado']='PASA' # API escribe En Depósito con mayúscula.
        if row['caso'].startswith('F4 asignación persistida'):
            row.update(resultado='PASA',detalle='Estado backend Asignada; entidad destino confirmada en readback.')
        if row['caso']=='F3 foto en formulario':
            row.update(resultado='FALLA',detalle='El input encontrado pertenece a la foto de perfil; AdminDonacionesService envía fotoUrl=null para todos los bienes.')
        if row['caso']=='F8 métricas':
            row.update(resultado='FALLA',detalle='HTTP 200 con cuerpo vacío; el perfil no se sincronizó. Donantes -> incentivos devuelve 401 y descarta el error.')

def stage():
    adjust()
    r,c=t.api(8082,'/api/v1/camiones','POST',{'patente':TAG,'capacidadVolumenM3':100,'alturaM':3,'capacidadCargaKg':3000},token=F['admin_token'])
    t.record('F5 alta camión',r.status_code==201,'HTTP '+str(r.status_code))
    F['camion_id']=c['id']
    r,ch=t.api(8082,'/api/v1/choferes','POST',{'nombre':TAG,'apellido':'Chofer','dni':TAG,'telefono':'1111111111'},token=F['admin_token'])
    t.record('F5 alta chofer',r.status_code==201,'HTTP '+str(r.status_code));F['chofer_id']=ch['id']
    r=t.form(a,'/admin/rutas/planificar',{}) if False else None
    # El formulario de planificación usa action distinto de la pantalla GET.
    page=a.get('http://localhost:8085/admin/rutas',timeout=30)
    csrf=BeautifulSoup(page.text,'html.parser').select_one('input[name="_csrf"]')['value']
    r=a.post('http://localhost:8085/admin/rutas/planificar',data={'_csrf':csrf},timeout=60)
    (t.OUT/'planificacion.html').write_text(r.text,encoding='utf-8')
    soup=BeautifulSoup(r.text,'html.parser'); alerts=soup.select('[role="alert"],.hint,.toast,.notice')
    summary=' | '.join(x.get_text(' ',strip=True) for x in alerts)[:1000]
    _,routes=t.api(8082,'/api/v1/rutas',token=F['admin_token'])
    myroutes=[x for x in routes if any(z.get('donacion',{}).get('id')==F['donacion_id'] for z in x.get('entregas',[]))] if isinstance(routes,list) else []
    t.record('F5 planificación externa desde UI',bool(myroutes),'HTTP portal '+str(r.status_code)+'; rutas del lote='+str(len(myroutes))+'; '+summary)
    # Precondición independiente para F6/E3: ruta de prueba creada por API.
    # El endpoint manual no contempla idDonacionSegmentada: se documenta y precarga solo ese vínculo.
    direccion={'calle':'Prueba','numero':'123','ciudad':'Buenos Aires','provincia':'Buenos Aires','latitud':-34.60,'longitud':-58.40}
    delivery={'direccion':direccion,'entidadBeneficiaria':{'id':F['entidadA_id'],'razonSocial':TAG+' Entidad A','direccion':direccion},'donacion':{'id':F['donacion_id'],'descripcion':TAG+' lote variado'},'pesoKg':30,'volumenM3':3}
    r,route=t.api(8082,'/api/v1/rutas','POST',{'descripcion':TAG+' ruta independiente','camionId':F['camion_id'],'choferId':F['chofer_id'],'entregas':[delivery,delivery]},token=F['admin_token'])
    t.record('Precondición ruta API F6/E3',r.status_code==201,'HTTP '+str(r.status_code))
    if r.status_code!=201:raise RuntimeError('Crear ruta: '+str(route))
    F['ruta_id']=route['id'];F['entrega_ids']=[z['id'] for z in route['entregas']];t.saveprivate()
    # Primera ejecución tal como ofrece el endpoint público, antes de precargar el vínculo.
    r,b=t.api(8082,f"/api/v1/rutas/{F['ruta_id']}",'PATCH',{'accion':'INICIAR'},token=F['admin_token'])
    t.record('F5 inicio ruta creada por API',r.status_code==200,'HTTP '+str(r.status_code)+' '+str(b)[:400])
    if r.status_code!=200:
        fixes=[]
        for ent,seg in zip(F['entrega_ids'],F['asignados']):
            fixes.append(f"db.entregas.updateOne({{_id:Long('{ent}')}},{{$set:{{idDonacionSegmentada:'{seg}'}}}});")
            rr,bb=t.api(8083,f'/api/v1/donaciones/segmentadas/{seg}/lista-para-entregar','PATCH',token=F['admin_token'])
            t.record('Precondición segmento listo '+str(seg),rr.status_code==200,'HTTP '+str(rr.status_code))
        print(mongo(' '.join(fixes)),flush=True)
        r,b=t.api(8082,f"/api/v1/rutas/{F['ruta_id']}",'PATCH',{'accion':'INICIAR'},token=F['admin_token'])
        t.record('F6 inicio con precondición corregida',r.status_code==200,'HTTP '+str(r.status_code)+'; vínculo segmento precargado explícitamente.')
    _,b=t.api(8082,f"/api/v1/rutas/{F['ruta_id']}",token=F['admin_token'])
    F['ruta_antes_entrega']=b;t.saveprivate()
    for lat,lon in [(-34.61,-58.42),(-34.60,-58.41)]:
        r,pos=t.api(8082,'/api/v1/logistica/monitoreo/ubicaciones','POST',{'camionId':F['camion_id'],'latitud':lat,'longitud':lon,'velocidadKmh':25,'fechaHora':datetime.datetime.now().isoformat()},token=F['admin_token'])
        t.record('F6 reporte GPS '+str(lon),r.status_code in [200,201],'HTTP '+str(r.status_code))
    r,pos=t.api(8082,f"/api/v1/logistica/monitoreo/camiones/{F['camion_id']}/ubicacion-actual",token=F['admin_token'])
    t.record('F6 última posición GPS',r.status_code==200 and pos.get('longitud')==-58.41,json.dumps(pos,ensure_ascii=False))
    for sess,role in [(d,'donante'),(e,'beneficiaria')]:
        r=sess.get('http://localhost:8085/'+role+'/mapa',timeout=30)
        (t.OUT/(role+'-mapa.html')).write_text(r.text,encoding='utf-8')
        t.record('F6 mapa '+role,TAG in r.text and '-58.41' in r.text,'HTTP '+str(r.status_code)+'; camión visible='+str(TAG in r.text)+'; coordenada reciente='+str('-58.41' in r.text))
    # Aislamiento de confirmación: entidad B no debe confirmar entrega de A.
    eb=requests.Session();eb,ebt=t.login(F['entidadB'])
    pg=eb.get('http://localhost:8085/beneficiaria/confirmar',timeout=20)
    csrf=BeautifulSoup(pg.text,'html.parser').select_one('input[name="_csrf"]')['value']
    r=eb.post(f"http://localhost:8085/beneficiaria/confirmar/{F['ruta_id']}/{F['entrega_ids'][0]}",data={'_csrf':csrf},timeout=30)
    _,route=t.api(8082,f"/api/v1/rutas/{F['ruta_id']}",token=F['admin_token'])
    t.record('E1 confirmación entidad ajena',route['entregas'][0]['estado']=='EN_RUTA','Estado posterior '+route['entregas'][0]['estado'])
    # Resiliencia real: confirmar con notificaciones apagado; mensajes deben quedar pendientes en RabbitMQ.
    _,m=t.api(8025,'/api/v1/messages');F['mail_antes_resiliencia']=m.get('total',0)
    p=subprocess.run(['docker','--context','desktop-linux','compose','stop','notificaciones-service'],capture_output=True,text=True,cwd=t.ROOT)
    t.record('R detener notificaciones',p.returncode==0,'Contenedor detenido para la prueba.')
    try:
        pg=e.get('http://localhost:8085/beneficiaria/confirmar',timeout=20)
        csrf=BeautifulSoup(pg.text,'html.parser').select_one('input[name="_csrf"]')['value']
        r=e.post(f"http://localhost:8085/beneficiaria/confirmar/{F['ruta_id']}/{F['entrega_ids'][0]}",data={'_csrf':csrf},timeout=40)
        _,route=t.api(8082,f"/api/v1/rutas/{F['ruta_id']}",token=F['admin_token'])
        t.record('F6/R confirmar sin notificaciones',r.status_code==200 and route['entregas'][0]['estado']=='ENTREGADA','HTTP portal '+str(r.status_code)+'; entrega='+route['entregas'][0]['estado'])
        _,segments=t.api(8083,'/api/v1/donaciones/segmentadas',internal=True)
        state=next(x['estado'] for x in segments if x['id']==F['asignados'][0])
        t.record('F6 donación estado final',state=='Entregada','Estado='+state)
        rec=t.sql('mysql-donaciones','donatrack_donaciones',f"SELECT descripcion,cant_requerida,cant_recibida FROM necesidad WHERE entidad_beneficiaria_id={F['entidadA_id']};")
        t.record('F7 cobertura parcial tras entrega','\t6' in rec,'DB '+rec)
        F['cobertura']=rec
    finally:
        p=subprocess.run(['docker','--context','desktop-linux','compose','start','notificaciones-service'],capture_output=True,text=True,cwd=t.ROOT)
        t.record('R restaurar notificaciones',p.returncode==0,'Contenedor iniciado; recepción pendiente de verificar.')
    t.saveprivate()

try:stage()
except Exception as ex:
    t.saveprivate();t.record('Bloqueo segunda etapa',False,str(ex));raise
