SHELL := cmd.exe

SOURCES := $(wildcard *.java audio/*.java levels/*.java textures/*.java cutscene/*.java loadout_select/*.java enemy/*.java)

.PHONY: compile resources run jar runtime build clean

compile:
	if not exist bin mkdir bin
	javac -d bin $(SOURCES)

resources:
	if not exist bin mkdir bin
	if not exist bin\audio mkdir bin\audio
	if not exist bin\textures mkdir bin\textures
	copy /Y audio\*.mid bin\audio
	copy /Y textures\border.png bin\textures
	copy /Y icon16.png bin

run: compile resources
	java -cp bin main

jar: compile resources
	if not exist build mkdir build
	jar cfe build/test.jar main -C bin .

runtime:
	if exist runtime rmdir /s /q runtime
	jlink --add-modules java.base,java.desktop,java.management --strip-debug --no-header-files --no-man-pages --compress=2 --output runtime

build: jar runtime
	if exist release\Haxan rmdir /s /q release\Haxan
	if not exist release mkdir release
	jpackage --input build --name Haxan --main-jar test.jar --main-class main --type app-image --runtime-image runtime --dest release --icon haxan.ico
	
clean:
	if exist bin rmdir /s /q bin
	if exist build rmdir /s /q build
	if exist release rmdir /s /q release
	if exist runtime rmdir /s /q runtime