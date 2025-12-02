@echo off
setlocal enabledelayedexpansion

:: 设置类路径
set CLASSPATH=target\classes;target\dependency\*;.

:: 运行Java类
java -cp %CLASSPATH% com.example.CheckEmployeeTableStructure

:: 等待用户按任意键继续
pause