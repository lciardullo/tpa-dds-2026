"""Pruebas locales de los flujos del PDF. Solo crea fixtures con prefijo QAFLUJO.
Las credenciales y cookies quedan en TEMP, fuera del informe.
"""
import os, sys, json, uuid, subprocess, time, datetime
from pathlib import Path
sys.path.insert(0, str(Path(os.environ['TEMP'])/'donatrack-test-libs'))
import requests, bcrypt
from bs4 import BeautifulSoup

ROOT=Path(__file__).resolve().parents[1]
OUT=ROOT/'output'/'pruebas-flujos'
OUT.mkdir(parents=True,exist_ok=True)
PRIVATE=Path(os.environ['TEMP'])/'donatrack-fixtures-flujos.json'
ENV={}
for line in (ROOT/'.env').read_text(encoding='utf-8-sig').splitlines():
    if '=' in line and not line.lstrip().startswith('#'):
        k,v=line.split('=',1); ENV[k.strip()]=v.strip().strip('\"').strip("'")
RESULTS=[]
F={}
TAG='QAFLUJO'+datetime.datetime.now().strftime('%H%M%S')
PW='QaFlujos-'+uuid.uuid4().hex[:16]

def record(case,ok,detail):
    row={'caso':case,'resultado':'PASA' if ok else 'FALLA','detalle':detail}
    RESULTS.append(row)
    (OUT/'resultados.json').write_text(json.dumps(RESULTS,ensure_ascii=False,indent=2),encoding='utf-8')
    print(json.dumps(row,ensure_ascii=False),flush=True)

def sql(service,db,text):
    p=subprocess.run(['docker','--context','desktop-linux','compose','exec','-T',service,'sh','-c',
      'MYSQL_PWD="$MYSQL_ROOT_PASSWORD" mysql --default-character-set=utf8mb4 -uroot -N -B '+db],input=text,text=True,encoding='utf-8',errors='replace',capture_output=True,cwd=ROOT)
    if p.returncode: raise RuntimeError('SQL '+service+': '+p.stderr[:400])
    return p.stdout.strip()

def api(port,path,method='GET',data=None,token=None,internal=False):
    h={'X-API-Token':ENV['API_TOKEN']} if internal else ({'Authorization':'Bearer '+token} if token else {})
    r=requests.request(method,f'http://localhost:{port}'+path,json=data,headers=h,timeout=40)
    try: body=r.json()
    except Exception: body=r.text[:1200]
    return r,body

def login(username):
    r,b=api(8084,'/api/auth','POST',{'username':username,'password':PW})
    if r.status_code!=200: raise RuntimeError('Login '+username+' HTTP '+str(r.status_code))
    token=b.get('accessToken') or b.get('token')
    s=requests.Session(); p=s.get('http://localhost:8085/login',timeout=20)
    csrf=BeautifulSoup(p.text,'html.parser').select_one('input[name="_csrf"]')['value']
    r=s.post('http://localhost:8085/login',data={'username':username,'password':PW,'_csrf':csrf},timeout=30)
    record('Login '+username, r.status_code==200 and '/login' not in r.url, 'HTTP '+str(r.status_code)+' '+r.url)
    return s,token

def form(session,path,data):
    r=session.get('http://localhost:8085'+path,timeout=30)
    soup=BeautifulSoup(r.text,'html.parser'); node=soup.select_one('input[name="_csrf"]')
    if not node: raise RuntimeError('No hay CSRF en '+path+' HTTP '+str(r.status_code))
    pairs=list(data.items()) if isinstance(data,dict) else list(data)
    pairs.append(('_csrf',node['value']))
    return session.post('http://localhost:8085'+path,data=pairs,timeout=45)

def notice(r):
    soup=BeautifulSoup(r.text,'html.parser')
    nodes=soup.select('[role="alert"],.alert,.alert-error,.alert-success,.toast,.notice')
    return ' | '.join(n.get_text(' ',strip=True) for n in nodes)[:600]

def saveprivate():
    F.update(tag=TAG,password=PW)
    PRIVATE.write_text(json.dumps(F),encoding='utf-8')

def setup():
    uid=uuid.uuid4(); rid=uuid.uuid4(); admin=TAG.lower()+'-admin@donatrack.invalid'
    hashpw=bcrypt.hashpw(PW.encode(),bcrypt.gensalt()).decode()
    sql('mysql-auth','donatrack_auth',f"INSERT INTO roles(id,nombre) SELECT UNHEX('{rid.hex}'),'ADMIN' WHERE NOT EXISTS (SELECT 1 FROM roles WHERE nombre='ADMIN'); INSERT INTO usuarios(id,nombre,nombre_de_usuario,contrasenia) VALUES (UNHEX('{uid.hex}'),'{TAG} Admin','{admin}','{hashpw}'); INSERT INTO usuarios_roles(usuario_id,rol_id) SELECT UNHEX('{uid.hex}'),id FROM roles WHERE nombre='ADMIN';")
    F['admin']=admin; F['admin_id']=str(uid); saveprivate()
    a,at=login(admin); F['admin_token']=at
    for path in ['/admin/camiones','/admin/donaciones','/beneficiaria','/donante']:
        r=requests.get('http://localhost:8085'+path,allow_redirects=False,timeout=20)
        record('E1 anónimo '+path,r.status_code==302 and '/login' in r.headers.get('Location',''),str(r.status_code)+' '+r.headers.get('Location',''))
    for port,path in [(8083,'/api/v1/donaciones'),(8082,'/api/v1/camiones')]:
        r,b=api(port,path,'POST',{})
        record('E1 API sin token '+path,r.status_code==401,'HTTP '+str(r.status_code))
    r,b=api(8083,'/api/v1/categorias',internal=True)
    F['catalogo_preexistente']=len(b) if isinstance(b,list) else -1
    sub={}
    for name,estado,vence,items in [('Muebles '+TAG,True,False,['Sillas','Mesas']),('Alimentos '+TAG,False,True,['Fideos','Conservas'])]:
        r,c=api(8083,'/api/v1/categorias','POST',{'nombre':name,'requiereEstado':estado,'requiereFechaVencimiento':vence},internal=True)
        if r.status_code!=201: raise RuntimeError('Catálogo '+str(c))
        for item in items:
            r,b=api(8083,f"/api/v1/categorias/{c['id']}/subcategorias",'POST',{'nombre':item+' '+TAG},internal=True)
            sub[item]=b['id']
    F['subcategorias']=sub
    email=TAG.lower()+'-donante@donatrack.invalid'; F['donante']=email
    data={'tipoPersona':'fisica','nombre':TAG,'apellido':'Donante','dni':str(int(time.time())%100000000),'nacimiento':'1990-01-01','genero':'MASCULINO','calle':'Prueba','numero':'123','ciudad':'Buenos Aires','provincia':'Buenos Aires','email':email,'telefono':'','contactoPreferido':'EMAIL','password':PW,'passwordConfirmacion':PW}
    r=form(a,'/admin/donantes/registrar',data)
    record('Alta administrativa donante',r.status_code==200 and '/registrar' not in r.url,notice(r))
    r,people=api(8083,'/api/v1/donantes/personas',internal=True)
    matches=[p for p in people if p.get('nombre')==TAG]
    if not matches: raise RuntimeError('Perfil donante no creado')
    F['donante_id']=matches[0]['id']
    d,dt=login(email); F['donante_token']=dt
    for n in ['A','B']:
        e=TAG.lower()+'-entidad'+n.lower()+'@donatrack.invalid'; F['entidad'+n]=e
        r=form(a,'/admin/entidades/registrar',{'razonSocial':TAG+' Entidad '+n,'email':e,'telefono':'1111111111','calle':'Prueba','numero':'123','ciudad':'Buenos Aires','provincia':'Buenos Aires','password':PW,'passwordConfirmacion':PW})
        record('Alta administrativa entidad '+n,r.status_code==200 and '/registrar' not in r.url,notice(r))
    r,entities=api(8083,'/api/v1/entidades-beneficiarias',internal=True)
    for n in ['A','B']: F['entidad'+n+'_id']=next(e['id'] for e in entities if e['razonSocial']==TAG+' Entidad '+n)
    e,et=login(F['entidadA']); eb,ebt=login(F['entidadB'])
    F['entidadA_token']=et; F['entidadB_token']=ebt
    for path in ['/admin/camiones','/admin/donaciones']:
        r=d.get('http://localhost:8085'+path,timeout=20)
        record('E1 donante '+path,r.status_code==403,'HTTP '+str(r.status_code))
    r,b=api(8083,'/api/v1/asignaciones/donaciones-segmentadas/1/ranking','POST',{},token=dt)
    record('E1 donante matchmaking',r.status_code==403,'HTTP '+str(r.status_code))
    # Token vencido: el token real se firma con fecha expirada para probar el filtro, sin publicarlo.
    import base64,hmac,hashlib
    def enc(x):return base64.urlsafe_b64encode(json.dumps(x,separators=(',',':')).encode()).rstrip(b'=')
    msg=enc({'alg':'HS256','typ':'JWT'})+b'.'+enc({'sub':admin,'iss':'auth-service','type':'access','roles':['ADMIN'],'exp':int(time.time())-60})
    expired=(msg+b'.'+base64.urlsafe_b64encode(hmac.new(ENV['JWT_SECRET'].encode(),msg,hashlib.sha256).digest()).rstrip(b'=')).decode()
    r,b=api(8082,'/api/v1/camiones','POST',{},token=expired)
    record('E1 token vencido',r.status_code==401,'HTTP '+str(r.status_code))
    for tipo,key,qty,desc in [('extraordinaria','Sillas',30,'Sillas inundación'),('recurrente','Fideos',100,'Fideos semanales')]:
        r=form(e,'/beneficiaria/necesidades',{'tipo':tipo,'subCategoriaId':sub[key],'cantidad':qty,'descripcion':TAG+' '+desc,'frecuencia':'SEMANAL'})
        record('F2 necesidad '+tipo,r.status_code==200 and 'registrada' in r.text.lower(),notice(r))
    r=e.get('http://localhost:8085/beneficiaria/necesidades',timeout=20)
    (OUT/'necesidades.html').write_text(r.text,encoding='utf-8')
    record('F2 listado ambas necesidades',TAG+' Sillas inundación' in r.text and TAG+' Fideos semanales' in r.text,'Se encuentran ambas descripciones; cobertura requiere verificación adicional.')
    r=eb.get('http://localhost:8085/beneficiaria/necesidades',timeout=20)
    record('Aislamiento necesidades A/B',TAG+' Sillas inundación' not in r.text,'Entidad B '+('ve' if TAG+' Sillas inundación' in r.text else 'no ve')+' la necesidad de A')
    before=sql('mysql-donaciones','donatrack_donaciones',f"SELECT COUNT(*) FROM necesidad WHERE entidad_beneficiaria_id={F['entidadA_id']};")
    for qty,desc in [(-3,TAG+' negativa'),(3,'')]:
        r=form(e,'/beneficiaria/necesidades',{'tipo':'extraordinaria','subCategoriaId':sub['Sillas'],'cantidad':qty,'descripcion':desc})
        after=sql('mysql-donaciones','donatrack_donaciones',f"SELECT COUNT(*) FROM necesidad WHERE entidad_beneficiaria_id={F['entidadA_id']};")
        record('E2 necesidad inválida '+str(qty)+' '+('vacía' if not desc else ''),before==after and bool(notice(r)),notice(r)+'; cantidad DB '+after)
    formdata=[('idDonante',F['donante_id']),('descripcion',TAG+' lote variado')]
    for name,key,qty,state,exp,weight,vol in [('6 sillas usadas','Sillas',6,'USADO','',30,3),('1 mesa nueva','Mesas',1,'NUEVO','',10,1),('100 paquetes fideos','Fideos',100,'','2027-12-31',50,2),('50 conservas','Conservas',50,'','2027-06-30',25,1)]:
        formdata += [('bienDescripcion',TAG+' '+name),('subCategoriaId',sub[key]),('cantidad',qty),('unidad','UNIDAD'),('estado',state),('vencimiento',exp),('pesoKg',weight),('volumenM3',vol)]
    r=form(a,'/admin/donaciones/nueva',formdata)
    record('F3 recepción lote UI',r.status_code==200 and 'Donación registrada correctamente' in r.text,notice(r))
    r,donations=api(8083,'/api/v1/donaciones',internal=True)
    ds=[x for x in donations if x.get('descripcion')==TAG+' lote variado']
    if not ds: raise RuntimeError('No se guardó el lote')
    F['donacion_id']=ds[0]['id']
    r,segs=api(8083,'/api/v1/donaciones/segmentadas',internal=True)
    segs=[x for x in segs if x['idDonacion']==F['donacion_id']]; F['segmentos']=segs
    record('F3 segmentación persistida',len(segs)==4 and all(x['estado'].lower()=='en depósito' for x in segs),json.dumps([{'id':x['id'],'estado':x['estado'],'cantidad':x['bienDonado']['cantidad']} for x in segs],ensure_ascii=False))
    # El formulario no tiene guardado de foto: se deja el faltante explícito en el informe.
    r=a.get('http://localhost:8085/admin/donaciones/nueva',timeout=20)
    record('F3 foto en formulario',bool(BeautifulSoup(r.text,'html.parser').select('input[type="file"]')),'Inputs de archivos: '+str(len(BeautifulSoup(r.text,'html.parser').select('input[type="file"]'))))
    expireddata=[('idDonante',F['donante_id']),('descripcion',TAG+' vencida'),('bienDescripcion',TAG+' vencido'),('subCategoriaId',sub['Conservas']),('cantidad',1),('unidad','UNIDAD'),('estado',''),('vencimiento','2020-01-01'),('pesoKg',1),('volumenM3',1)]
    r=form(a,'/admin/donaciones/nueva',expireddata)
    r2,ds=api(8083,'/api/v1/donaciones',internal=True)
    exists=any(x.get('descripcion')==TAG+' vencida' for x in ds)
    record('E2 vencimiento pasado',not exists,notice(r)+'; persistida='+str(exists))
    F['asignados']=[]
    for seg in segs:
        if seg['bienDonado']['subCategoria']['id'] not in [sub['Sillas'],sub['Fideos']]:continue
        p=a.get('http://localhost:8085/admin/donaciones',timeout=20); csrf=BeautifulSoup(p.text,'html.parser').select_one('input[name="_csrf"]')['value']
        r=a.post(f"http://localhost:8085/admin/donaciones/segmentadas/{seg['id']}/ranking",data={'_csrf':csrf},timeout=45)
        try: ranking=r.json()
        except Exception:ranking={'error':r.text[:200]}
        (OUT/f"ranking-{seg['id']}.json").write_text(json.dumps(ranking,ensure_ascii=False,indent=2),encoding='utf-8')
        record('F4 ranking segmento '+str(seg['id']),r.status_code==200,'HTTP '+str(r.status_code)+'; '+json.dumps(ranking,ensure_ascii=False)[:900])
        r=a.post(f"http://localhost:8085/admin/donaciones/segmentadas/{seg['id']}/asignar",data={'_csrf':csrf,'entidadId':F['entidadA_id']},timeout=45)
        rr,allsegs=api(8083,'/api/v1/donaciones/segmentadas',internal=True)
        curr=next(x for x in allsegs if x['id']==seg['id'])
        ok=curr['estado'] in ['Asignada','Asignación realizada'] and curr['idEntidadBeneficiaria']==F['entidadA_id']
        record('F4 asignación persistida '+str(seg['id']),ok,notice(r)+'; estado='+curr['estado'])
        if ok:F['asignados'].append(seg['id'])
    r=a.post('http://localhost:8085/admin/donaciones/segmentadas/1/asignar',data={'entidadId':F['entidadA_id']},timeout=20)
    record('E1 POST sin CSRF',r.status_code==403,'HTTP '+str(r.status_code))
    F['cookies_admin']=a.cookies.get_dict();F['cookies_entidadA']=e.cookies.get_dict();F['cookies_donante']=d.cookies.get_dict(); saveprivate()
    time.sleep(3)
    r,m=api(8025,'/api/v1/messages')
    testmsgs=[x for x in m.get('messages',[]) if any(TAG.lower() in str(t).lower() for t in x.get('To',[]))]
    (OUT/'correos-resumen.json').write_text(json.dumps(testmsgs,ensure_ascii=False,indent=2),encoding='utf-8')
    record('F4 notificaciones recibidas',len(testmsgs)>=4,'Correos de prueba en Mailpit: '+str(len(testmsgs)))
    r,b=api(8081,'/metricas/'+F['donante_id'],internal=True);F['metricas']=b
    record('F8 métricas',r.status_code==200,'HTTP '+str(r.status_code)+' '+json.dumps(b,ensure_ascii=False)[:600])
    r,b=api(8081,'/misiones/'+F['donante_id'],internal=True);F['misiones']=b
    record('F8 misiones',r.status_code==200,'HTTP '+str(r.status_code)+' '+json.dumps(b,ensure_ascii=False)[:600])
    saveprivate()

if __name__=='__main__':
    try: setup()
    except Exception as ex:
        saveprivate(); record('Bloqueo de ejecución',False,str(ex)); raise
