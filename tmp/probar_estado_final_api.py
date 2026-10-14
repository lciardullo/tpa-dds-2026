import json,os,urllib.request,urllib.error,datetime
from pathlib import Path
root=Path(__file__).resolve().parents[1]
fixture=json.loads((Path(os.environ['TEMP'])/'donatrack-fixtures-flujos.json').read_text())
env={}
for line in (root/'.env').read_text(encoding='utf-8-sig').splitlines():
    if '=' in line and not line.lstrip().startswith('#'):
        k,v=line.split('=',1);env[k.strip()]=v.strip().strip('"').strip("'")
def api(port,path,method='GET',data=None,token=None,internal=False):
    headers={'Content-Type':'application/json'}
    if internal:headers['X-API-Token']=env['API_TOKEN']
    if token:headers['Authorization']='Bearer '+token
    req=urllib.request.Request(f'http://localhost:{port}'+path,method=method,
        data=None if data is None else json.dumps(data).encode(),headers=headers)
    try:r=urllib.request.urlopen(req,timeout=15)
    except urllib.error.HTTPError as e:r=e
    raw=r.read().decode()
    return r.code,json.loads(raw) if raw else None
_,auth=api(8084,'/api/auth','POST',{'username':'admin','password':'admin'})
token=auth['accessToken']
tag='QAESTADOFINAL'+datetime.datetime.now().strftime('%H%M%S')
bien={'descripcion':tag+' silla','cantidad':1,'fotoUrl':None,'fechaVencimiento':None,
    'estadoArticulo':'USADO','unidad':'UNIDAD','subCategoriaId':fixture['subcategorias']['Sillas'],'pesoKg':5,'volumenM3':1}
code,segments=api(8083,'/api/v1/donaciones','POST',{'idDonante':fixture['donante_id'],'descripcion':tag,'bienesDonados':[bien]},token=token)
assert code==201,(code,segments)
sid=segments[0]['id']
code,_=api(8083,f'/api/v1/asignaciones/donaciones-segmentadas/{sid}/ranking','POST',token=token)
assert code==200,code
code,_=api(8083,f"/api/v1/entidades-beneficiarias/{fixture['entidadA_id']}/donaciones-segmentadas/{sid}",'POST',token=token)
assert code==200,code
for action in ['lista-para-entregar','en-traslado','entregada']:
    code,body=api(8083,f'/api/v1/donaciones/segmentadas/{sid}/{action}','PATCH',internal=True)
    assert code==204,(action,code,body)
results=[]
for action in ['lista-para-entregar','en-traslado','en-deposito','entrega-fallida','replanificar','entregada']:
    code,body=api(8083,f'/api/v1/donaciones/segmentadas/{sid}/{action}','PATCH',internal=True)
    _,segments=api(8083,'/api/v1/donaciones/segmentadas',internal=True)
    state=next(s['estado'] for s in segments if s['id']==sid)
    row={'accion':action,'http':code,'mensaje':body,'estadoPosterior':state}
    results.append(row);print(json.dumps(row,ensure_ascii=False),flush=True)
    assert code==409 and state=='Entregada',(action,code,state)
(root/'output/pruebas-flujos/estado-final-api.json').write_text(json.dumps({'segmento':sid,'fixture':tag,'resultados':results},ensure_ascii=False,indent=2),encoding='utf-8')
