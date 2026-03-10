package com.example.webapp.service;

import org.springframework.stereotype.Service;
import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

@Service
public class JarExecutorService {

    private static final String JAR_FILE_NAME = "HSN-Excel-Generator-FAT.jar";
    private static final String JAVA_EXECUTABLE = "java"; 
    private static final String INTERMEDIATE_FILE_NAME = "HSN_Summary.xlsx"; 

    public String executeJar(File inputFile, File outputFile) {
        
        String rootPath = System.getProperty("user.dir");
        Path jarPathObj = Paths.get(rootPath, JAR_FILE_NAME);

        if (!Files.exists(jarPathObj)) {
            jarPathObj = Paths.get(rootPath, "src", "main", "resources", "static", JAR_FILE_NAME);
        }

        String jarPath = jarPathObj.toString();
        
        if (!Files.exists(jarPathObj)) {
            return "Error: JAR file not found at " + jarPath + ". Check if " + JAR_FILE_NAME + " exists.";
        }
        
        File summaryFile = new File(rootPath + File.separator + INTERMEDIATE_FILE_NAME);
        
        // যদি পূর্ববর্তী রান থেকে কোনো ফাইল থাকে, তবে তা মুছে দিন (ডুপ্লিকেট এড়াতে)
        if (outputFile.exists()) outputFile.delete();

        // ইন্টারমিডিয়েট ফাইলটিকে মুছবেন না, যাতে আপনি দেখতে পান
        // if (summaryFile.exists()) summaryFile.delete(); // <-- এই লাইনটি কমেন্ট আউট করা হয়েছে
        
        List<String> command = new ArrayList<>();
        command.add(JAVA_EXECUTABLE);
        command.add("-jar");
        command.add(jarPath);
        
        command.add(inputFile.getAbsolutePath());         
        command.add(summaryFile.getAbsolutePath());       
        command.add(outputFile.getAbsolutePath());        

        try {
            ProcessBuilder builder = new ProcessBuilder(command);
            Process process = builder.start();

            // Error এবং Output Stream রিড করার লজিক 
            new Thread(() -> { 
                try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getErrorStream()))) {
                    String line;
                    while ((line = reader.readLine()) != null) { System.err.println("JAR STDERR: " + line); }
                } catch (IOException e) { /* ignored */ }
            }).start();
            
            new Thread(() -> { 
                try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                    String line;
                    while ((line = reader.readLine()) != null) { System.out.println("JAR STDOUT: " + line); }
                } catch (IOException e) { /* ignored */ }
            }).start();

            int exitCode = process.waitFor(); 
            
            System.out.println("--------------------------");
            System.out.println("JAR Process finished with exit code: " + exitCode);
            
            // ফাইল লক এড়াতে একটি ছোট বিলম্ব
            try {
                Thread.sleep(50); 
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
            }
            
            if (exitCode == 0) {
                return "Success";
            } else {
                return "Error: JAR execution failed with exit code " + exitCode + ". Check console logs for JAR STDOUT/STDERR.";
            }

        } catch (IOException e) {
            System.err.println("IOException during JAR execution. Details: " + e.getMessage());
            return "Error: System I/O error during JAR execution. Check if 'java' command is accessible.";
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return "Error: JAR execution was interrupted.";
        }
    }
}