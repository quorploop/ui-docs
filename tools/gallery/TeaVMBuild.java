import java.io.File;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.ArrayList;
import java.util.List;
import org.teavm.backend.javascript.JSModuleType;
import org.teavm.diagnostics.Problem;
import org.teavm.tooling.ConsoleTeaVMToolLog;
import org.teavm.tooling.TeaVMTargetType;
import org.teavm.tooling.TeaVMTool;
import org.teavm.vm.TeaVMOptimizationLevel;

/**
 * Compiles the web gallery to JavaScript with TeaVM's tool API (its command line cannot set the properties below).
 * Usage (from build.sh): java -cp teavm-cli-all.jar TeaVMBuild.java <out dir> <main class> <class path entry>...
 */
public class TeaVMBuild {
    public static void main(String[] args) throws Exception {
        List<File> path = new ArrayList<>();
        List<URL> urls = new ArrayList<>();
        for (int i = 2; i < args.length; i++) { File f = new File(args[i]); path.add(f); urls.add(f.toURI().toURL()); }

        TeaVMTool tool = new TeaVMTool();
        tool.setLog(new ConsoleTeaVMToolLog(false));
        tool.setTargetType(TeaVMTargetType.JAVASCRIPT);
        tool.setJsModuleType(JSModuleType.UMD);
        tool.setMainClass(args[1]);
        tool.setTargetDirectory(new File(args[0]));
        tool.setTargetFileName("gallery.js");
        tool.setObfuscated(true);
        tool.setOptimizationLevel(TeaVMOptimizationLevel.ADVANCED);
        tool.setClassPath(path);
        tool.setClassLoader(new URLClassLoader(urls.toArray(new URL[0]), TeaVMBuild.class.getClassLoader()));
        // The page's time zone instead of UTC (clocks, alarms), and German dates for the German texts
        tool.getProperties().setProperty("java.util.TimeZone.autodetect", "true");
        tool.getProperties().setProperty("java.util.Locale.available", "en, en_GB, en_US, de, de_DE");
        tool.generate();

        boolean failed = false;
        for (Problem p : tool.getProblemProvider().getSevereProblems()) {
            System.err.println("ERROR: " + p.getText() + (p.getLocation() != null ? " at " + p.getLocation() : ""));
            failed = true;
        }
        if (failed) System.exit(1);
    }
}
