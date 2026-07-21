$dir = "E:\DATN_SU26\datnSu26_trienKhai\anhGiayTheoThuongHieu"
Get-ChildItem -Path $dir -Recurse -File | Group-Object Directory | ForEach-Object {
    $relative = $_.Name.Replace("E:\DATN_SU26\datnSu26_trienKhai\", "")
    Write-Host "$relative -> $($_.Count) files"
    $files = $_.Group | Select-Object -First 3 -ExpandProperty Name
    Write-Host "   Files: $($files -join ', ')"
}
