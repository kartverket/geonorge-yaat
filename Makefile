.PHONY: dev backend backend-clean test test-r frontend install fmt fmt-backend lint-backend

run:
	./gradlew run

clean:
	./gradlew clean run

test:
	./gradlew test

test-r:
	./gradlew test --rerun

fmt:
	./gradlew ktlintFormat

lint:
	./gradlew ktlintCheck

flint:
	./gradlew ktlintFormat &&  ./gradlew ktlintCheck