@echo off
rem Запуск транслятора: при необходимости собирает проект, затем запускает jar.
rem Пример: run.bat -o out.xml < examples\display.cfg
set "ROOT=%~dp0"
set "JAR=%ROOT%target\config-translator.jar"

if not exist "%JAR%" call mvn -q -f "%ROOT%pom.xml" -DskipTests package 1>&2

java -jar "%JAR%" %*
exit /b %ERRORLEVEL%
