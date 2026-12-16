param([string]$BaseUrl = "http://localhost:8080")

$ErrorActionPreference = "Stop"
Set-Location (Join-Path $PSScriptRoot "..")

if (-not (Test-Path .env)) {
    Copy-Item .env.example .env
    (Get-Content .env) -replace "ganti-di-lokal", "demo-sementara" | Set-Content .env
}

Write-Host "Menjalankan PostgreSQL dan API..."
docker compose up --build -d

$siap = $false
for ($try = 1; $try -le 30; $try++) {
    try {
        Invoke-RestMethod "$BaseUrl/v3/api-docs" -TimeoutSec 2 | Out-Null
        $siap = $true
        break
    } catch {
        Start-Sleep -Seconds 2
    }
}
if (-not $siap) {
    throw "API tidak siap dalam waktu tunggu"
}

$kodeAset = "R-DEMO-16"
$aset = Invoke-RestMethod -Method Post "$BaseUrl/api/aset" -ContentType "application/json" -Body (@{
    jenis = "RUANG"
    kode = $kodeAset
    nama = "Ruang Demo Minggu 16"
    kapasitas = 30
} | ConvertTo-Json)

$mulai = (Get-Date).AddHours(-2).ToString("yyyy-MM-dd'T'HH:mm:ss")
$selesai = (Get-Date).AddHours(-1).ToString("yyyy-MM-dd'T'HH:mm:ss")
$peminjaman = Invoke-RestMethod -Method Post "$BaseUrl/api/peminjaman" -ContentType "application/json" -Body (@{
    peminjamId = "P-DEMO-16"
    peminjamNama = "Peminjam Demo"
    asetKode = $kodeAset
    mulai = $mulai
    selesai = $selesai
} | ConvertTo-Json)

$id = $peminjaman.id
$disetujui = Invoke-RestMethod -Method Post "$BaseUrl/api/peminjaman/$id/setujui"
$dipinjam = Invoke-RestMethod -Method Post "$BaseUrl/api/peminjaman/$id/pinjam"
$terlambat = Invoke-RestMethod -Method Post "$BaseUrl/api/peminjaman/$id/terlambat"
$kembali = Invoke-RestMethod -Method Post "$BaseUrl/api/peminjaman/$id/kembalikan?hariTerlambat=2"

[ordered]@{
    aset = $aset
    diajukan = $peminjaman
    disetujui = $disetujui
    dipinjam = $dipinjam
    terlambat = $terlambat
    dikembalikan = $kembali
} | ConvertTo-Json -Depth 8
