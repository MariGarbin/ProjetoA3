@echo off
echo Compilando o Sistema de Gestao de Projetos...
if not exist classes mkdir classes
javac -d classes -encoding UTF-8 -sourcepath src src\gestao\projetos\Main.java
if %errorlevel% == 0 (
    echo Compilacao concluida com sucesso!
) else (
    echo ERRO na compilacao. Verifique se o JDK esta instalado e no PATH.
)
pause
