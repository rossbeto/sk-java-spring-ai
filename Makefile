# sk-java-spring-ai: the skeleton contract (masterplan §4.1). `make help` lists the targets.
.DEFAULT_GOAL := help
.PHONY: chat-live help setup fmt lint typecheck test test-int mutation config-check run up down docker-build smoke ci

# Java 25: found on this machine (Gradle cache, SDKMAN, /usr/lib/jvm) or downloaded into .tools/.
JAVA_HOME := $(shell scripts/find-jdk.sh 25)
export JAVA_HOME
BUILD := ./mvnw -B -ntp
IMAGE ?= sk-java-spring-ai:local
VERSION ?= $(shell git rev-parse --short HEAD 2>/dev/null || echo dev)

help: ## List targets
	@grep -E '^[a-z-]+:.*## ' $(MAKEFILE_LIST) | awk -F':.*## ' '{printf "  %-14s %s\n", $$1, $$2}'

setup: ## Resolve dependencies and plugins
	$(BUILD) -q validate

fmt: ## Format the code (Spotless, google-java-format)
	$(BUILD) -q spotless:apply

lint: ## Spotless check + Checkstyle
	$(BUILD) -q spotless:check checkstyle:check

typecheck: ## Compile with Error Prone + NullAway
	$(BUILD) -q compile

test: ## Unit, slice, Modulith and architecture tests + coverage gate (80 %); *IT tests are skipped here
	$(BUILD) verify -DskipITs

test-int: ## The Testcontainers test (*IT, real Postgres; needs Docker), time-boxed
	timeout 600 $(BUILD) test-compile failsafe:integration-test failsafe:verify

mutation: ## PIT mutation testing on the domain (threshold 80 %)
	$(BUILD) test-compile org.pitest:pitest-maven:mutationCoverage

config-check: ## Validate the profiles application-{local,ci,stg,prod}.yml (parity, secrets, prod rules)
	uv run --quiet --with pyyaml python scripts/config_check.py

run: ## Run on the host (profile local); needs `make up` for Postgres
	SPRING_PROFILES_ACTIVE=local $(BUILD) spring-boot:run

up: ## Start the compose stack (app + Postgres) on 127.0.0.1
	VERSION=$(VERSION) docker compose up -d --build --wait

down: ## Stop the compose stack and remove its volumes
	docker compose down -v --remove-orphans

docker-build: ## Build the image ($(IMAGE), labelled with the git SHA)
	docker build --build-arg VERSION=$(VERSION) -t $(IMAGE) .

smoke: ## Start the built image (ephemeral ports, own compose project): readiness
	./scripts/smoke.sh $(IMAGE)

chat-live: ## (spends tokens) One real chat call against `make run`: needs ANTHROPIC_API_KEY
	curl -fsS -X POST http://127.0.0.1:12400/api/v1/chat -H 'Content-Type: application/json' -d '{"message": "How much is shipping 2 kg to FI?"}'
ci: setup lint test test-int config-check docker-build smoke ## Everything the PR pipeline runs
