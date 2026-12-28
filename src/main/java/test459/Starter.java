package test459;

import com.intellij.openapi.application.ApplicationInfo;
import com.intellij.openapi.application.ApplicationStarter;
import com.intellij.openapi.extensions.ExtensionPointName;
import com.intellij.openapi.project.DumbService;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.project.ProjectManager;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.List;

/** Runs the checks in a headless IDE: {@code idea test459 <project>}, with the system properties which test.sh sets. It uses no LSP4J class. */
public class Starter implements ApplicationStarter {

    private static final ExtensionPointName<Probe> PROBES = ExtensionPointName.create("test459.probe");

    @Override
    public int getRequiredModality() {
        return NOT_IN_EDT;
    }

    @Override
    public void main(List<String> args) {
        int exitCode = 1;
        try {
            log("IDE " + ApplicationInfo.getInstance().getBuild());
            Project project = ProjectManager.getInstance().loadAndOpenProject(args.get(1));
            // The native client starts its servers only after the indexing
            DumbService.getInstance(project).waitForSmartMode();
            List<Probe> probes = PROBES.getExtensionList();
            for (Probe probe : probes) {
                probe.run(project, Starter::step);
            }
            int expected = Integer.getInteger("test459.clients");
            log(probes.size() == expected ? "done" : "INCOMPLETE: " + probes.size() + " of " + expected + " clients were loaded");
            exitCode = probes.size() == expected ? 0 : 1;
        } catch (Throwable e) {
            log("ERROR " + e);
        }
        Runtime.getRuntime().halt(exitCode);
    }

    private static void step(String name, Probe.Step step) {
        try {
            log("ok    " + name + ": " + step.run());
        } catch (Throwable e) {
            // The stack trace goes to the output of the IDE
            e.printStackTrace();
            Throwable cause = e;
            while (cause.getCause() != null) {
                cause = cause.getCause();
            }
            log("FAIL  " + name + ": " + cause.getClass().getSimpleName() + ": " + cause.getMessage());
        }
    }

    private static void log(String line) {
        try {
            Files.writeString(Path.of(System.getProperty("test459.result")), line + "\n",
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
