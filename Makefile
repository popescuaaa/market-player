MVN  ?= mvn

.PHONY: run
.DEFAULT_GOAL := run

build:
	$(MVN) -q clean package

run: build
	$(MVN) -q exec:java
