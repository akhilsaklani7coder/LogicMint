package engine;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.concurrent.TimeUnit;

public class CodeCompiler {
    private static final String TEMP_DIR = "temp";

    static {
        File dir = new File(TEMP_DIR);
        if (!dir.exists()) {
            dir.mkdir();
        }
    }

    public String compileCode(String sourceCode) {
        try {
            // Write to file
            Path sourceFile = Paths.get(TEMP_DIR, "Solution.java");
            Files.write(sourceFile, sourceCode.getBytes());

            // Compile
            ProcessBuilder pb = new ProcessBuilder("javac", sourceFile.toAbsolutePath().toString());
            pb.redirectErrorStream(true);
            Process process = pb.start();
            
            boolean finished = process.waitFor(5, TimeUnit.SECONDS);
            if (!finished) {
                process.destroyForcibly();
                return "Compilation Timeout";
            }

            if (process.exitValue() != 0) {
                BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
                StringBuilder errorOutput = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    errorOutput.append(line).append("\n");
                }
                return errorOutput.toString();
            }

            return null; // Null means success
        } catch (Exception e) {
            e.printStackTrace();
            return "Server Error during compilation: " + e.getMessage();
        }
    }

    public String executeCode(String input) {
        try {
            ProcessBuilder pb = new ProcessBuilder("java", "-cp", TEMP_DIR, "Solution");
            pb.redirectErrorStream(true);
            Process process = pb.start();

            // Provide input
            BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(process.getOutputStream()));
            writer.write(input);
            writer.flush();
            writer.close();

            // Read output
            StringBuilder output = new StringBuilder();
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));

            boolean finished = process.waitFor(5, TimeUnit.SECONDS);
            if (!finished) {
                process.destroyForcibly();
                return "Execution Timeout! (Infinite Loop Detection)";
            }

            String line;
            while ((line = reader.readLine()) != null) {
                output.append(line).append("\n");
            }
            return output.toString().trim();
        } catch (Exception e) {
            e.printStackTrace();
            return "Server Error during execution: " + e.getMessage();
        }
    }
}
