FROM python:3.13-alpine
WORKDIR /app
COPY infra/observabilidad/docker-state/exporter.py /app/exporter.py
ENV PYTHONDONTWRITEBYTECODE=1 PYTHONUNBUFFERED=1
EXPOSE 9105
CMD ["python", "/app/exporter.py"]

