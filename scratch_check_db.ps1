$connStr = "Server=localhost;Database=DB_Web_Viet;User ID=sa;Password=123;Encrypt=true;TrustServerCertificate=true;"
$conn = New-Object System.Data.SqlClient.SqlConnection($connStr)
try {
    $conn.Open()
    $cmd = $conn.CreateCommand()
    $cmd.CommandText = "SELECT TABLE_NAME FROM INFORMATION_SCHEMA.TABLES"
    $reader = $cmd.ExecuteReader()
    Write-Host "--- TABLES ---"
    while($reader.Read()) {
        Write-Host $reader.GetValue(0)
    }
    $reader.Close()

    Write-Host "`n--- USERS ---"
    $cmd.CommandText = "SELECT id, ten_dang_nhap, id_vai_tro, ho_ten FROM nguoi_dung"
    $reader = $cmd.ExecuteReader()
    while($reader.Read()) {
        Write-Host "ID: $($reader.GetValue(0)) | Username: $($reader.GetValue(1)) | RoleID: $($reader.GetValue(2)) | Name: $($reader.GetValue(3))"
    }
    $reader.Close()

    Write-Host "`n--- CHANNELS ---"
    $cmd.CommandText = "SELECT id, id_nguoi_dung, id_nhan_vien, trang_thai FROM kenh_chat"
    $reader = $cmd.ExecuteReader()
    while($reader.Read()) {
        Write-Host "ID: $($reader.GetValue(0)) | CustomerID: $($reader.GetValue(1)) | StaffID: $($reader.GetValue(2)) | Status: $($reader.GetValue(3))"
    }
    $reader.Close()

} catch {
    Write-Host "ERROR: $_" -ForegroundColor Red
} finally {
    $conn.Close()
}
