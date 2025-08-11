// ShellExecutor.java
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.Date;

public class ShellExecutor {

    public static void main(String[] args) {
        if (args.length == 0) {
            System.out.println("用法: java -jar ShellExecutor.jar [shell文件名]");
            return;
        }

        String shellFileName = args[0];
        String shellFilePath = "./" + shellFileName; // 假设shell文件在当前目录下

        // 获取当前日期并格式化为 YYYY/MM/DD
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy/MM/dd");
        String currentDate = dateFormat.format(new Date());

        try {
            // 读取shell文件内容
            String shellContent = new String(Files.readAllBytes(Paths.get(shellFilePath)));

            // 替换DATE关键字
            String processedShellContent = shellContent.replace("DATE", currentDate);

            // 执行shell命令
            System.out.println("正在执行命令: \n" + processedShellContent);
            
            // 对于Windows系统，使用cmd /c执行命令
            // 对于Linux/macOS系统，使用bash -c执行命令
            ProcessBuilder processBuilder;
            if (System.getProperty("os.name").toLowerCase().contains("win")) {
                processBuilder = new ProcessBuilder("cmd.exe", "/c", processedShellContent);
            } else {
                processBuilder = new ProcessBuilder("bash", "-c", processedShellContent);
            }
            
            Process process = processBuilder.start();

            // 获取命令执行的输出
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            String line;
            while ((line = reader.readLine()) != null) {
                System.out.println(line);
            }

            // 获取命令执行的错误输出
            BufferedReader errorReader = new BufferedReader(new InputStreamReader(process.getErrorStream()));
            while ((line = errorReader.readLine()) != null) {
                System.err.println(line);
            }

            int exitCode = process.waitFor();
            System.out.println("\n命令执行完毕，退出码: " + exitCode);

        } catch (IOException e) {
            System.err.println("读取或执行shell文件时发生错误: " + e.getMessage());
            e.printStackTrace();
        } catch (InterruptedException e) {
            System.err.println("命令执行被中断: " + e.getMessage());
            e.printStackTrace();
        }
    }
}