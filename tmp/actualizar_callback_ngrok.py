import json,urllib.request,urllib.error,hashlib,hmac
from pathlib import Path
env={}
for line in Path('.env').read_text(encoding='utf-8-sig').splitlines():
    if '=' in line and not line.lstrip().startswith('#'):
        k,v=line.split('=',1);env[k.strip()]=v.strip().strip('"').strip("'")
def call(url,method='GET',data=None,headers=None):
    r=urllib.request.Request(url,data=None if data is None else json.dumps(data,separators=(',',':')).encode(),method=method,headers=headers or {})
    try:
        with urllib.request.urlopen(r,timeout=20) as s:return s.status,s.read().decode()
    except urllib.error.HTTPError as e:return e.code,e.read().decode()
code,raw=call('http://127.0.0.1:4040/api/tunnels')
base=next(x['public_url'] for x in json.loads(raw)['tunnels'] if x['public_url'].startswith('https://') and '8082' in x['config']['addr'])
callback=base+'/api/v1/logistica/planificador/callback'
url='https://api-ddsi-route-generator.dds.apps.disilab.ar/api/v1/groups/me'
headers={'Authorization':'Bearer '+env['ROUTE_GENERATOR_API_KEY'],'Content-Type':'application/json'}
before_code,before=call(url,headers=headers)
patch_code,response=call(url,'PATCH',{'callbackUrl':callback},headers)
read_code,after=call(url,headers=headers)
try:
    saved=json.loads(after if read_code==200 else response)
    # Exponer solo el campo solicitado; la respuesta del grupo puede incluir secretos.
    value=saved.get('callbackUrl') or saved.get('data',{}).get('callbackUrl')
except Exception:value=None
print(json.dumps({'ngrok':base,'callback':callback,'lecturaAntes':before_code,'actualizacion':patch_code,'lecturaDespues':read_code,'callbackGuardado':value,'camposRespuesta':list(saved) if isinstance(saved,dict) else []},ensure_ascii=False))
Path('output/pruebas-flujos/ngrok-callback.json').write_text(json.dumps({'ngrok':base,'callback':callback,'patchHttp':patch_code,'readHttp':read_code,'callbackGuardado':value},ensure_ascii=False,indent=2),encoding='utf-8')
if patch_code not in [200,204] or value!=callback:
    raise RuntimeError('No se confirmó la actualización de callback')
# La colección Postman debe conservar la URL obtenida, sin tocar secretos.
p=Path('postman/donatrack-completo.postman_collection.json')
collection=json.loads(p.read_text(encoding='utf-8-sig'))
old=next(v['value'] for v in collection['variable'] if v['key']=='routeGeneratorCallbackUrl')
if old!=callback:
    content=p.read_text(encoding='utf-8-sig').replace(old,callback)
    p.write_text(content,encoding='utf-8')
probe={'event_id':'QAFLUJO-ngrok-probe','event_type':'routing.probe','request_id':'QAFLUJO-ngrok-probe','timestamp':'2026-10-14T00:00:00Z'}
raw=json.dumps(probe,separators=(',',':')).encode()
sig='sha256='+hmac.new(env['ROUTE_GENERATOR_CLIENT_SECRET'].encode(),raw,hashlib.sha256).hexdigest()
invalid_code,_=call(callback,'POST',probe,{'Content-Type':'application/json','ngrok-skip-browser-warning':'true'})
signed_code,_=call(callback,'POST',probe,{'Content-Type':'application/json','ngrok-skip-browser-warning':'true','X-Signature':sig})
print(json.dumps({'sinFirma':invalid_code,'conFirma':signed_code}))
p=Path('output/pruebas-flujos/ngrok-callback.json')
evidence=json.loads(p.read_text(encoding='utf-8'));evidence.update(sinFirmaHttp=invalid_code,conFirmaHttp=signed_code,verificationSource='PATCH response callbackUrl')
p.write_text(json.dumps(evidence,ensure_ascii=False,indent=2),encoding='utf-8')
if invalid_code!=401 or signed_code!=200:raise RuntimeError('Falló la comprobación pública de callback')
