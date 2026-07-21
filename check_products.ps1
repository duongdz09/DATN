$connStr = "Server=localhost;Database=DB_Web_Viet;User ID=sa;Password=123;Encrypt=true;TrustServerCertificate=true;"
$conn = New-Object System.Data.SqlClient.SqlConnection($connStr)
try {
    $conn.Open()
    $cmd = $conn.CreateCommand()
    $cmd.CommandText = "SELECT sp.id, sp.ten_san_pham, th.ten_thuong_hieu FROM san_pham sp JOIN thuong_hieu th ON sp.id_thuong_hieu = th.id ORDER BY sp.id"
    $reader = $cmd.ExecuteReader()
    Write-Host "--- PRODUCTS ---"
    while($reader.Read()) {
        Write-Host "ID: $($reader.GetValue(0)) | Name: $($reader.GetValue(1)) | Brand: $($reader.GetValue(2))"
    }
    $reader.Close()
} catch {
    Write-Host "ERROR: $_" -ForegroundColor Red
} finally {
    $conn.Close()
}
