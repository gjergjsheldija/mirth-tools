FROM ubuntu:22.04

ENV PLANTUML_VERSION=1.2024.6
ENV DEBIAN_FRONTEND=noninteractive
ENV TZ=Europe/Berlin

RUN apt-get update && \
    apt-get install -y python3-pip openjdk-11-jre-headless graphviz wget && \
    pip install mkdocs \
    	mkdocs-material \
    	mkdocs-build-plantuml-plugin \
        mkdocs_protobuf \
    	mkdocs-render-swagger-plugin \
    	mkdocs-include-markdown-plugin \
        mkdocs-with-pdf

RUN wget    https://github.com/plantuml/plantuml/releases/download/v${PLANTUML_VERSION}/plantuml-${PLANTUML_VERSION}.jar -O /usr/lib/plantuml.jar

WORKDIR /docs

EXPOSE 8000

ENTRYPOINT ["mkdocs"]
CMD ["serve", "--dev-addr=0.0.0.0:8000"]