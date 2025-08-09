import java.io.*;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

public class GameSaver {

    public static void openZip(String zipPath, String destDir) {
        File zipFile = new File(zipPath);
        if (!zipFile.exists()) {
            System.err.println("Файл архива не найден: " + zipPath);
            return;
        }

        try (FileInputStream fis = new FileInputStream(zipPath);
             ZipInputStream zis = new ZipInputStream(fis)) {

            ZipEntry entry;
            while ((entry = zis.getNextEntry()) != null) {
                System.out.println("Найден в архиве: " + entry.getName());

                String filePath = destDir + File.separator + entry.getName();
                File newFile = new File(filePath);

                if (entry.isDirectory()) {
                    newFile.mkdirs();
                } else {
                    newFile.getParentFile().mkdirs();
                    try (FileOutputStream fos = new FileOutputStream(newFile)) {
                        byte[] buffer = new byte[1024];
                        int len;
                        while ((len = zis.read(buffer)) > 0) {
                            fos.write(buffer, 0, len);
                        }
                    }
                    System.out.println("Распакован файл: " + entry.getName());
                }
                zis.closeEntry();
            }
            System.out.println("Архив успешно распакован в: " + destDir);

        } catch (IOException e) {
            System.err.println("Ошибка при распаковке архива: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static GameProgress openProgress(String filePath) {
        File file = new File(filePath);
        if (!file.exists()) {
            System.err.println("Файл сохранения не найден: " + filePath);
            return null;
        }

        try (FileInputStream fis = new FileInputStream(filePath);
             ObjectInputStream ois = new ObjectInputStream(fis)) {

            Object obj = ois.readObject();
            if (obj instanceof GameProgress) {
                return (GameProgress) obj;
            } else {
                System.err.println("Объект в файле не является типом GameProgress.");
                return null;
            }

        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Ошибка при чтении файла сохранения: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    public static void createTestZip() {
        String zipPath = "D:/Games/savegames/zip.zip";
        File dir = new File("D:/Games/savegames");
        dir.mkdirs();

        try (ZipOutputStream zos = new ZipOutputStream(new FileOutputStream(zipPath))) {

            GameProgress testSave = new GameProgress(100, 5, 3, 1234.5);

            zos.putNextEntry(new ZipEntry("save2.dat"));

            try (ByteArrayOutputStream bos = new ByteArrayOutputStream();
                 ObjectOutputStream oos = new ObjectOutputStream(bos)) {
                oos.writeObject(testSave);
                byte[] data = bos.toByteArray();
                zos.write(data);
            }

            zos.closeEntry();
            System.out.println("Тестовый архив создан: " + zipPath);

        } catch (IOException e) {
            System.err.println("Ошибка при создании тестового архива: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {

        String zipPath = "D:/Games/savegames/zip.zip";
        String saveDir = "D:/Games/savegames";
        String saveFilePath = "D:/Games/savegames/save2.dat";

        File zipFile = new File(zipPath);
        if (!zipFile.exists()) {
            System.out.println("Архив не найден. Создаём тестовый архив...");
            createTestZip();
        }

        openZip(zipPath, saveDir);

        File saveFile = new File(saveFilePath);
        if (!saveFile.exists()) {
            System.err.println("Файл сохранения не был распакован: " + saveFilePath);
            System.err.println("Проверь, что архив содержит файл с именем 'save2.dat'.");
            return;
        }

        GameProgress progress = openProgress(saveFilePath);

        if (progress != null) {
            System.out.println("\nСостояние сохранённой игры:");
            System.out.println(progress);
        } else {
            System.out.println("Не удалось загрузить сохранение.");
        }
    }
}

class GameProgress implements Serializable {
    private static final long serialVersionUID = 1L;

    private int health;
    private int weapons;
    private int level;
    private double score;

    public GameProgress(int health, int weapons, int level, double score) {
        this.health = health;
        this.weapons = weapons;
        this.level = level;
        this.score = score;
    }

    @Override
    public String toString() {
        return "GameProgress{" +
                "health=" + health +
                ", weapons=" + weapons +
                ", level=" + level +
                ", score=" + score +
                '}';
    }
}