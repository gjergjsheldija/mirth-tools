-include .env
export

UID ?= $(shell id -u)
GID ?= $(shell id -g)

GIT_TAG ?= $(shell git describe --abbrev=0 --tags 2>/dev/null || git rev-parse HEAD)

IMAGE_NAME = ${DOCKER_REGISTRY}/${APPLICATION_NAME}

help:
	@echo "\e[32m Usage make [target] "
	@echo
	@echo "\e[1m targets:"
	@egrep '^(.+)\:\ ##\ (.+)' ${MAKEFILE_LIST} | column -t -c 2 -s ':#'

build: ## Build the container
	docker compose build
.PHONY: build

start: ## Start the tests
	docker compose -p ${APPLICATION_NAME} up -d --remove-orphans engine
.PHONY: start

run-tests: ## Run the unit tests
	@UID=$(UID) GID=$(GID) docker compose -p ${APPLICATION_NAME} up -d --remove-orphans tests
.PHONY: run-tests

clean: ## Clean everything
	docker compose -p ${APPLICATION_NAME} down -v --remove-orphans --rmi all
	docker compose -p ${APPLICATION_NAME} rm -v  -f -s
.PHONY: clean

pull-images: ## Pull all images
	docker compose -p ${APPLICATION_NAME} pull --include-deps
.PHONY: pull-images

watch-logs: ## Open a tail on all the logs
	docker compose -p ${APPLICATION_NAME} logs -f -t
.PHONY: watch-logs

push-image: ## Push image to the internal docker registry
	docker build -t ${IMAGE_NAME}:${GIT_TAG} .
	docker push ${IMAGE_NAME}:${GIT_TAG}
.PHONY: push-image

stop: ## Stop running containers
	docker compose -p ${APPLICATION_NAME} stop
.PHONY: stop

docs-generate: ## Generate the docs
	docker compose run -u $(UID) --rm docs-generate
.PHONY: docs-generate

docs-serve: ## Serve the docs
	CURRENT_UID=$(UID):$(GID) docker compose up --remove-orphans docs-serve
	rm -rf ./docs/diagrams/out
.PHONY: docs-serve

.DEFAULT_GOAL := help