JAVAC ?= javac
JAVA ?= java
MAIN := $(shell find src/main/java -name '*.java')
TEST := $(shell find src/test/java -name '*.java')

.PHONY: build lint test run clean
build:
	mkdir -p build/classes
	$(JAVAC) --release 17 -d build/classes $(MAIN)

lint:
	mkdir -p build/lint
	$(JAVAC) --release 17 -Xlint:all -Werror -d build/lint $(MAIN) $(TEST)

test: build
	mkdir -p build/test
	$(JAVAC) --release 17 -cp build/classes -d build/test $(TEST)
	$(JAVA) -cp build/classes:build/test student.StudentSystemTest

run: build
	$(JAVA) -cp build/classes student.Main

clean:
	rm -rf build
