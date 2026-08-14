# syntax=docker/dockerfile:1
# Adapted from OpenIntegrationEngine/engine-docker's deploy/Dockerfile (alpine target, MPL-2.0)
ARG BASE_IMAGE_TAG=17.0.15_6-jre-alpine

FROM alpine:3.21.3 AS downloader

ARG OIE_RELEASE_URL=https://github.com/OpenIntegrationEngine/engine/releases/download/v4.6.0/oie_unix_4_6_0.tar.gz

WORKDIR /opt

RUN apk add --no-cache curl \
    && curl -fL -o engine.tar.gz "${OIE_RELEASE_URL}" \
    && tar xzf engine.tar.gz \
    && mv /opt/oie /opt/engine \
    && mkdir -p /opt/engine/appdata

WORKDIR /opt/engine
COPY --chmod=755 entrypoint.sh /opt/engine/entrypoint.sh

RUN rm -rf cli-lib manager-lib \
    && rm -f mirth-cli-launcher.jar oiecommand

FROM eclipse-temurin:$BASE_IMAGE_TAG

RUN apk add --no-cache bash unzip curl \
    && adduser -D -H -u 14285 engine engine

COPY --from=downloader --chown=14285:14285 /opt/engine /opt/engine

VOLUME /opt/engine/appdata

WORKDIR /opt/engine
EXPOSE 8080 8443
USER engine

ENTRYPOINT ["./entrypoint.sh"]
CMD ["./oieserver"]
