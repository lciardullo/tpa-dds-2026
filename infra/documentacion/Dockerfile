FROM squidfunk/mkdocs-material:9.7.7 AS builder
WORKDIR /docs
COPY mkdocs.yml ./mkdocs.yml
COPY documentacion/ ./documentacion/
COPY infra/documentacion/source_links.py ./infra/documentacion/source_links.py
RUN mkdocs build --strict

FROM nginx:stable-alpine
COPY infra/documentacion/nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=builder /docs/site/ /usr/share/nginx/html/
EXPOSE 80
