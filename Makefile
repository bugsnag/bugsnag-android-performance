.PHONY: check install test-fixture example-app bump

check:
	@./gradlew --continue license detekt lint ktlintCheck test
	@cd features/fixtures/mazeracer && ./gradlew ktlintCheck detekt

install:
	@./gradlew -PVERSION_NAME=9.9.9 clean publishToMavenLocal

test-fixture: install
	@cd features/fixtures/mazeracer && ./gradlew assembleRelease -x check
	@cp features/fixtures/mazeracer/app/build/outputs/apk/release/app-release.apk build/test-fixture.apk

benchmark-fixture: install
	@cd features/fixtures/benchmarks && ./gradlew assembleRelease -x check
	@cp features/fixtures/benchmarks/app/build/outputs/apk/release/app-release.apk build/benchmark-fixture.apk

example-app:
	@./gradlew -PskipSigning assembleRelease publishToMavenLocal -x check
	# Build example app
	@cd ./examples/performance-example/ && ./gradlew clean assembleRelease

bump:
ifneq ($(shell git diff --staged),)
	@git diff --staged
	@$(error You have uncommitted changes. Push or discard them to continue)
endif
	@./scripts/bump-version.sh $(VERSION)
