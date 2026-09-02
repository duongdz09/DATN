IF NOT EXISTS (
    SELECT 1 
    FROM sys.columns 
    WHERE object_id = OBJECT_ID(N'dbo.hoa_don') AND name = N'phi_ship'
)
BEGIN
    ALTER TABLE dbo.hoa_don ADD phi_ship DECIMAL(18, 2) NULL;
END
