# ===================================================
# recreate_db.ps1 - Xóa và tạo lại DB_Web_Viet
# Chạy: powershell -ExecutionPolicy Bypass -File .\recreate_db.ps1
# ===================================================

$server   = "localhost"
$dbName   = "DB_Web_Viet"
$userId   = "sa"
$password = "123"

$connStr = "Server=$server;Database=master;User ID=$userId;Password=$password;Encrypt=true;TrustServerCertificate=true;Connection Timeout=60;"

$connection = New-Object System.Data.SqlClient.SqlConnection($connStr)

try {
    $connection.Open()
    Write-Host "Connected to SQL Server successfully." -ForegroundColor Green

    $command = $connection.CreateCommand()
    $command.CommandTimeout = 120  # 2 phút timeout cho mỗi lệnh

    # Bước 1: Kill all existing connections to the target DB
    Write-Host "Killing all existing connections to '$dbName'..." -ForegroundColor Yellow
    $command.CommandText = @"
IF EXISTS (SELECT name FROM sys.databases WHERE name = N'$dbName')
BEGIN
    -- Kill all connections
    DECLARE @kill varchar(8000) = '';
    SELECT @kill = @kill + 'KILL ' + CONVERT(varchar(5), session_id) + ';'
    FROM sys.dm_exec_sessions
    WHERE database_id = DB_ID(N'$dbName');
    EXEC(@kill);
END
"@
    $command.ExecuteNonQuery() | Out-Null

    Start-Sleep -Seconds 2

    # Bước 2: Drop database nếu tồn tại
    Write-Host "Dropping database '$dbName' if exists..." -ForegroundColor Yellow
    $command.CommandText = @"
IF EXISTS (SELECT name FROM sys.databases WHERE name = N'$dbName')
BEGIN
    ALTER DATABASE [$dbName] SET SINGLE_USER WITH ROLLBACK IMMEDIATE;
    DROP DATABASE [$dbName];
END
"@
    $command.ExecuteNonQuery() | Out-Null

    # Bước 3: Tạo lại database mới
    Write-Host "Creating fresh database '$dbName'..." -ForegroundColor Yellow
    $command.CommandText = "CREATE DATABASE [$dbName];"
    $command.ExecuteNonQuery() | Out-Null

    Write-Host ""
    Write-Host "====================================================" -ForegroundColor Cyan
    Write-Host " SUCCESS: Database '$dbName' recreated successfully!" -ForegroundColor Green
    Write-Host " -> Restart Spring Boot backend to seed fresh data." -ForegroundColor Cyan
    Write-Host "====================================================" -ForegroundColor Cyan

} catch {
    Write-Host ""
    Write-Host "ERROR: $($_.Exception.Message)" -ForegroundColor Red
    Write-Host ""
    Write-Host "Troubleshooting tips:" -ForegroundColor Yellow
    Write-Host "  1. Stop Spring Boot backend truoc (tranh ket noi con mo)" -ForegroundColor Yellow
    Write-Host "  2. Kiem tra SQL Server dang chay: services.msc -> SQL Server" -ForegroundColor Yellow
    Write-Host "  3. Kiem tra sa/password trong script" -ForegroundColor Yellow
} finally {
    if ($connection.State -eq [System.Data.ConnectionState]::Open) {
        $connection.Close()
    }
}
