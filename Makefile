.DEFAULT_GOAL := help

GRADLE := ./gradlew
COMPOSE := docker compose

.PHONY: help build test data run demo benchmark jmh site up down logs docker-build docker-sort clean

help: ## List the targets
	@grep -E '^[a-z-]+:.*## ' $(MAKEFILE_LIST) | awk -F':.*## ' '{printf "  make %-14s %s\n", $$1, $$2}'

build: ## Compile and test
	$(GRADLE) build

test: ## Run the tests
	$(GRADLE) test

data: ## Generate the input files
	mkdir -p input
	$(GRADLE) generate

run: ## Sort the files in input/ (make data first)
	$(GRADLE) run

demo: ## Serve the demo on http://localhost:8765
	$(GRADLE) demo

benchmark: ## Measure the sort and record the results
	$(GRADLE) benchmark
	python3 tools/figures.py

jmh: ## Run the JMH benchmarks (takes a few minutes)
	$(GRADLE) jmh

site: ## Build the static demo in build/site
	$(GRADLE) site

up: ## Start the demo in Docker on http://localhost:8765
	$(COMPOSE) up --build --detach --wait demo

down: ## Stop the Docker demo
	$(COMPOSE) down

logs: ## Show the logs of the Docker demo
	$(COMPOSE) logs --follow demo

docker-build: ## Build the image
	$(COMPOSE) build demo

docker-sort: ## Sort the files in input/ inside Docker (make data first)
	mkdir -p build/docker/input
	UID=$$(id -u) GID=$$(id -g) $(COMPOSE) run --build sort
	@echo "Result in build/docker/output.txt"

clean: ## Delete build output
	$(GRADLE) clean
