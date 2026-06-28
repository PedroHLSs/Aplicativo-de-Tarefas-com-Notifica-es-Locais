@rem Gradle startup script for Windows.
@rem Para gerar o gradle-wrapper.jar, abra o projeto no Android Studio
@rem (ele cria automaticamente) ou rode:  gradle wrapper
@echo off
set DIRNAME=%~dp0
set CLASSPATH=%DIRNAME%gradle\wrapper\gradle-wrapper.jar
java -classpath "%CLASSPATH%" org.gradle.wrapper.GradleWrapperMain %*
