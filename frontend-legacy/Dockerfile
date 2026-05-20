# No build step — the AngularJS app is plain static files served by nginx.
FROM nginx:1.27-alpine
COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY index.html styles.css app.js /usr/share/nginx/html/
COPY app/ /usr/share/nginx/html/app/
COPY views/ /usr/share/nginx/html/views/
COPY vendor/ /usr/share/nginx/html/vendor/
EXPOSE 80
