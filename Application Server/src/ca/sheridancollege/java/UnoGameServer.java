package ca.sheridancollege.java;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class UnoGameServer {

	public static void main(String[] args) throws IOException, InterruptedException {
		SpringApplication.run(UnoGameServer.class, args);
		
		Path appDir = Paths.get("").toAbsolutePath();
        File clientDir = appDir.resolve("./client").normalize().toFile();
        
        Path nodeModules = clientDir.toPath().resolve("node_modules");
        if (!Files.isDirectory(nodeModules)) {
        	if(runNpmCommand(clientDir, "install").waitFor() != 0) throw new IllegalStateException();
        }

        Process process = runNpmCommand(clientDir, "run", "dev");

        // Optional: stop project2 when the Java app exits
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            if (process.isAlive()) {
                process.descendants().forEach(ProcessHandle::destroy);
                process.destroy();
            }
        }));
	}
	
	private static Process runNpmCommand(File workingDir, String... args) throws IOException {
	    Objects.requireNonNull(workingDir, "workingDir must not be null");
	    if (!workingDir.isDirectory()) {
	        throw new IllegalArgumentException("Working directory does not exist: " + workingDir.getAbsolutePath());
	    }

	    boolean isWindows = System.getProperty("os.name").toLowerCase().contains("win");
	    List<String> command = new ArrayList<>();
	    if (isWindows) {
	        command.add("cmd.exe");
	        command.add("/c");
	    }
	    command.add("npm");
	    if (args != null) {
	        command.addAll(Arrays.asList(args));
	    }

	    ProcessBuilder pb = new ProcessBuilder(command);
	    pb.directory(workingDir);
	    pb.inheritIO();
	    return pb.start();
	}
	
	

}
