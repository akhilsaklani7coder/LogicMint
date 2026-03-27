@echo off
echo Compiling the backend...
if not exist out mkdir out
javac -d out src\model\*.java src\data\*.java src\engine\*.java src\server\*.java src\Main.java

echo Starting the AI Code Practice Platform Server...
java -cp out Main
pause
