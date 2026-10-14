import flujos_pdf_prueba as t
import json,uuid,datetime,subprocess,requests
from bs4 import BeautifulSoup
t.F=json.loads(t.PRIVATE.read_text());t.PW=t.F['password'];t.TAG=t.F['tag']
F=t.F;t.RESULTS=json.loads((t.OUT/'resultados.json').read_text(encoding='utf-8'))
_,auth=t.api(8084,'/api/auth','POST',{'username':'admin','password':'admin'})
admin=auth['accessToken'];tag=t.TAG+'C'+datetime.datetime.now().strftime('%H%M%S')
rid,qid=uuid.uuid4(),uuid.uuid4()
# Autorizado expresamente por el usuario después del rechazo anterior.
# El permiso existente se asigna a un rol exclusivo de la nueva cuenta, sin ampliar roles ajenos.
t.sql('mysql-auth','donatrack_auth',f"INSERT INTO roles(id,nombre) SELECT UNHEX('{rid.hex}'),'CHOFER' WHERE NOT EXISTS (SELECT 1 FROM roles WHERE nombre='CHOFER'); INSERT INTO roles(id,nombre) VALUES(UNHEX('{qid.hex}'),'{tag}_INICIAR'); INSERT INTO roles_permisos(rol_id,permiso_id) SELECT UNHEX('{qid.hex}'),id FROM permisos WHERE nombre='INICIAR_RUTA';")
user=tag.lower()+'@donatrack.invalid'
r,b=t.api(8084,'/api/auth/users','POST',{'nombre':tag+' Chofer','username':user,'password':t.PW,'roles':['CHOFER',tag+'_INICIAR']},token=admin)
t.record('Actor chofer cuenta autorizada',r.status_code==201,'Cuenta temporal con CHOFER e INICIAR_RUTA; solo se amplía esta cuenta.')
_,login=t.api(8084,'/api/auth','POST',{'username':user,'password':t.PW});ct=login['accessToken']
cs=requests.Session();page=cs.get('http://localhost:8085/login',timeout=15);csrf=BeautifulSoup(page.text,'html.parser').select_one('input[name="_csrf"]')['value']
r=cs.post('http://localhost:8085/login',data={'username':user,'password':t.PW,'_csrf':csrf},timeout=20)
t.record('Actor chofer login frontend','/login' not in r.url,'API autentica, pero frontend termina en '+r.url)
bien={'descripcion':tag+' silla','cantidad':1,'fotoUrl':None,'fechaVencimiento':None,'estadoArticulo':'USADO','unidad':'UNIDAD','subCategoriaId':F['subcategorias']['Sillas'],'pesoKg':5,'volumenM3':1}
r,don=t.api(8083,'/api/v1/donaciones','POST',{'idDonante':F['donante_id'],'descripcion':tag+' lote chofer','bienesDonados':[bien]},token=admin)
if r.status_code!=201:raise RuntimeError('Donación fixture HTTP '+str(r.status_code))
_,allsegs=t.api(8083,'/api/v1/donaciones/segmentadas',internal=True);seg=next(x['id'] for x in allsegs if x['idDonacion']==don['id'])
r,_=t.api(8083,f"/api/v1/entidades-beneficiarias/{F['entidadA_id']}/donaciones-segmentadas/{seg}",'POST',token=admin)
if r.status_code!=200:raise RuntimeError('Asignación fixture HTTP '+str(r.status_code))
_,cam=t.api(8082,'/api/v1/camiones','POST',{'patente':tag,'capacidadVolumenM3':100,'alturaM':3,'capacidadCargaKg':3000},token=admin)
_,cho=t.api(8082,'/api/v1/choferes','POST',{'nombre':tag,'apellido':'Prueba','dni':tag,'telefono':'1111111111'},token=admin)
direccion={'calle':'Prueba','numero':'123','ciudad':'Buenos Aires','provincia':'Buenos Aires','latitud':-34.6,'longitud':-58.4}
entrega={'direccion':direccion,'entidadBeneficiaria':{'id':F['entidadA_id'],'razonSocial':t.TAG+' Entidad A','direccion':direccion},'donacion':{'id':don['id'],'descripcion':tag+' lote chofer'},'pesoKg':5,'volumenM3':1}
r,route=t.api(8082,'/api/v1/rutas','POST',{'descripcion':tag+' ruta actor','camionId':cam['id'],'choferId':cho['id'],'entregas':[entrega]},token=admin)
if r.status_code!=201:raise RuntimeError('Ruta fixture HTTP '+str(r.status_code))
eid=route['entregas'][0]['id']
# Fixture independiente: el endpoint público omite el vínculo segmentado, falla ya documentada.
js=f"db.entregas.updateOne({{_id:Long('{eid}')}},{{$set:{{idDonacionSegmentada:'{seg}'}}}});"
p=subprocess.run(['docker','--context','desktop-linux','compose','exec','-T','mongo-logistica','sh','-c','exec mongosh --quiet --username "$MONGO_INITDB_ROOT_USERNAME" --password "$MONGO_INITDB_ROOT_PASSWORD" --authenticationDatabase admin donatrack_logistica'],input=js+'\n',text=True,encoding='utf-8',errors='replace',capture_output=True,cwd=t.ROOT)
if p.returncode:raise RuntimeError('No se precargó vínculo de fixture')
r,_=t.api(8083,f'/api/v1/donaciones/segmentadas/{seg}/lista-para-entregar','PATCH',internal=True)
t.record('Actor chofer precondición lista',r.status_code==204,'Segmento '+str(seg)+' precargado y listo; ruta '+str(route['id']))
r,b=t.api(8082,f"/api/v1/rutas/{route['id']}",'PATCH',{'accion':'INICIAR'},token=ct)
t.record('Actor chofer inicia ruta API',r.status_code==200 and b.get('estado')=='EN_CURSO','HTTP '+str(r.status_code)+'; estado='+str(b.get('estado')))
_,sg=t.api(8083,'/api/v1/donaciones/segmentadas',internal=True);state=next(x['estado'] for x in sg if x['id']==seg)
t.record('Actor chofer donación en traslado',state.lower()=='en traslado','Estado='+state)
r,_=t.api(8082,'/api/v1/logistica/monitoreo/ubicaciones','POST',{'camionId':cam['id'],'latitud':-34.6,'longitud':-58.43,'velocidadKmh':25,'fechaHora':datetime.datetime.now().isoformat()},token=ct)
t.record('Actor chofer GPS API',r.status_code==201,'HTTP '+str(r.status_code))
F['chofer_autorizado']={'user':user,'token':ct,'tag':tag,'ruta':route['id'],'entrega':eid,'segmento':seg,'camion':cam['id']}
t.saveprivate()
print(json.dumps({'cuenta':user,'ruta':route['id'],'segmento':seg,'patente':tag}),flush=True)
