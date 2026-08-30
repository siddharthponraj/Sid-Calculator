@echo off
echo Creating Manifest...
echo Main-Class: com.calculator.Main > manifest.txt

echo Packaging into Sid-Calculator.jar...
jar cfm Sid-Calculator.jar manifest.txt -C bin .

if exist manifest.txt del manifest.txt
echo Done! Created Sid-Calculator.jar. You can double click Sid-Calculator.jar to run!
