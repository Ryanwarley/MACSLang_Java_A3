@echo off
cd /d "%~dp0"
chcp 65001 >nul
where javac >nul 2>&1
if errorlevel 1 (
  echo Instale o JDK 21 e configure o PATH.
  pause
  exit /b 1
)
rem Compila o compilador uma unica vez.
if not exist out mkdir out
javac -encoding UTF-8 -d out src\Main.java src\Lexico.java src\Sintatico.java src\Semantico.java src\Gerador.java
if errorlevel 1 goto fim
:menu
rem Volta ao menu depois de cada programa, inclusive se houver erro.
echo.
echo ===== MACSLang =====
echo 1 - Fatorial
echo 2 - Calculadora
echo 3 - Tipos
echo 4 - Repeticao
echo 5 - Condicional
echo 0 - Sair
choice /c 123450 /n /m "Escolha uma opcao: "
if errorlevel 6 exit /b 0
if errorlevel 5 (set "exemplo=condicional" & goto executar)
if errorlevel 4 (set "exemplo=repeticao" & goto executar)
if errorlevel 3 (set "exemplo=tipos" & goto executar)
if errorlevel 2 (set "exemplo=calculadora" & goto executar)
if errorlevel 1 (set "exemplo=fatorial" & goto executar)
goto menu
:executar
rem Compila e executa o exemplo escolhido.
java -Dfile.encoding=UTF-8 -cp out Main "exemplos\%exemplo%.macs"
if errorlevel 1 goto menu
java -Dfile.encoding=UTF-8 -cp out Programa
goto menu
:fim
pause
