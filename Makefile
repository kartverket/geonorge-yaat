.PHONY: dev backend backend-clean test test-r frontend install fmt fmt-backend lint-backend seed

run:
	cd app && ./gradlew run

clean:
	cd app && ./gradlew clean run

test:
	cd app && ./gradlew test

test-r:
	cd app && ./gradlew test --rerun

fmt:
	cd app && ./gradlew ktlintFormat

lint:
	cd app && ./gradlew ktlintCheck

flint:
	cd app && ./gradlew ktlintFormat &&  ./gradlew ktlintCheck

seed:
	./scripts/seed.sh
