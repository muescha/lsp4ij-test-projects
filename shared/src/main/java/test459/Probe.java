package test459;

import com.intellij.openapi.project.Project;

/** The check of one LSP client. Each client has its own implementation. */
public interface Probe {

    void run(Project project, Report report);

    interface Report {
        void step(String name, Step step);
    }

    interface Step {
        String run() throws Throwable;
    }
}
