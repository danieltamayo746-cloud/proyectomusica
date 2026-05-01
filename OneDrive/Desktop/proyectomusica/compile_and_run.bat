@echo off
chcp 65001 >nul
REM Musiteca - Compilación y Ejecución

echo ================================================
echo    Musiteca - Gestion de Musica
echo ================================================
echo.

set ROOT=%CD%
set SRC=%ROOT%\src
set LIB=%ROOT%\lib
set CLASSPATH=%SRC%;%LIB%\jackson-annotations-2.18.1.jar;%LIB%\jackson-core-2.18.3.jar;%LIB%\jackson-databind-2.18.3.jar;%LIB%\jl1.0.jar

echo Compilando archivos Java...
echo.

if not exist "%SRC%\entidades\Cancion.java" (
    echo ERROR: No se encontraron los archivos fuente en %SRC%
    echo Asegurese de estar en la carpeta correcta del proyecto
    pause
    exit /b 1
)

javac -encoding UTF-8 -cp %CLASSPATH% ^
    %SRC%\entidades\Cancion.java ^
    %SRC%\entidades\Artista.java ^
    %SRC%\ReproductorAudio.java ^
    %SRC%\FrmMusiteca.java ^
    %SRC%\App.java

if errorlevel 1 (
    echo.
    echo ================================================
    echo    ERROR: La compilacion fallo
    echo ================================================
    echo.
    pause
    exit /b 1
)

echo.
echo ================================================
echo    Compilacion exitosa
echo ================================================
echo.
echo Ejecutando aplicacion...
echo.

java -cp %CLASSPATH% App

pause