#!/usr/bin/env pwsh

# Movies Application Launcher Script using Docker Compose

Write-Host "Movies Application Launcher (Docker Compose)" -ForegroundColor Green
Write-Host "============================================" -ForegroundColor Green

# Set working directory to the script's location
$ScriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path
Set-Location $ScriptDir

# Stop any running containers and remove them to ensure a clean start
Write-Host "Önceki Docker container'ları durduruluyor ve kaldırılıyor..." -ForegroundColor Yellow
docker-compose down

# Start the application and database using Docker Compose
Write-Host "Docker Compose ile uygulama ve veritabanı başlatılıyor..." -ForegroundColor Blue
Write-Host "Yeni imajlar oluşturulacak (build) ve container'lar başlatılacak."
Write-Host "Uygulamayı kapatmak için bu terminalde Ctrl+C kullanabilirsiniz."

# Build and run the services
docker-compose up --build
