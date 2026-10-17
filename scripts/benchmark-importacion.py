"""Mide el flujo HTTP real. Usar únicamente con servicios y bases de prueba aislados."""
import argparse
import csv
import http.cookiejar
import io
import json
import os
import re
import time
import urllib.error
import urllib.parse
import urllib.request


class SinRedirect(urllib.request.HTTPRedirectHandler):
    def redirect_request(self, *args, **kwargs):
        return None


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--base", default="http://127.0.0.1:18085")
    parser.add_argument("--auth", default="http://127.0.0.1:18084")
    parser.add_argument("--filas", type=int, default=10000)
    parser.add_argument("--prefijo", default="rendimiento")
    parser.add_argument("--documento-inicial", type=int, default=90000000)
    parser.add_argument("--resultado", required=True)
    args = parser.parse_args()
    opener = urllib.request.build_opener(urllib.request.HTTPCookieProcessor(http.cookiejar.CookieJar()), SinRedirect())

    def pedir(path, data=None, tipo=None, csrf=None):
        headers = {}
        if tipo:
            headers["Content-Type"] = tipo
        if csrf:
            headers["X-CSRF-TOKEN"] = csrf
        request = urllib.request.Request(args.base + path, data=data, headers=headers)
        try:
            return opener.open(request, timeout=120).read()
        except urllib.error.HTTPError as error:
            if error.code in (302, 303):
                return b""
            raise RuntimeError(f"HTTP {error.code} en {path}") from None

    def token(html):
        return re.search(r'name="_csrf"\s+value="([^"]+)"', html).group(1)

    csrf = token(pedir("/login").decode())
    login = urllib.parse.urlencode({"username": os.environ.get("BENCH_USER", "benchmark@example.invalid"),
                                    "password": os.environ.get("BENCH_PASSWORD", "BenchmarkSoloLocal2026!"), "_csrf": csrf}).encode()
    pedir("/login", login, "application/x-www-form-urlencoded")
    csrf = token(pedir("/admin/importar-csv").decode())
    contenido = io.StringIO()
    writer = csv.writer(contenido)
    writer.writerow(["TipoPersona", "TipoDoc", "Documento", "Nombre/Razón Social", "Email", "Teléfono"])
    for i in range(args.filas):
        writer.writerow(["HUMANA", "DNI", str(args.documento_inicial + i), f"Persona Prueba {i}", f"{args.prefijo}{i}@example.invalid", ""])
    boundary = "DonatrackBenchmarkCsv"
    cuerpo = (f'--{boundary}\r\nContent-Disposition: form-data; name="archivo"; filename="prueba.csv"\r\nContent-Type: text/csv\r\n\r\n'.encode()
              + contenido.getvalue().encode() + f"\r\n--{boundary}--\r\n".encode())
    inicio = time.perf_counter()
    estado = json.loads(pedir("/admin/importar-csv", cuerpo, f"multipart/form-data; boundary={boundary}", csrf))
    lotes = []
    while not estado["finalizada"]:
        antes = time.perf_counter()
        estado = json.loads(pedir(f'/admin/importar-csv/{estado["id"]}/continuar', b"", csrf=csrf))
        lotes.append(round(time.perf_counter() - antes, 3))
        if estado.get("pausa"):
            raise RuntimeError(f'Importación pausada: {estado["pausa"]}')
        if estado["procesadas"] % 1000 == 0 or estado["finalizada"]:
            print(f'{estado["procesadas"]}/{estado["total"]}: {time.perf_counter()-inicio:.1f} s; errores={estado["fallidas"]}', flush=True)
    segundos = time.perf_counter() - inicio
    credenciales = list(csv.DictReader(io.StringIO(pedir(f'/admin/importar-csv/{estado["id"]}/credenciales').decode("utf-8-sig"))))
    if len(credenciales) != estado["cuentasCreadas"]:
        raise RuntimeError("La descarga de credenciales no coincide con las cuentas confirmadas.")
    if credenciales:
        request = urllib.request.Request(args.auth + "/api/auth", data=json.dumps({"username": credenciales[0]["Email"], "password": credenciales[0]["Password"]}).encode(), headers={"Content-Type": "application/json"})
        with urllib.request.urlopen(request, timeout=15) as response:
            assert response.status == 200, "La cuenta importada no puede iniciar sesión."
    resultado = {"filas": args.filas, "prefijo_prueba": args.prefijo, "documento_inicial": args.documento_inicial,
                 "segundos": round(segundos, 3), "filas_por_segundo": round(args.filas/segundos, 2),
                 "creados": estado["creados"], "actualizados": estado["actualizados"], "cuentas_nuevas": estado["cuentasCreadas"],
                 "errores": estado["fallidas"], "lotes_segundos": lotes, "login_verificado": bool(credenciales)}
    with open(args.resultado, "w", encoding="utf-8") as salida:
        json.dump(resultado, salida, indent=2)
    print(json.dumps({k: v for k, v in resultado.items() if k != "lotes_segundos"}), flush=True)
    if estado["fallidas"] or segundos >= 240:
        raise SystemExit(1)


if __name__ == "__main__":
    main()
