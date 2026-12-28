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

    private static volatile Throwable startError;

    @Override
    public void run(Project project, Report report) {
        report.step("LSP4IJ, server start", () -> startServer(project));
        report.step("LSP4IJ, getTooltip(Diagnostic)", Lsp4ijProbe::callTooltip);
        report.step("LSP4IJ, Diagnostic is from", Lsp4ijProbe::diagnosticLoader);
    }

    private static String startServer(Project project) throws Throwable {
        LanguageServerManager manager = LanguageServerManager.getInstance(project);
        manager.start(SERVER_ID, new LanguageServerManager.StartOptions().setForceStart(true));
        String status = null;
        for (int i = 0; i < 100; i++) {
            status = String.valueOf(manager.getServerStatus(SERVER_ID));
            if (startError != null) {
                throw startError;
            }
            if ("started".equals(status) && initializeParamsCalled) {
                return status;
            }
            Thread.sleep(200);
        }
        throw new IllegalStateException("the server is " + status + ", see idea.log");
    }

    /** Calls the overridden method as LSP4IJ does: with a Diagnostic of LSP4IJ. */
    private static String callTooltip() throws Throwable {
        Class<?> diagnosticClass = LSPDiagnosticFeature.class.getClassLoader().loadClass("org.eclipse.lsp4j.Diagnostic");
        Object diagnostic = diagnosticClass.getConstructor().newInstance();
        diagnosticClass.getMethod("setSource", String.class).invoke(diagnostic, "test459");
        String tooltip = (String) LSPDiagnosticFeature.class.getMethod("getTooltip", diagnosticClass)
                .invoke(new DiagnosticFeature(), diagnostic);
        if (!"called, the source is test459".equals(tooltip)) {
            throw new IllegalStateException("the overridden method was not called, the tooltip is " + tooltip);
        }
        return tooltip;
    }

    /** This class and the client must use the same Diagnostic. */
    private static String diagnosticLoader() throws Throwable {
        Class<?> ofClient = LSPDiagnosticFeature.class.getClassLoader().loadClass("org.eclipse.lsp4j.Diagnostic");
        if (ofClient != Diagnostic.class) {
            throw new IllegalStateException(Diagnostic.class.getClassLoader() + ", but the one of the client is from " + ofClient.getClassLoader());
        }
        return Diagnostic.class.getClassLoader().toString();
    }

    public static class Factory implements LanguageServerFactory {

        @Override
        public StreamConnectionProvider createConnectionProvider(Project project) {
            return new ProcessStreamConnectionProvider(List.of("python3", System.getProperty("test459.server"))) {
            };
        }

        @Override
        public LSPClientFeatures createClientFeatures() {
            try {
                return new ClientFeatures().setDiagnosticFeature(new DiagnosticFeature());
            } catch (Throwable e) {
                startError = e;
                throw e;
            }
        }
    }

    private static class ClientFeatures extends LSPClientFeatures {
        @Override
        public void initializeParams(InitializeParams params) {
            try {
                super.initializeParams(params);
                initializeParamsCalled = true;
            } catch (Throwable e) {
                startError = e;
                throw e;
            }
        }
    }

    public static class DiagnosticFeature extends LSPDiagnosticFeature {
        @Override
        public String getTooltip(Diagnostic diagnostic) {
            return "called, the source is " + diagnostic.getSource();
        }
    }
}
