package test459.nativeclient;

import com.intellij.execution.configurations.GeneralCommandLine;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.platform.lsp.api.LspServer;
import com.intellij.platform.lsp.api.LspServerManager;
import com.intellij.platform.lsp.api.LspServerSupportProvider;
import com.intellij.platform.lsp.api.ProjectWideLspServerDescriptor;
import com.intellij.platform.lsp.api.customization.LspDiagnosticsSupport;
import org.eclipse.lsp4j.ClientCapabilities;
import org.eclipse.lsp4j.Diagnostic;
import test459.Probe;

/** The native LSP client of the IDE. */
public class NativeClientProbe implements Probe {

    private static volatile boolean capabilitiesCalled;

    private static volatile Throwable capabilitiesError;

    @Override
    public void run(Project project, Report report) {
        report.step("native client, server start", () -> startServer(project));
        report.step("native client, getTooltip(Diagnostic)", NativeClientProbe::callTooltip);
        report.step("native client, Diagnostic is from", NativeClientProbe::diagnosticLoader);
    }

    private static String startServer(Project project) throws Throwable {
        LspServerManager manager = LspServerManager.getInstance(project);
        manager.ensureServerStarted(Provider.class, new Descriptor(project));
        String state = "not created";
        for (int i = 0; i < 100; i++) {
            for (LspServer server : manager.getServersForProvider(Provider.class)) {
                state = server.getState().toString();
            }
            if (capabilitiesError != null) {
                throw capabilitiesError;
            }
            if ("Running".equals(state) && capabilitiesCalled) {
                return state;
            }
            Thread.sleep(200);
        }
        throw new IllegalStateException("the server is " + state + ", see idea.log");
    }

    /** Calls the overridden method as the IDE does: with a Diagnostic of the IDE. */
    private static String callTooltip() throws Throwable {
        Class<?> diagnosticClass = LspDiagnosticsSupport.class.getClassLoader().loadClass("org.eclipse.lsp4j.Diagnostic");
        Object diagnostic = diagnosticClass.getConstructor().newInstance();
        diagnosticClass.getMethod("setSource", String.class).invoke(diagnostic, "test459");
        String tooltip = (String) LspDiagnosticsSupport.class.getMethod("getTooltip", diagnosticClass)
                .invoke(new DiagnosticsSupport(), diagnostic);
        if (!"called, the source is test459".equals(tooltip)) {
            throw new IllegalStateException("the overridden method was not called, the tooltip is " + tooltip);
        }
        return tooltip;
    }

    /** This class and the client must use the same Diagnostic. */
    private static String diagnosticLoader() throws Throwable {
        Class<?> ofClient = LspDiagnosticsSupport.class.getClassLoader().loadClass("org.eclipse.lsp4j.Diagnostic");
        if (ofClient != Diagnostic.class) {
            throw new IllegalStateException(Diagnostic.class.getClassLoader() + ", but the one of the client is from " + ofClient.getClassLoader());
        }
        return Diagnostic.class.getClassLoader().toString();
    }

    public static class Provider implements LspServerSupportProvider {
        @Override
        public void fileOpened(Project project, VirtualFile file, LspServerStarter starter) {
            // The check starts the server itself
        }
    }

    private static class Descriptor extends ProjectWideLspServerDescriptor {

        Descriptor(Project project) {
            super(project, "Test 459, native client");
        }

        @Override
        public boolean isSupportedFile(VirtualFile file) {
            return "test459".equals(file.getExtension());
        }

        @Override
        public GeneralCommandLine createCommandLine() {
            return new GeneralCommandLine("python3", System.getProperty("test459.server"));
        }

        @Override
        public ClientCapabilities getClientCapabilities() {
            try {
                ClientCapabilities capabilities = super.getClientCapabilities();
                capabilities.setExperimental("test459");
                capabilitiesCalled = true;
                return capabilities;
            } catch (Throwable e) {
                capabilitiesError = e;
                throw e;
            }
        }
    }

    private static class DiagnosticsSupport extends LspDiagnosticsSupport {
        @Override
        public String getTooltip(Diagnostic diagnostic) {
            return "called, the source is " + diagnostic.getSource();
        }
    }
}
