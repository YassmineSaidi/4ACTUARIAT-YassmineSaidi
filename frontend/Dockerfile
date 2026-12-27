FROM nginx:alpine

RUN apk upgrade --no-cache

COPY dist/frontend/browser/ /usr/share/nginx/html/
COPY nginx.conf /etc/nginx/conf.d/default.conf

EXPOSE 80
