@echo off
if exist "target\faunacare360-app.jar" (
    java -jar target\faunacare360-app.jar
) else (
    java -jar target\faunacare360.jar
)
