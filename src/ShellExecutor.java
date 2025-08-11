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
            
            ProcessBuilder processBuilder;
            String osName = System.getProperty("os.name").toLowerCase();

            if (osName.contains("win")) {
                // 对于Windows系统，直接执行命令。
                // 注意：Windows下统计CPU和内存使用较为复杂，通常需要借助PowerShell或外部工具。
                // 建议在shell脚本内部添加资源监控命令，或使用Windows性能监视器。
                processBuilder = new ProcessBuilder("cmd.exe", "/c", processedShellContent);
            } else {
                // 对于Linux/macOS系统，使用time -v命令来获取详细的资源使用报告
                // time -v 命令的输出会包含CPU时间、内存使用等信息，但它会将这些信息输出到stderr
                processBuilder = new ProcessBuilder("bash", "-c", "time -v " + processedShellContent);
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
            System.exit(exitCode); // 设置Java程序的退出码与shell脚本一致

        } catch (IOException e) {
            System.err.println("读取或执行shell文件时发生错误: " + e.getMessage());
            e.printStackTrace();
            System.exit(1); // 发生IO错误时，以非零退出码退出
        } catch (InterruptedException e) {
            System.err.println("命令执行被中断: " + e.getMessage());
            e.printStackTrace();
            System.exit(1); // 命令被中断时，以非零退出码退出
        } catch (Exception e) {
            System.err.println("发生未知错误: " + e.getMessage());
            e.printStackTrace();
            System.exit(1); // 捕获其他所有异常
        }
    }
}