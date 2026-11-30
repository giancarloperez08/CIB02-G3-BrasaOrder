/* ---------- Generar el respaldo ---------- */
BACKUP DATABASE BD_BrasaOrder
TO DISK = N'D:\Almacenamiento\UNI\26-2\ING_SOFTWARE\Proyecto\BrasaOrder\db-backup\BD_BrasaOrder.bak'
WITH INIT, FORMAT, COMPRESSION, STATS = 10,
     NAME = N'BD_BrasaOrder - respaldo completo';
GO