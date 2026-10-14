import urllib.request,urllib.error,json,base64,os
from pathlib import Path
req=urllib.request.Request('http://localhost:8084/api/auth',data=json.dumps({'username':'admin','password':'admin'}).encode(),headers={'Content-Type':'application/json'})
try:
    r=urllib.request.urlopen(req,timeout=10)
    b=json.load(r)
    p=b['accessToken'].split('.')[1]
    c=json.loads(base64.urlsafe_b64decode(p+'='*(-len(p)%4)))
    print(json.dumps({'http':r.status,'roles':c.get('roles'),'permisos':c.get('permisos')}))
    (Path(os.environ['TEMP'])/'donatrack-admin-existente.json').write_text(json.dumps(b))
except urllib.error.HTTPError as e:
    print('Login admin/admin HTTP',e.code)
