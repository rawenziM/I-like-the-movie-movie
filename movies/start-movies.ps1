#!/usr/bin/env pwsh

# Movies Application Launcher Script

Write-Host "Movies Application Launcher" -ForegroundColor Green
Write-Host "=========================" -ForegroundColor Green

# Çalışma dizinini ayarla
$MOVIES_DIR = "c:\Users\muham\Downloads\movies-case-study\movies"
Set-Location $MOVIES_DIR

# Port 9090'ı kullanan process'leri kontrol et ve kapat
Write-Host "Port 9090 kontrol ediliyor..." -ForegroundColor Yellow
$processes = netstat -ano | findstr :9090
if ($processes) {
    Write-Host "Port 9090 kullanımda. Process'ler kapatılıyor..." -ForegroundColor Red
    $pids = $processes | ForEach-Object { 
        if ($_ -match '\s+(\d+)$') { 
            $matches[1] 
        } 
    } | Sort-Object -Unique
    
    foreach ($pid1 in $pids) {
        try {
            taskkill /F /PID $pid1 2>$null
            Write-Host "Process $pid1 kapatıldı." -ForegroundColor Green
        } catch {
            Write-Host "Process $pid1 kapatılamadı." -ForegroundColor Red
        }
    }
    Start-Sleep -Seconds 2
}

Write-Host "Spring Boot uygulaması başlatılıyor..." -ForegroundColor Blue
Write-Host "Uygulamayı kapatmak için Ctrl+C kullanın." -ForegroundColor Yellow
Write-Host "Tarayıcıda http://localhost:9090 adresini açabilirsiniz." -ForegroundColor Cyan

# Spring Boot uygulamasını başlat
try {
    mvn spring-boot:run
} catch {
    Write-Host "Uygulama başlatılamadı!" -ForegroundColor Red
} finally {
    Write-Host "`nTemizlik yapılıyor..." -ForegroundColor Yellow
    # Çıkışta port'u tekrar kontrol et ve temizle
    $processes = netstat -ano | findstr :9090
    if ($processes) {
        $pids = $processes | ForEach-Object { 
            if ($_ -match '\s+(\d+)$') { 
                $matches[1] 
            } 
        } | Sort-Object -Unique

        foreach ($pid2   in $pids) {
            try {
                taskkill /F /PID $pid2 2>$null
                Write-Host "Process $pid2 temizlendi." -ForegroundColor Green
            } catch {
                # Sessizce devam et
            }
        }
    }
    Write-Host "Temizlik tamamlandı." -ForegroundColor Green
}
