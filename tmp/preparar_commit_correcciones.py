"""Construye un patch de index con solo las correcciones solicitadas, preservando el worktree."""
import subprocess,difflib,re
from pathlib import Path
root=Path(__file__).resolve().parents[1]
def git(*args):
    return subprocess.check_output(['git',*args],cwd=root).decode('utf-8')
def current(path):return (root/path).read_text(encoding='utf-8').replace('\r\n','\n')
paths=[
 'donantes-service/src/main/java/ar/edu/utn/frba/domain/estadoDonaciones/EstadoDonacion.java',
 'donantes-service/src/main/java/ar/edu/utn/frba/domain/estadoDonaciones/Entregada.java',
 'donantes-service/src/main/java/ar/edu/utn/frba/domain/estadoDonaciones/Vencida.java',
 'donantes-service/src/test/java/ar/edu/utn/frba/ddsi/donaTrack/controller/DonacionValidacionControllerTest.java',
 'logistica-service/src/main/java/ar/edu/utn/frba/service/planificacion/MaterializacionRutasPlanificadasService.java',
 'logistica-service/src/main/java/ar/edu/utn/frba/service/planificacion/ProcesamientoResultadoPlanificacionService.java',
 'logistica-service/src/test/java/ar/edu/utn/frba/service/planificacion/MaterializacionRutasPlanificadasServiceTest.java',
 'logistica-service/src/test/java/ar/edu/utn/frba/service/planificacion/ProcesamientoResultadoPlanificacionServiceTest.java',
 'donantes-service/src/main/java/ar/edu/utn/frba/domain/donacion/DonacionSegmentada.java',
 'donantes-service/src/test/java/ar/edu/utn/frba/ddsi/donaTrack/service/DonacionServiceImpTest.java',
 'donantes-service/src/test/java/ar/edu/utn/frba/ddsi/donaTrack/integration/PersistenciaDonacionesIntegrationTest.java',
]
patch=[]
for path in paths:
    before=git('show','HEAD:'+path).replace('\r\n','\n')
    after=current(path)
    if path.endswith('/DonacionSegmentada.java'):
        after,n=re.subn(r'    public void validarNoVencida\(\) \{.*?\n    \}\n\n','',after,flags=re.S)
        assert n==1
    if path.endswith('/DonacionServiceImpTest.java'):
        start=after.index('    @Test\n    void listadoSegmentadoConservaIdEstadoYEntidadDuranteTraslado()')
        end=after.index('    @Test\n    void deberiaMarcarDonacionComoEnDeposito()',start)
        after=after[:start]+after[end:]
    if path.endswith('/PersistenciaDonacionesIntegrationTest.java'):
        start=after.index('    @Test\n    void rankingRealAsignacionYRecargaMantienenLaEntidadYElEstado()')
        end=after.index('    @Test\n    void persisteUnaDonacionConSuDonanteBienYCategoria()',start)
        after=after[:start]+after[end:]
    patch.extend(difflib.unified_diff(before.splitlines(True),after.splitlines(True),fromfile='a/'+path,tofile='b/'+path))
path='donantes-service/src/main/java/ar/edu/utn/frba/controller/DonacionErroresHandler.java'
patch.append('diff --git a/'+path+' b/'+path+'\nnew file mode 100644\n')
patch.extend(difflib.unified_diff([],current(path).splitlines(True),fromfile='/dev/null',tofile='b/'+path))
(root/'tmp/commit-correcciones.patch').write_text(''.join(patch),encoding='utf-8',newline='\n')
print('Patch preparado:',len(paths)+1,'archivos; no incluye código previo del frontend ni evidencias locales.')
