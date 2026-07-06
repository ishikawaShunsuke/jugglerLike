@echo off
cd /d "%~dp0"
java -cp "bin;lib/sqlite-jdbc-3.45.0.0.jar;lib/slf4j-api-2.0.9.jar" JugglerLike.JugglerLike
pause
