FROM postgres:16-alpine

COPY seed.sql /docker-entrypoint-initdb.d/01-seed.sql

ENV POSTGRES_DB=ecloset
ENV POSTGRES_USER=postgres
ENV POSTGRES_PASSWORD=sueno