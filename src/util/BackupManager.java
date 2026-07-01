package util;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class BackupManager {
    public static void performBackup() {
        File dataDir = new File("data");
        if (!dataDir.exists()) return;

        File backupDir = new File("backups");
        if (!backupDir.exists()) backupDir.mkdir();

        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        File currentBackup = new File(backupDir, "backup_" + timestamp);
        currentBackup.mkdir();

        try {
            for (File file : dataDir.listFiles()) {
                Files.copy(file.toPath(), new File(currentBackup, file.getName()).toPath(), StandardCopyOption.REPLACE_EXISTING);
            }
            System.out.println("Backup realizado em: " + currentBackup.getAbsolutePath());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
