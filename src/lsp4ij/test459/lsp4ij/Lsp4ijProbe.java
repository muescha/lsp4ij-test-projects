package test459.lsp4ij;

import com.intellij.openapi.project.Project;
import com.redhat.devtools.lsp4ij.LanguageServerFactory;
import com.redhat.devtools.lsp4ij.LanguageServerManager;
import com.redhat.devtools.lsp4ij.client.features.LSPClientFeatures;
import com.redhat.devtools.lsp4ij.client.features.LSPDiagnosticFeature;
import com.redhat.devtools.lsp4ij.server.ProcessStreamConnectionProvider;
import com.redhat.devtools.lsp4ij.server.StreamConnectionProvider;
import org.eclipse.lsp4j.Diagnostic;
import org.eclipse.lsp4j.InitializeParams;
import test459.Probe;

import java.util.List;

/** LSP4IJ. */
public class Lsp4ijProbe implements Probe {

    private static final String SERVER_ID = "test459";

    private static volatile boolean initializeParamsCalled;

    @Override
    public void run(Project project, Report report) {
        report.step("LSP4IJ, server start", () -> startServer(project));
        report.step("LSP4IJ, getTooltip(Diagnostic)", Lsp4ijProbe::callTooltip);
        report.step("LSP4IJ, Diagnostic is from", () -> Diagnostic.class.getClassLoader().toString());
    }

    private static String startServer(Project project) throws Throwable {
        LanguageServerManager manager = LanguageServerManager.getInstance(project);
        manager.start(SERVER_ID, new LanguageServerManager.StartOptions().setForceStart(true));
        String status = null;
        for (int i = 0; i < 100; i++) {
            status = String.valueOf(manager.getServerStatus(SERVER_ID));
            if ("started".equals(status) && initializeParamsCalled) {
                return status;
            }
            Thread.sleep(200);
        }
        throw new IllegalStateException("the server is " + status);
    }

    /** Calls the overridden method as LSP4IJ does: with a Diagnostic of LSP4IJ. */
    private static String callTooltip() throws Throwable {
        Class<?> diagnosticClass = LSPDiagnosticFeature.class.getClassLoader().loadClass("org.eclipse.lsp4j.Diagnostic");
        Object diagnostic = diagnosticClass.getConstructor().newInstance();
        diagnosticClass.getMethod("setSource", String.class).invoke(diagnostic, "test459");
        return (String) LSPDiagnosticFeature.class.getMethod("getTooltip", diagnosticClass)
                .invoke(new DiagnosticFeature(), diagnostic);
    }

    public static class Factory implements LanguageServerFactory {

        @Override
        public StreamConnectionProvider createConnectionProvider(Project project) {
            return new ProcessStreamConnectionProvider(List.of("python3", System.getProperty("test459.server"))) {
            };
        }

        @Override
        public LSPClientFeatures createClientFeatures() {
            return new ClientFeatures().setDiagnosticFeature(new DiagnosticFeature());
        }
    }

    private static class ClientFeatures extends LSPClientFeatures {
        @Override
        public void initializeParams(InitializeParams params) {
            super.initializeParams(params);
            initializeParamsCalled = true;
        }
    }

    public static class DiagnosticFeature extends LSPDiagnosticFeature {
        @Override
        public String getTooltip(Diagnostic diagnostic) {
            return "called, the source is " + diagnostic.getSource();
        }
    }
}
