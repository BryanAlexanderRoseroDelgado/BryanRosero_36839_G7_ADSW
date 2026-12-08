JAVAC    := $(shell command -v javac 2>/dev/null || echo /snap/android-studio/254/jbr/bin/javac)
JAVA_GUI := $(shell [ -x /snap/android-studio/254/jbr/bin/java ] && echo /snap/android-studio/254/jbr/bin/java || command -v java)
JAVA     := $(shell command -v java 2>/dev/null || echo /snap/android-studio/254/jbr/bin/java)
SRCS     := $(shell find src -name "*.java")
TESTS    := test/PruebasTresPatrones.java

.PHONY: all compile test run run-consola clean

all: compile

compile:
	@mkdir -p bin
	$(JAVAC) --release 21 -encoding UTF-8 -d bin $(SRCS)

test: compile
	@mkdir -p bin-test
	$(JAVAC) --release 21 -encoding UTF-8 -cp bin -d bin-test $(TESTS)
	$(JAVA) -Djava.awt.headless=true -cp bin:bin-test PruebasTresPatrones

run: compile
	$(JAVA_GUI) -cp bin app.Main

run-consola: compile
	$(JAVA) -cp bin app.Main --consola

clean:
	rm -rf bin bin-test

